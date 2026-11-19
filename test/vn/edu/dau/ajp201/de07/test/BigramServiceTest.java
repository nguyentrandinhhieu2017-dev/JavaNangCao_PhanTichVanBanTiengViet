package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.BigramStat;
import vn.edu.dau.ajp201.de07.nghiepvu.BigramService;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho BigramService và tích hợp TextAnalyzer (F16*).
 */
public class BigramServiceTest {

    private BigramService service;
    private TextAnalyzer textAnalyzer;

    @BeforeEach
    void setUp() {
        service = new BigramService();
        textAnalyzer = new TextAnalyzer();
    }

    @Test
    @DisplayName("F16-01: Danh sách từ null hoặc rỗng trả về Map rỗng và getTopBigrams trả về List rỗng")
    void testExtractBigrams_nullOrEmpty_returnsEmpty() {
        Map<String, Integer> mapNull = service.extractBigrams(null);
        assertNotNull(mapNull);
        assertTrue(mapNull.isEmpty());
        assertTrue(service.getTopBigrams(5).isEmpty());

        Map<String, Integer> mapEmpty = service.extractBigrams(List.of());
        assertNotNull(mapEmpty);
        assertTrue(mapEmpty.isEmpty());
    }

    @Test
    @DisplayName("F16-02: Danh sách chỉ có 1 từ không đủ tạo bigram, trả về Map rỗng")
    void testExtractBigrams_singleWord_returnsEmpty() {
        Map<String, Integer> map = service.extractBigrams(List.of("xin_chào"));
        assertNotNull(map);
        assertTrue(map.isEmpty());
        assertTrue(service.getTopBigrams(10).isEmpty());
    }

    @Test
    @DisplayName("F16-03: Trích xuất và cộng dồn chính xác tần suất các cặp từ liền nhau")
    void testExtractBigrams_normalList_countsCorrectly() {
        List<String> words = List.of(
                "học", "lập", "trình", "java", "nâng", "cao",
                "học", "lập", "trình"
        );
        Map<String, Integer> counts = service.extractBigrams(words);

        assertEquals(2, counts.get("học lập"));
        assertEquals(2, counts.get("lập trình"));
        assertEquals(1, counts.get("trình java"));
        assertEquals(1, counts.get("java nâng"));
        assertEquals(1, counts.get("nâng cao"));
        assertEquals(1, counts.get("cao học"));
    }

    @Test
    @DisplayName("F16-04: Chuẩn hóa chữ thường và Unicode NFC/NFD vào cùng một bucket bigram")
    void testExtractBigrams_unicodeAndCaseInsensitive() {
        String tiengNFC = "tiếng";
        String vietNFD = Normalizer.normalize("việt", Normalizer.Form.NFD);
        String tiengUpper = "TIẾNG";
        String vietUpper = "VIỆT";

        List<String> words = List.of(tiengNFC, vietNFD, tiengUpper, vietUpper);
        Map<String, Integer> counts = service.extractBigrams(words);

        // "tiếng việt" xuất hiện 2 lần (cặp 0-1 và cặp 2-3)
        assertEquals(2, counts.get("tiếng việt"));
    }

    @Test
    @DisplayName("F16-05: getTopBigrams với n <= 0 trả về danh sách rỗng")
    void testGetTopBigrams_invalidN_returnsEmpty() {
        Map<String, Integer> counts = Map.of("trí tuệ", 5, "nhân tạo", 3);
        assertTrue(service.getTopBigrams(counts, 0).isEmpty());
        assertTrue(service.getTopBigrams(counts, -1).isEmpty());
    }

    @Test
    @DisplayName("F16-06: getTopBigrams với n lớn hơn số bigram duy nhất trả về toàn bộ theo thứ tự giảm dần")
    void testGetTopBigrams_nGreaterThanSize_returnsAllSorted() {
        Map<String, Integer> counts = Map.of(
                "ngôn ngữ", 10,
                "lập trình", 25,
                "công nghệ", 15
        );
        List<BigramStat> top = service.getTopBigrams(counts, 100);

        assertEquals(3, top.size());
        assertEquals("lập trình", top.get(0).bigram());
        assertEquals(25, top.get(0).count());
        assertEquals("công nghệ", top.get(1).bigram());
        assertEquals(15, top.get(1).count());
        assertEquals("ngôn ngữ", top.get(2).bigram());
        assertEquals(10, top.get(2).count());
    }

    @Test
    @DisplayName("F16-07: getTopBigrams tie-break theo bảng chữ cái tiếng Việt khi cùng tần suất")
    void testGetTopBigrams_tieBreak_alphabeticalOrder() {
        Map<String, Integer> counts = Map.of(
                "văn bản", 5,
                "an toàn", 5,
                "dữ liệu", 5,
                "bảo mật", 5
        );
        List<BigramStat> top = service.getTopBigrams(counts, 4);

        assertEquals(4, top.size());
        assertEquals("an toàn", top.get(0).bigram());
        assertEquals("bảo mật", top.get(1).bigram());
        assertEquals("dữ liệu", top.get(2).bigram());
        assertEquals("văn bản", top.get(3).bigram());
    }

    @Test
    @DisplayName("F16-08: Tích hợp TextAnalyzer.analyzeBigrams trích xuất top bigram từ tệp văn bản mẫu")
    void testTextAnalyzer_analyzeBigrams_integration() throws FileProcessingException {
        Path path = Path.of("data/vanban1_nfc.txt");
        List<BigramStat> top5 = textAnalyzer.analyzeBigrams(path, 5);

        assertNotNull(top5);
        assertFalse(top5.isEmpty());
        assertTrue(top5.size() <= 5);

        // Kiểm tra thứ tự giảm dần
        for (int i = 0; i < top5.size() - 1; i++) {
            assertTrue(top5.get(i).count() >= top5.get(i + 1).count(),
                    "Top bigram phải được sắp xếp theo tần suất giảm dần");
        }

        // Kiểm tra ngoại lệ với đường dẫn tệp không tồn tại
        assertThrows(FileProcessingException.class, () -> textAnalyzer.analyzeBigrams(Path.of("khong_ton_tai.txt"), 5));
    }
}
