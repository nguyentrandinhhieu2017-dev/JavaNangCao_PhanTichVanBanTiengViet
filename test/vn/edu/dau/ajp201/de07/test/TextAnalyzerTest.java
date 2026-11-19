package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho lớp Facade TextAnalyzer (tích hợp F03, F04, F05, F06).
 * Tuân thủ quy trình TDD trong .agent/workflows/tdd.md và quy tắc ajp201-rules.md.
 */
public class TextAnalyzerTest {

    private TextAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new TextAnalyzer();
    }

    // =========================================================================
    // 1. Kiểm thử ngoại lệ khi đường dẫn tệp không hợp lệ
    // =========================================================================

    @Test
    @DisplayName("TextAnalyzer-01: Đường dẫn null hoặc không tồn tại phải ném FileProcessingException")
    void testAnalyze_invalidPath_throwsFileProcessingException() {
        assertThrows(FileProcessingException.class, () -> analyzer.analyze((Path) null, 5, false),
                "Đường dẫn Path null phải ném FileProcessingException");

        Path nonExistent = Path.of("tep_khong_ton_tai_123456.txt");
        assertThrows(FileProcessingException.class, () -> analyzer.analyze(nonExistent, 5, false),
                "Tệp không tồn tại phải ném FileProcessingException");
    }

    // =========================================================================
    // 2. Kiểm thử tệp rỗng hoặc tệp chỉ có dấu câu
    // =========================================================================

    @Test
    @DisplayName("TextAnalyzer-02: Tệp rỗng hoặc chỉ có dấu câu trả về FileStat với các giá trị rỗng/0")
    void testAnalyze_emptyOrPunctuationFile_returnsZeroFileStat(@TempDir Path tempDir) throws IOException, FileProcessingException {
        // Tệp rỗng
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.createFile(emptyFile);

        FileStat emptyStat = analyzer.analyze(emptyFile, 5, false);
        assertNotNull(emptyStat);
        assertTrue(emptyStat.fileName().contains("empty.txt"));
        assertEquals(0, emptyStat.totalWords(), "Tệp rỗng phải có totalWords = 0");
        assertTrue(emptyStat.topWords().isEmpty(), "Tệp rỗng phải có danh sách topWords rỗng");
        assertEquals(0, emptyStat.sentenceStat().sentenceCount(), "Tệp rỗng phải có sentenceCount = 0");
        assertEquals(0.0, emptyStat.sentenceStat().averageLength(), 0.001);

        // Tệp chỉ chứa dấu câu và khoảng trắng
        Path punctFile = tempDir.resolve("punct.txt");
        Files.writeString(punctFile, "   ...  \n  !!!   ???  \n", StandardCharsets.UTF_8);

        FileStat punctStat = analyzer.analyze(punctFile, 5, false);
        assertNotNull(punctStat);
        assertEquals(0, punctStat.totalWords(), "Tệp chỉ có dấu câu phải có totalWords = 0");
        assertTrue(punctStat.topWords().isEmpty(), "topWords phải rỗng");
        assertEquals(0, punctStat.sentenceStat().sentenceCount(), "sentenceCount phải = 0");
        assertEquals(0.0, punctStat.sentenceStat().averageLength(), 0.001);
    }

    // =========================================================================
    // 3. Kiểm thử phân tích tích hợp đầy đủ F03 + F04 + F05 + F06 trên văn bản thực tế
    // =========================================================================

    @Test
    @DisplayName("TextAnalyzer-03: analyze kết hợp trọn vẹn F03 + F04 + F05 + F06 trên tệp data/vanban1_nfc.txt")
    void testAnalyze_realSampleFile_combinesAllFeatures() throws FileProcessingException {
        Path path = Path.of("data/vanban1_nfc.txt");
        assertTrue(Files.exists(path), "Tệp data/vanban1_nfc.txt phải tồn tại");

        FileStat stat = analyzer.analyze(path, 5, false);
        assertNotNull(stat, "Kết quả FileStat không được null");

        // Kiểm tra fileName
        assertTrue(stat.fileName().contains("vanban1_nfc.txt"), "fileName phải chứa tên tệp");

        // Kiểm tra F03: Tổng số từ trong tệp
        assertEquals(145, stat.totalWords(), "Tổng số từ trong tệp văn bản mẫu 1 phải là 145");

        // Kiểm tra F05: Top-5 từ xuất hiện nhiều nhất
        List<WordStat> topWords = stat.topWords();
        assertEquals(5, topWords.size(), "Phải trả về đúng 5 từ nhiều nhất khi topN = 5");

        // Từ xuất hiện nhiều nhất là "và" với tần suất 5
        assertEquals("và", topWords.get(0).word(), "Từ đứng đầu top-5 phải là 'và'");
        assertEquals(5, topWords.get(0).count(), "Từ 'và' phải xuất hiện 5 lần");

        // Kiểm tra tính giảm dần của tần suất top-N
        for (int i = 0; i < topWords.size() - 1; i++) {
            assertTrue(topWords.get(i).count() >= topWords.get(i + 1).count(),
                    "Danh sách topWords phải được sắp xếp giảm dần theo tần suất");
        }

        // Kiểm tra F06: Thống kê câu trong FileStat
        assertNotNull(stat.sentenceStat(), "SentenceStat không được null");
        assertEquals(7, stat.sentenceStat().sentenceCount(), "Số câu phải là 7");
        assertEquals(146.0 / 7.0, stat.sentenceStat().averageLength(), 0.01,
                "Độ dài trung bình câu phải xấp xỉ 20.86 từ/câu");
    }

    // =========================================================================
    // 4. Kiểm thử tham số topN biên
    // =========================================================================

    @Test
    @DisplayName("TextAnalyzer-04: topN = 0 trả về topWords rỗng nhưng vẫn tính đúng totalWords và sentenceStat")
    void testAnalyze_topNZero_returnsEmptyTopWords() throws FileProcessingException {
        Path path = Path.of("data/vanban1_nfc.txt");
        FileStat stat = analyzer.analyze(path, 0, false);

        assertNotNull(stat);
        assertEquals(145, stat.totalWords(), "totalWords vẫn phải được tính đúng khi topN = 0");
        assertTrue(stat.topWords().isEmpty(), "topWords phải rỗng khi topN = 0");
        assertEquals(7, stat.sentenceStat().sentenceCount(), "sentenceStat vẫn phải được tính đúng");
    }

    @Test
    @DisplayName("TextAnalyzer-05: topN lớn hơn số từ duy nhất thì trả về toàn bộ từ duy nhất")
    void testAnalyze_largeTopN_returnsAllDistinctWords() throws FileProcessingException {
        Path path = Path.of("data/vanban1_nfc.txt");
        FileStat stat = analyzer.analyze(path, 1000, false);

        assertNotNull(stat);
        assertFalse(stat.topWords().isEmpty());
        // Số từ duy nhất trong vanban1_nfc.txt là 114
        assertEquals(114, stat.topWords().size(), "Phải trả về toàn bộ 114 từ duy nhất khi N vượt quá số từ");
    }

    // =========================================================================
    // 5. Kiểm thử cờ useStopWords (tạm bỏ qua lọc nếu F15 chưa cài đặt)
    // =========================================================================

    @Test
    @DisplayName("TextAnalyzer-06: useStopWords = true không gây lỗi khi F15 chưa cài đặt")
    void testAnalyze_useStopWords_gracefullyHandlesUnimplementedF15() throws FileProcessingException {
        Path path = Path.of("data/vanban1_nfc.txt");
        // Khi useStopWords = true và F15 chưa cài đặt, hệ thống vẫn hoàn thành phân tích
        FileStat stat = analyzer.analyze(path, 5, true);
        assertNotNull(stat);
        assertEquals(145, stat.totalWords());
        assertEquals(5, stat.topWords().size());
        assertEquals(7, stat.sentenceStat().sentenceCount());
    }

    // =========================================================================
    // 6. Kiểm thử các phương thức getter của TextAnalyzer Facade
    // =========================================================================

    @Test
    @DisplayName("TextAnalyzer-07: Các getter dịch vụ con không được null")
    void testGetters_returnNonNullServices() {
        assertNotNull(analyzer.getTokenizer());
        assertNotNull(analyzer.getWordService());
        assertNotNull(analyzer.getSentenceService());
        assertNotNull(analyzer.getCompareService());
        assertNotNull(analyzer.getStopWordFilter());
        assertNotNull(analyzer.getBigramService());
    }

    public static void main(String[] args) {
        System.out.println("=== CHẠY KIỂM THỬ ĐỘC LẬP TẦNG NGHIỆP VỤ (F03, F04, F05, F06) ===");
        try {
            TextAnalyzer analyzer = new TextAnalyzer();
            Path path = Path.of("data/vanban1_nfc.txt");
            if (Files.exists(path)) {
                FileStat stat = analyzer.analyze(path, 5, false);
                System.out.println("Tệp phân tích: " + stat.fileName());
                System.out.println("Tổng số từ: " + stat.totalWords());
                System.out.println("Top 5 từ nhiều nhất: " + stat.topWords());
                System.out.println("Thống kê câu: " + stat.sentenceStat());
                System.out.println("=> Phân tích nghiệp vụ thành công 100%!");
            } else {
                System.out.println("Không tìm thấy tệp data/vanban1_nfc.txt");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
