package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.nghiepvu.StopWordFilter;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị theo quy trình TDD cho chức năng F15 (StopWordFilter: Bộ lọc từ dừng tiếng Việt).
 * Kiểm tra:
 * - Nạp danh sách từ dừng tiếng Việt (từ tệp data/stopwords_vi.txt hoặc danh sách mặc định)
 * - Lọc bỏ đúng các từ dừng không phân biệt chữ hoa/thường (case-insensitive)
 * - Nhận diện chính xác từ dừng ở dạng Unicode tổ hợp NFD và dựng sẵn NFC
 * - Lọc luồng Stream loại bỏ các từ dừng qua Stream.filter
 * - Tích hợp với TextAnalyzer.analyze(path, topN, true) loại bỏ chính xác từ dừng khỏi bảng kết quả
 */
public class StopWordFilterTest {

    private StopWordFilter filter;

    @BeforeEach
    void setUp() {
        filter = new StopWordFilter();
    }

    @Test
    @DisplayName("F15-01: Khởi tạo mặc định có sẵn các từ dừng tiếng Việt cơ bản (và, của, là, các, những...)")
    void testDefaultConstructor_containsCommonVietnameseStopWords() {
        List<String> expectedWords = List.of("và", "của", "là", "các", "những", "trong", "cho", "với", "được", "có");
        for (String w : expectedWords) {
            assertTrue(filter.isStopWord(w), "Bộ lọc mặc định phải chứa từ dừng: " + w);
        }
    }

    @Test
    @DisplayName("F15-02: Nạp danh mục từ dừng từ tệp data/stopwords_vi.txt thành công")
    void testLoadFromFile_validFile_loadsSuccessfully() throws FileProcessingException {
        Path stopWordsPath = Path.of("data/stopwords_vi.txt");
        if (Files.exists(stopWordsPath)) {
            filter.loadFromFile(stopWordsPath);
            assertTrue(filter.isStopWord("và"));
            assertTrue(filter.isStopWord("những"));
            assertTrue(filter.isStopWord("người"));
            assertTrue(filter.isStopWord("giữa"));
        }
    }

    @Test
    @DisplayName("F15-03: Nạp tệp từ dừng với đường dẫn null hoặc không tồn tại phải ném FileProcessingException")
    void testLoadFromFile_invalidFile_throwsFileProcessingException(@TempDir Path tempDir) {
        assertThrows(FileProcessingException.class, () -> filter.loadFromFile((Path) null),
                "loadFromFile với Path null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> filter.loadFromFile(Path.of("khong_ton_tai_9999.txt")),
                "loadFromFile với tệp không tồn tại phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F15-04: isStopWord không phân biệt chữ hoa/thường và chuẩn hóa Unicode NFC/NFD")
    void testIsStopWord_caseInsensitiveAndUnicodeNormalization() {
        // Chữ hoa toàn bộ hoặc chữ hoa chữ thường lẫn lộn
        assertTrue(filter.isStopWord("VÀ"), "Phải nhận diện 'VÀ' hoa");
        assertTrue(filter.isStopWord("Là"), "Phải nhận diện 'Là'");
        assertTrue(filter.isStopWord("CỦA"), "Phải nhận diện 'CỦA'");
        assertTrue(filter.isStopWord("tRoNg"), "Phải nhận diện 'tRoNg'");
        assertTrue(filter.isStopWord("NHỮNG"), "Phải nhận diện 'NHỮNG'");

        // Unicode NFD (tổ hợp)
        String vaNfd = Normalizer.normalize("và", Normalizer.Form.NFD);
        String cuaNfd = Normalizer.normalize("của", Normalizer.Form.NFD);
        String nhungNfd = Normalizer.normalize("những", Normalizer.Form.NFD);

        assertTrue(filter.isStopWord(vaNfd), "Phải nhận diện từ dừng NFD: 'và'");
        assertTrue(filter.isStopWord(cuaNfd), "Phải nhận diện từ dừng NFD: 'của'");
        assertTrue(filter.isStopWord(nhungNfd), "Phải nhận diện từ dừng NFD: 'những'");

        // Từ không phải từ dừng
        assertFalse(filter.isStopWord("lập trình"), "'lập trình' không phải từ dừng");
        assertFalse(filter.isStopWord("java"), "'java' không phải từ dừng");
        assertFalse(filter.isStopWord("công nghệ"), "'công nghệ' không phải từ dừng");
        assertFalse(filter.isStopWord(null), "null không phải từ dừng");
        assertFalse(filter.isStopWord(""), "chuỗi rỗng không phải từ dừng");
        assertFalse(filter.isStopWord("   "), "khoảng trắng không phải từ dừng");
    }

    @Test
    @DisplayName("F15-05: filter(Stream) loại bỏ chính xác các từ dừng ra khỏi luồng từ")
    void testFilterStream_removesStopWordsCorrectly() {
        Stream<String> words = Stream.of("chương", "trình", "học", "phần", "và", "các", "bài", "tập", "của", "sinh", "viên");
        List<String> filtered = filter.filter(words).toList();

        assertEquals(8, filtered.size(), "Sau khi lọc 3 từ dừng (và, các, của), còn lại 8 từ");
        assertFalse(filtered.contains("và"));
        assertFalse(filtered.contains("các"));
        assertFalse(filtered.contains("của"));
        assertTrue(filtered.contains("chương"));
        assertTrue(filtered.contains("trình"));
        assertTrue(filtered.contains("sinh"));
        assertTrue(filtered.contains("viên"));
    }

    @Test
    @DisplayName("F15-06: Tích hợp TextAnalyzer.analyze(path, topN, true) loại bỏ chính xác từ dừng khỏi bảng topWords")
    void testTextAnalyzer_analyzeWithStopWordsTrue_eliminatesStopWords() throws FileProcessingException {
        TextAnalyzer analyzer = new TextAnalyzer();
        Path sampleFile = Path.of("data/vanban1_nfc.txt");

        // Khi useStopWords = false (mặc định), từ 'và' xuất hiện 5 lần và đứng đầu top-N
        FileStat statWithoutFilter = analyzer.analyze(sampleFile, 10, false);
        boolean containsVaBefore = statWithoutFilter.topWords().stream()
                .anyMatch(ws -> ws.word().equals("và"));
        assertTrue(containsVaBefore, "Khi chưa lọc từ dừng, 'và' phải xuất hiện trong bảng top từ");

        // Khi useStopWords = true, các từ dừng ('và', 'là', 'các', 'trong', 'với'...) bị loại bỏ hoàn toàn
        FileStat statWithFilter = analyzer.analyze(sampleFile, 10, true);
        List<WordStat> topWords = statWithFilter.topWords();

        assertNotNull(topWords);
        assertFalse(topWords.isEmpty(), "Bảng kết quả top từ sau khi lọc không được rỗng");

        Set<String> commonStopWords = Set.of("và", "là", "các", "trong", "với", "những", "cho", "của", "một", "tại", "đang", "sẽ", "đã");
        for (WordStat ws : topWords) {
            assertFalse(commonStopWords.contains(ws.word()),
                    "Bảng top từ sau khi lọc không được chứa từ dừng: " + ws.word());
        }
    }
}
