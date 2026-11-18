package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.nghiepvu.TextTokenizer;
import vn.edu.dau.ajp201.de07.nghiepvu.WordFrequencyService;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;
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

    // =========================================================================
    // F05: Lấy Top-N từ nhiều nhất và sắp xếp bảng chữ cái A-Z (WordFrequencyService)
    // =========================================================================

    @Test
    @DisplayName("F05-01: getTopN với Map tần suất null hoặc rỗng phải trả về danh sách rỗng")
    void testGetTopN_nullOrEmptyCounts_returnsEmptyList() {
        // Map null
        List<WordStat> nullResult = service.getTopN(null, 5);
        assertNotNull(nullResult, "Kết quả getTopN với counts null không được null");
        assertTrue(nullResult.isEmpty(), "counts null phải trả về danh sách rỗng");

        // Map rỗng
        List<WordStat> emptyResult = service.getTopN(Collections.emptyMap(), 5);
        assertNotNull(emptyResult, "Kết quả getTopN với counts rỗng không được null");
        assertTrue(emptyResult.isEmpty(), "counts rỗng phải trả về danh sách rỗng");
    }

    @Test
    @DisplayName("F05-02: getTopN với N <= 0 (0 hoặc số âm) phải trả về danh sách rỗng")
    void testGetTopN_nonPositiveN_returnsEmptyList() {
        Map<String, Integer> counts = Map.of(
                "java", 5,
                "lập", 3,
                "trình", 2
        );

        List<WordStat> zeroResult = service.getTopN(counts, 0);
        assertNotNull(zeroResult, "Kết quả với N = 0 không được null");
        assertTrue(zeroResult.isEmpty(), "N = 0 phải trả về danh sách rỗng");

        List<WordStat> negativeResult = service.getTopN(counts, -1);
        assertNotNull(negativeResult, "Kết quả với N = -1 không được null");
        assertTrue(negativeResult.isEmpty(), "N = -1 phải trả về danh sách rỗng");

        List<WordStat> deepNegativeResult = service.getTopN(counts, -100);
        assertNotNull(deepNegativeResult);
        assertTrue(deepNegativeResult.isEmpty(), "N âm lớn phải trả về danh sách rỗng");
    }

    @Test
    @DisplayName("F05-03: getTopN sắp xếp giảm dần theo tần suất và cắt đúng N phần tử")
    void testGetTopN_ordersDescendingByCount() {
        Map<String, Integer> counts = Map.of(
                "mạng", 7,
                "java", 15,
                "lập-trình", 4,
                "học", 1,
                "dữ-liệu", 9
        );

        List<WordStat> top3 = service.getTopN(counts, 3);

        assertNotNull(top3);
        assertEquals(3, top3.size(), "getTopN với N=3 phải trả về đúng 3 phần tử");

        assertEquals(new WordStat("java", 15), top3.get(0), "Phần tử đầu tiên phải có tần suất cao nhất (15)");
        assertEquals(new WordStat("dữ-liệu", 9), top3.get(1), "Phần tử thứ hai tần suất 9");
        assertEquals(new WordStat("mạng", 7), top3.get(2), "Phần tử thứ ba tần suất 7");
    }

    @Test
    @DisplayName("F05-04: getTopN với N lớn hơn tổng số từ duy nhất thì trả về toàn bộ từ theo thứ tự giảm dần")
    void testGetTopN_nGreaterThanTotalUniqueWords_returnsAllWords() {
        Map<String, Integer> counts = Map.of(
                "nhất", 10,
                "nhì", 5,
                "ba", 1
        );

        List<WordStat> result = service.getTopN(counts, 100);

        assertNotNull(result);
        assertEquals(3, result.size(), "Khi N lớn hơn tổng số từ, trả về toàn bộ 3 từ");
        assertEquals("nhất", result.get(0).word());
        assertEquals(10, result.get(0).count());
        assertEquals("nhì", result.get(1).word());
        assertEquals(5, result.get(1).count());
        assertEquals("ba", result.get(2).word());
        assertEquals(1, result.get(2).count());
    }

    @Test
    @DisplayName("F05-05: getTopN xử lý tie-breaker khi cùng tần suất thì sắp xếp phụ theo thứ tự bảng chữ cái tiếng Việt A-Z")
    void testGetTopN_tieBreakerAlphabeticalOrderVietnamese() {
        // Cùng tần suất = 3 cho nhiều từ tiếng Việt
        Map<String, Integer> countsSameFrequency = Map.of(
                "đá", 3,
                "da", 3,
                "ăn", 3,
                "an", 3,
                "cá", 3,
                "bàn", 3
        );

        List<WordStat> resultSame = service.getTopN(countsSameFrequency, 6);

        assertNotNull(resultSame);
        assertEquals(6, resultSame.size());

        // Thứ tự bảng chữ cái tiếng Việt chuẩn A-Z: an -> ăn -> bàn -> cá -> da -> đá
        List<String> expectedWords = List.of("an", "ăn", "bàn", "cá", "da", "đá");
        List<String> actualWords = resultSame.stream().map(WordStat::word).toList();
        assertEquals(expectedWords, actualWords, "Các từ cùng tần suất phải được sắp xếp phụ theo bảng chữ cái tiếng Việt A-Z");

        // Kiểm tra trường hợp kết hợp: tần suất khác nhau kết hợp cùng tần suất ở nhóm giữa
        Map<String, Integer> countsMixed = Map.of(
                "học", 10,
                "nghệ", 5,
                "công", 5,
                "sinh", 2,
                "toán", 2
        );

        List<WordStat> top4 = service.getTopN(countsMixed, 4);
        assertEquals(4, top4.size());
        assertEquals(new WordStat("học", 10), top4.get(0));
        assertEquals(new WordStat("công", 5), top4.get(1), "Cùng tần suất 5: 'công' đứng trước 'nghệ'");
        assertEquals(new WordStat("nghệ", 5), top4.get(2), "Cùng tần suất 5: 'nghệ' đứng sau 'công'");
        assertEquals(new WordStat("sinh", 2), top4.get(3), "Cùng tần suất 2: 'sinh' đứng trước 'toán'");
    }

    @Test
    @DisplayName("F05-06: sortAlphabetical với Map null hoặc rỗng trả về TreeMap rỗng")
    void testSortAlphabetical_nullOrEmptyCounts_returnsEmptyTreeMap() {
        Map<String, Integer> nullResult = service.sortAlphabetical(null);
        assertNotNull(nullResult, "Kết quả sortAlphabetical với null không được null");
        assertTrue(nullResult.isEmpty(), "Map null phải trả về Map rỗng");
        assertTrue(nullResult instanceof TreeMap, "Kết quả trả về phải là một thể hiện của TreeMap");

        Map<String, Integer> emptyResult = service.sortAlphabetical(Collections.emptyMap());
        assertNotNull(emptyResult, "Kết quả sortAlphabetical với emptyMap không được null");
        assertTrue(emptyResult.isEmpty(), "Map rỗng phải trả về Map rỗng");
        assertTrue(emptyResult instanceof TreeMap, "Kết quả trả về phải là một thể hiện của TreeMap");
    }

    @Test
    @DisplayName("F05-07: sortAlphabetical trả về TreeMap sắp xếp khóa theo bảng chữ cái tiếng Việt A-Z chuẩn")
    void testSortAlphabetical_vietnameseAlphabeticalOrder() {
        Map<String, Integer> counts = Map.of(
                "đá", 2,
                "da", 4,
                "ăn", 1,
                "an", 5,
                "cá", 3,
                "bàn", 6
        );

        Map<String, Integer> sortedMap = service.sortAlphabetical(counts);

        assertNotNull(sortedMap);
        assertTrue(sortedMap instanceof TreeMap, "Phải sử dụng TreeMap để lưu trữ theo thứ tự bảng chữ cái");
        assertEquals(6, sortedMap.size());

        // Kiểm tra thứ tự các khóa theo bảng chữ cái tiếng Việt
        List<String> actualKeyOrder = new ArrayList<>(sortedMap.keySet());
        List<String> expectedKeyOrder = List.of("an", "ăn", "bàn", "cá", "da", "đá");
        assertEquals(expectedKeyOrder, actualKeyOrder, "Các khóa phải được duyệt theo thứ tự bảng chữ cái tiếng Việt");

        // Kiểm tra tần suất tương ứng được bảo toàn
        assertEquals(5, sortedMap.get("an"));
        assertEquals(1, sortedMap.get("ăn"));
        assertEquals(6, sortedMap.get("bàn"));
        assertEquals(3, sortedMap.get("cá"));
        assertEquals(4, sortedMap.get("da"));
        assertEquals(2, sortedMap.get("đá"));
    }

    @Test
    @DisplayName("F05-08: Kiểm thử tích hợp F05 với dữ liệu thực tế từ tệp data/vanban1_nfc.txt")
    void testF05_withRealDataFromVanBan1() throws FileProcessingException {
        Path filePath = Path.of("data/vanban1_nfc.txt");
        assertTrue(filePath.toFile().exists());

        TextTokenizer tokenizer = new TextTokenizer();
        List<String> tokens = tokenizer.tokenizeFile(filePath);
        Map<String, Integer> counts = service.countWords(tokens.stream());

        // 1. Kiểm thử getTopN(counts, 5)
        List<WordStat> top5 = service.getTopN(counts, 5);
        assertNotNull(top5);
        assertEquals(5, top5.size(), "Top-5 phải trả về đúng 5 từ");

        // Top 1 tần suất cao nhất là 'và' (5 lần)
        assertEquals("và", top5.get(0).word());
        assertEquals(5, top5.get(0).count());

        // Các vị trí 2, 3, 4, 5 đều có tần suất là 3: 'công', 'đại', 'đề', 'học' (được sắp xếp A-Z tiếng Việt)
        assertEquals("công", top5.get(1).word());
        assertEquals(3, top5.get(1).count());
        assertEquals("đại", top5.get(2).word());
        assertEquals(3, top5.get(2).count());
        assertEquals("đề", top5.get(3).word());
        assertEquals(3, top5.get(3).count());
        assertEquals("học", top5.get(4).word());
        assertEquals(3, top5.get(4).count());

        // 2. Kiểm thử sortAlphabetical(counts)
        Map<String, Integer> sortedAll = service.sortAlphabetical(counts);
        assertNotNull(sortedAll);
        assertTrue(sortedAll instanceof TreeMap);
        assertEquals(counts.size(), sortedAll.size(), "Bảng sắp xếp A-Z phải chứa đủ tất cả các từ phân biệt");

        // Đảm bảo mọi từ kề nhau đều tuân thủ thứ tự tiếng Việt không giảm
        java.text.Collator collator = java.text.Collator.getInstance(Locale.of("vi", "VN"));
        List<String> keys = new ArrayList<>(sortedAll.keySet());
        for (int i = 0; i < keys.size() - 1; i++) {
            String w1 = keys.get(i);
            String w2 = keys.get(i + 1);
            assertTrue(collator.compare(w1, w2) <= 0,
                    "Từ '" + w1 + "' phải đứng trước hoặc bằng từ '" + w2 + "' theo thứ tự từ điển tiếng Việt");
        }
    }
}
