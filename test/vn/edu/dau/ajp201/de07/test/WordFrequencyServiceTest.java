package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.nghiepvu.TextTokenizer;
import vn.edu.dau.ajp201.de07.nghiepvu.WordFrequencyService;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho chức năng F04 (WordFrequencyService: Đếm tần suất từ bằng HashMap.merge).
 * Tuân thủ quy trình TDD trong .agent/workflows/tdd.md và quy tắc ajp201-rules.md.
 */
public class WordFrequencyServiceTest {

    private WordFrequencyService service;

    @BeforeEach
    void setUp() {
        service = new WordFrequencyService();
    }

    @Test
    @DisplayName("F04-01: Luồng từ (Stream) rỗng hoặc null phải trả về Map rỗng")
    void testCountWords_nullOrEmptyStream_returnsEmptyMap() {
        // Stream null
        Map<String, Integer> nullResult = service.countWords(null);
        assertNotNull(nullResult, "Kết quả khi stream null không được null");
        assertTrue(nullResult.isEmpty(), "Stream null phải trả về Map rỗng");

        // Stream rỗng
        Map<String, Integer> emptyResult = service.countWords(Stream.empty());
        assertNotNull(emptyResult, "Kết quả khi stream rỗng không được null");
        assertTrue(emptyResult.isEmpty(), "Stream rỗng phải trả về Map rỗng");
    }

    @Test
    @DisplayName("F04-02: Các từ lặp lại nhiều lần được cộng dồn chính xác tần suất")
    void testCountWords_repeatedWords_accumulatesFrequencyCorrectly() {
        Stream<String> words = Stream.of(
                "lập", "trình", "java",
                "lập", "trình", "mạng",
                "java", "java"
        );

        Map<String, Integer> counts = service.countWords(words);

        assertNotNull(counts, "Kết quả đếm tần suất không được null");
        assertEquals(4, counts.size(), "Số lượng từ phân biệt phải là 4");

        assertEquals(3, counts.get("java"), "Từ 'java' xuất hiện 3 lần");
        assertEquals(2, counts.get("lập"), "Từ 'lập' xuất hiện 2 lần");
        assertEquals(2, counts.get("trình"), "Từ 'trình' xuất hiện 2 lần");
        assertEquals(1, counts.get("mạng"), "Từ 'mạng' xuất hiện 1 lần");
        assertNull(counts.get("python"), "Từ không xuất hiện phải trả về null");
    }

    @Test
    @DisplayName("F04-03: Chuẩn hóa chữ thường (case-insensitive) và bỏ qua chuỗi rỗng hoặc khoảng trắng")
    void testCountWords_caseInsensitiveAndWhitespaceOrEmpty_normalizedAndSkipped() {
        Stream<String> words = Stream.of(
                "Java", "JAVA", "java",
                "", "   ", null,
                "  lập-trình  ", "LẬP-TRÌNH"
        );

        Map<String, Integer> counts = service.countWords(words);

        assertNotNull(counts);
        assertEquals(2, counts.size(), "Chỉ có 2 từ hợp lệ phân biệt sau chuẩn hóa");

        assertEquals(3, counts.get("java"), "Các biến thể 'Java', 'JAVA', 'java' phải gộp thành 'java' với số lần 3");
        assertEquals(2, counts.get("lập-trình"), "Biến thể hoa thường và khoảng trắng ngoài biên phải gộp thành 'lập-trình' với số lần 2");
        assertFalse(counts.containsKey(""), "Không được chứa khóa rỗng");
        assertFalse(counts.containsKey(null), "Không được chứa khóa null");
    }

    @Test
    @DisplayName("F04-04: Chuẩn hóa Unicode NFC/NFD giúp từ cùng nội dung vào cùng một bucket tần suất")
    void testCountWords_unicodeNormalization_nfcAndNfdInSameBucket() {
        String nfcWord = "tiếng";
        String nfdWord = Normalizer.normalize(nfcWord, Normalizer.Form.NFD);
        assertNotEquals(nfcWord, nfdWord, "Biểu diễn byte của NFC và NFD ban đầu phải khác nhau");

        Stream<String> words = Stream.of(nfcWord, nfdWord, "TIẾNG", "Tiếng");

        Map<String, Integer> counts = service.countWords(words);

        assertNotNull(counts);
        assertEquals(1, counts.size(), "NFC, NFD và chữ hoa/thường của cùng một từ phải gom vào 1 bucket duy nhất");
        assertEquals(4, counts.get(nfcWord), "Từ 'tiếng' chuẩn NFC phải có tần suất là 4");
    }

    @Test
    @DisplayName("F04-05: Đếm tần suất từ thực tế kết hợp với TextTokenizer đọc tệp data/vanban1_nfc.txt")
    void testCountWords_withRealDataFromTextTokenizer() throws FileProcessingException {
        Path filePath = Path.of("data/vanban1_nfc.txt");
        assertTrue(filePath.toFile().exists(), "Tệp data/vanban1_nfc.txt phải tồn tại");

        TextTokenizer tokenizer = new TextTokenizer();
        List<String> tokenizedWords = tokenizer.tokenizeFile(filePath);
        assertNotNull(tokenizedWords);
        assertFalse(tokenizedWords.isEmpty(), "Danh sách từ tách ra từ tệp không được rỗng");

        Map<String, Integer> counts = service.countWords(tokenizedWords.stream());

        assertNotNull(counts);
        assertFalse(counts.isEmpty());

        // Tổng tần suất của tất cả các từ trong map phải đúng bằng tổng số từ được tách ra
        int totalFrequency = counts.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(tokenizedWords.size(), totalFrequency,
                "Tổng tần suất tất cả các từ phải bằng đúng số lượng từ ban đầu");

        // Kiểm tra tần suất một số từ then chốt đã xác minh trong văn bản mẫu
        assertEquals(3, counts.get("công"), "Từ 'công' trong văn bản 1 xuất hiện đúng 3 lần");
        assertEquals(3, counts.get("nghệ"), "Từ 'nghệ' trong văn bản 1 xuất hiện đúng 3 lần");
        assertEquals(5, counts.get("và"), "Từ 'và' trong văn bản 1 xuất hiện đúng 5 lần");
        assertEquals(2, counts.get("sinh"), "Từ 'sinh' trong văn bản 1 xuất hiện đúng 2 lần");
        assertEquals(2, counts.get("viên"), "Từ 'viên' trong văn bản 1 xuất hiện đúng 2 lần");
        assertEquals(3, counts.get("đề"), "Từ 'đề' trong văn bản 1 xuất hiện đúng 3 lần");
        assertEquals(2, counts.get("tài"), "Từ 'tài' trong văn bản 1 xuất hiện đúng 2 lần");
        assertEquals(1, counts.get("covid-19"), "Từ 'covid-19' xuất hiện đúng 1 lần");
        assertEquals(1, counts.get("4.0"), "Từ số '4.0' xuất hiện đúng 1 lần");
        assertEquals(1, counts.get("ajp201"), "Từ mã 'ajp201' xuất hiện đúng 1 lần");
    }
}
