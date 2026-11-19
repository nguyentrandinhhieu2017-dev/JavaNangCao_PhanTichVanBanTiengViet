package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.SentenceStat;
import vn.edu.dau.ajp201.de07.nghiepvu.SentenceAnalyzerService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho chức năng F06 (SentenceAnalyzerService: Đếm số câu và tính độ dài câu trung bình).
 * Tuân thủ quy trình TDD trong .agent/workflows/tdd.md và quy tắc ajp201-rules.md.
 */
public class SentenceAnalyzerServiceTest {

    private SentenceAnalyzerService service;

    @BeforeEach
    void setUp() {
        service = new SentenceAnalyzerService();
    }

    // =========================================================================
    // 1. Trường hợp biên: Dòng rỗng, null hoặc chỉ chứa khoảng trắng
    // =========================================================================

    @Test
    @DisplayName("F06-01: Danh sách dòng null hoặc rỗng trả về sentenceCount = 0 và averageLength = 0.0")
    void testAnalyzeSentences_nullOrEmptyLines_returnsZeroStat() {
        // Danh sách null
        SentenceStat nullResult = service.analyzeSentences(null);
        assertNotNull(nullResult, "Kết quả không được null khi đầu vào là null");
        assertEquals(0, nullResult.sentenceCount(), "Tổng số câu phải bằng 0");
        assertEquals(0.0, nullResult.averageLength(), 0.001, "Độ dài trung bình phải là 0.0 (không chia cho 0 / NaN)");
        assertFalse(Double.isNaN(nullResult.averageLength()), "Độ dài trung bình không được là NaN");

        // Danh sách rỗng
        SentenceStat emptyResult = service.analyzeSentences(Collections.emptyList());
        assertNotNull(emptyResult);
        assertEquals(0, emptyResult.sentenceCount());
        assertEquals(0.0, emptyResult.averageLength(), 0.001);
        assertFalse(Double.isNaN(emptyResult.averageLength()));

        // Danh sách chỉ chứa phần tử null
        SentenceStat allNullsResult = service.analyzeSentences(Arrays.asList(null, null));
        assertNotNull(allNullsResult);
        assertEquals(0, allNullsResult.sentenceCount());
        assertEquals(0.0, allNullsResult.averageLength(), 0.001);

        // Danh sách chỉ chứa dòng trắng hoặc ký tự xuống dòng
        SentenceStat blankResult = service.analyzeSentences(List.of("", "   ", "\t\t", " \n "));
        assertNotNull(blankResult);
        assertEquals(0, blankResult.sentenceCount());
        assertEquals(0.0, blankResult.averageLength(), 0.001);
    }

    // =========================================================================
    // 2. Trường hợp biên: Dòng chỉ chứa dấu câu (..., !!!, ???)
    // =========================================================================

    @Test
    @DisplayName("F06-02: Dòng chỉ có dấu câu (..., !!!) trả về sentenceCount = 0 và averageLength = 0.0 (không NaN)")
    void testAnalyzeSentences_onlyPunctuation_returnsZeroStat() {
        // Chỉ có dấu chấm lửng ...
        SentenceStat dotsResult = service.analyzeSentences(List.of("..."));
        assertEquals(0, dotsResult.sentenceCount(), "Dấu chấm lửng đơn thuần không tạo thành câu");
        assertEquals(0.0, dotsResult.averageLength(), 0.001);
        assertFalse(Double.isNaN(dotsResult.averageLength()));

        // Nhiều dấu câu liên tiếp
        SentenceStat multiPunctResult = service.analyzeSentences(List.of("...", "!!!", "???", "   .. !?   "));
        assertEquals(0, multiPunctResult.sentenceCount(), "Các dấu câu rải rác không tạo thành câu");
        assertEquals(0.0, multiPunctResult.averageLength(), 0.001);
        assertFalse(Double.isNaN(multiPunctResult.averageLength()));

        // Dấu câu xen kẽ dòng trắng
        SentenceStat mixedPunctResult = service.analyzeSentences(Arrays.asList("   ", "....", null, "!?!!"));
        assertEquals(0, mixedPunctResult.sentenceCount());
        assertEquals(0.0, mixedPunctResult.averageLength(), 0.001);
    }

    // =========================================================================
    // 3. Câu đơn lẻ kết thúc bằng các dấu chấm câu khác nhau (. ? ! ...)
    // =========================================================================

    @Test
    @DisplayName("F06-03: Câu đơn kết thúc bằng dấu chấm (.), chấm hỏi (?), chấm than (!), ba chấm (...)")
    void testAnalyzeSentences_singleSentenceVariousPunctuation() {
        // Câu kết thúc bằng dấu chấm (.)
        // "Học phần Lập trình Java nâng cao rất thú vị." -> 10 từ
        SentenceStat periodStat = service.analyzeSentences(List.of("Học phần Lập trình Java nâng cao rất thú vị."));
        assertEquals(1, periodStat.sentenceCount(), "Phải đếm được đúng 1 câu");
        assertEquals(10.0, periodStat.averageLength(), 0.001, "Độ dài câu (số từ/câu) phải bằng 10.0");

        // Câu kết thúc bằng dấu chấm hỏi (?)
        // "Bạn đã làm chủ kỹ thuật lập trình đa luồng chưa?" -> 11 từ
        SentenceStat questionStat = service.analyzeSentences(List.of("Bạn đã làm chủ kỹ thuật lập trình đa luồng chưa?"));
        assertEquals(1, questionStat.sentenceCount());
        assertEquals(11.0, questionStat.averageLength(), 0.001);

        // Câu kết thúc bằng dấu chấm than (!)
        // "Đại học Kiến trúc Đà Nẵng tuyệt vời!" -> 8 từ
        SentenceStat exclamationStat = service.analyzeSentences(List.of("Đại học Kiến trúc Đà Nẵng tuyệt vời!"));
        assertEquals(1, exclamationStat.sentenceCount());
        assertEquals(8.0, exclamationStat.averageLength(), 0.001);

        // Câu kết thúc bằng nhiều dấu chấm liên tiếp (...)
        // "Thời gian trôi qua thật nhanh..." -> 6 từ
        SentenceStat ellipsisStat = service.analyzeSentences(List.of("Thời gian trôi qua thật nhanh..."));
        assertEquals(1, ellipsisStat.sentenceCount());
        assertEquals(6.0, ellipsisStat.averageLength(), 0.001);
    }

    // =========================================================================
    // 4. Nhiều câu trên cùng một dòng hoặc nhiều dòng, dấu liên tiếp
    // =========================================================================

    @Test
    @DisplayName("F06-04: Văn bản nhiều câu với các dấu kết thúc hỗn hợp và nhiều dấu liên tiếp")
    void testAnalyzeSentences_multipleSentencesMixedPunctuation() {
        // 3 câu trên một dòng:
        // Câu 1: "Hôm nay trời đẹp" (4 từ)
        // Câu 2: "Ngày mai trời mưa" (4 từ)
        // Câu 3: "Hy vọng ngày kia trời nắng" (6 từ)
        // Tổng số câu: 3, Tổng từ: 14, Trung bình: 14 / 3 = 4.6667
        List<String> lines = List.of("Hôm nay trời đẹp. Ngày mai trời mưa? Hy vọng ngày kia trời nắng!");
        SentenceStat stat = service.analyzeSentences(lines);

        assertEquals(3, stat.sentenceCount(), "Phải nhận diện đủ 3 câu");
        assertEquals(14.0 / 3.0, stat.averageLength(), 0.001, "Độ dài trung bình phải là 14/3");

        // Nhiều dấu câu liên tiếp giữa các câu:
        // Câu 1: "Chào bạn" (2 từ)
        // Câu 2: "Bạn khỏe không" (3 từ)
        // Câu 3: "Tôi rất khỏe" (3 từ)
        // Tổng câu: 3, Tổng từ: 8, Trung bình: 8 / 3 = 2.6667
        List<String> multiPunctLines = List.of("Chào bạn... Bạn khỏe không??? Tôi rất khỏe!!!");
        SentenceStat multiStat = service.analyzeSentences(multiPunctLines);

        assertEquals(3, multiStat.sentenceCount(), "Dấu câu lặp liên tiếp không được tạo thành câu rỗng");
        assertEquals(8.0 / 3.0, multiStat.averageLength(), 0.001);
    }

    // =========================================================================
    // 5. Trường hợp biên: Văn bản không có dấu chấm câu hoặc câu cuối không có dấu
    // =========================================================================

    @Test
    @DisplayName("F06-05: Văn bản không có dấu chấm câu hoặc câu cuối không có dấu kết thúc")
    void testAnalyzeSentences_noEndingPunctuation() {
        // Văn bản hoàn toàn không có dấu chấm câu -> vẫn tính là 1 câu
        // "Đây là văn bản hoàn toàn không có dấu câu nào" -> 11 từ
        List<String> noPunctLines = List.of("Đây là văn bản hoàn toàn không có dấu câu nào");
        SentenceStat stat1 = service.analyzeSentences(noPunctLines);

        assertEquals(1, stat1.sentenceCount(), "Văn bản không có dấu kết thúc vẫn là 1 câu");
        assertEquals(11.0, stat1.averageLength(), 0.001);

        // Câu cuối cùng không có dấu kết thúc:
        // Câu 1: "Đây là câu thứ nhất." (5 từ)
        // Câu 2: "Và đây là câu thứ hai không có dấu" (9 từ)
        // Tổng số câu: 2, Tổng từ: 14, Trung bình: 14 / 2 = 7.0
        List<String> lastNoPunctLines = List.of(
                "Đây là câu thứ nhất.",
                "Và đây là câu thứ hai không có dấu"
        );
        SentenceStat stat2 = service.analyzeSentences(lastNoPunctLines);

        assertEquals(2, stat2.sentenceCount(), "Phải nhận diện đủ 2 câu dù câu cuối không có dấu chấm");
        assertEquals(7.0, stat2.averageLength(), 0.001);
    }

    // =========================================================================
    // 6. Câu trải dài qua nhiều dòng (line wrap)
    // =========================================================================

    @Test
    @DisplayName("F06-06: Câu trải dài trên nhiều dòng được gộp chính xác trước khi ngắt câu")
    void testAnalyzeSentences_sentenceSpanningMultipleLines() {
        // Câu 1 trải dài qua dòng 1 và 2:
        // "Học phần AJP201" + " " + "giúp sinh viên nâng cao kỹ năng lập trình." -> 12 từ
        // Câu 2 ở dòng 3:
        // "Môn học này rất hay!" -> 5 từ
        // Tổng câu: 2, Tổng từ: 17, Trung bình: 17 / 2 = 8.5
        List<String> wrappedLines = List.of(
                "Học phần AJP201",
                "giúp sinh viên nâng cao kỹ năng lập trình.",
                "Môn học này rất hay!"
        );
        SentenceStat stat = service.analyzeSentences(wrappedLines);

        assertEquals(2, stat.sentenceCount());
        assertEquals(8.5, stat.averageLength(), 0.001);
    }

    // =========================================================================
    // 7. Kiểm thử với tệp dữ liệu thực tế data/vanban1_nfc.txt
    // =========================================================================

    @Test
    @DisplayName("F06-07: Phân tích số câu và độ dài trung bình trên tệp mẫu data/vanban1_nfc.txt")
    void testAnalyzeSentences_realSampleFile() throws IOException {
        Path path = Path.of("data/vanban1_nfc.txt");
        assertTrue(Files.exists(path), "Tệp mẫu data/vanban1_nfc.txt phải tồn tại");

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        SentenceStat stat = service.analyzeSentences(lines);

        // Với Pattern [.?!]+ trên văn bản mẫu:
        // Do câu 3 chứa số 4.0 nên tách thành 2 phân đoạn câu (4 và 0,...), tổng cộng có 7 phân đoạn câu hợp lệ.
        assertEquals(7, stat.sentenceCount(), "Tệp mẫu vanban1_nfc.txt có đúng 7 câu/phân đoạn câu theo Pattern [.?!]+");
        assertTrue(stat.averageLength() > 0.0, "Độ dài trung bình phải lớn hơn 0");
        assertEquals(146.0 / 7.0, stat.averageLength(), 0.01, "Độ dài trung bình câu phải xấp xỉ 20.86 từ/câu");
    }
}
