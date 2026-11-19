package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.ComparisonResult;
import vn.edu.dau.ajp201.de07.nghiepvu.FileComparisonService;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho chức năng F11 (So sánh hai tệp: từ chung và từ riêng).
 * Áp dụng quy trình TDD trong .agent/workflows/tdd.md.
 */
public class FileComparisonServiceTest {

    private FileComparisonService comparisonService;

    @BeforeEach
    void setUp() {
        comparisonService = new FileComparisonService();
    }

    // =========================================================================
    // 1. Kiểm thử phép giao (commonWords - retainAll)
    // =========================================================================

    @Test
    @DisplayName("F11-01: getCommonWords trích xuất chính xác tập từ chung giữa 2 tập hợp")
    void testGetCommonWords_returnsIntersection() {
        Set<String> set1 = Set.of("đại", "học", "kiến", "trúc", "đà", "nẵng");
        Set<String> set2 = Set.of("học", "viện", "công", "nghệ", "đà", "nẵng");

        Set<String> common = comparisonService.getCommonWords(set1, set2);

        assertEquals(Set.of("học", "đà", "nẵng"), common);
        // Đảm bảo không làm thay đổi tập dữ liệu gốc đầu vào
        assertEquals(6, set1.size());
        assertEquals(6, set2.size());
    }

    @Test
    @DisplayName("F11-02: getCommon là alias cho getCommonWords theo đúng sơ đồ UML")
    void testGetCommon_umlMethodAlias() {
        Set<String> set1 = Set.of("java", "python", "golang");
        Set<String> set2 = Set.of("java", "rust", "golang");

        Set<String> common = comparisonService.getCommon(set1, set2);
        assertEquals(Set.of("java", "golang"), common);
    }

    // =========================================================================
    // 2. Kiểm thử phép hiệu (uniqueWords - removeAll)
    // =========================================================================

    @Test
    @DisplayName("F11-03: getUniqueWords trích xuất chính xác các từ chỉ có ở tập 1")
    void testGetUniqueWords_returnsDifference() {
        Set<String> set1 = Set.of("đại", "học", "kiến", "trúc");
        Set<String> set2 = Set.of("học", "viện", "công", "nghệ");

        Set<String> unique1 = comparisonService.getUniqueWords(set1, set2);
        assertEquals(Set.of("đại", "kiến", "trúc"), unique1);

        Set<String> unique2 = comparisonService.getUniqueWords(set2, set1);
        assertEquals(Set.of("viện", "công", "nghệ"), unique2);

        // Đảm bảo không làm thay đổi tập dữ liệu gốc
        assertEquals(4, set1.size());
        assertEquals(4, set2.size());
    }

    @Test
    @DisplayName("F11-04: getUnique là alias cho getUniqueWords theo đúng sơ đồ UML")
    void testGetUnique_umlMethodAlias() {
        Set<String> set1 = Set.of("a", "b", "c");
        Set<String> set2 = Set.of("b", "c", "d");

        Set<String> unique = comparisonService.getUnique(set1, set2);
        assertEquals(Set.of("a"), unique);
    }

    // =========================================================================
    // 3. Kiểm thử phương thức compare(Map, Map)
    // =========================================================================

    @Test
    @DisplayName("F11-05: compare nhận hai Map tần suất từ và trả về ComparisonResult chính xác")
    void testCompare_withFrequencyMaps() {
        Map<String, Integer> map1 = Map.of(
                "đại", 2,
                "học", 5,
                "kiến", 1,
                "trúc", 1
        );
        Map<String, Integer> map2 = Map.of(
                "học", 3,
                "viện", 2,
                "công", 1,
                "nghệ", 4
        );

        ComparisonResult result = comparisonService.compare(map1, map2);

        assertNotNull(result, "ComparisonResult không được null");
        assertEquals(Set.of("học"), result.commonWords(), "Từ chung phải là 'học'");
        assertEquals(Set.of("đại", "kiến", "trúc"), result.uniqueWordsFile1(), "Từ riêng tệp 1");
        assertEquals(Set.of("viện", "công", "nghệ"), result.uniqueWordsFile2(), "Từ riêng tệp 2");
    }

    // =========================================================================
    // 4. Kiểm thử các trường hợp biên: Giống hệt nhau, Hoàn toàn khác nhau, Tập rỗng
    // =========================================================================

    @Test
    @DisplayName("F11-06: Hai tập từ giống hệt nhau -> từ riêng rỗng và tỉ lệ tương đồng = 1.0 (100%)")
    void testCompare_identicalWordSets() {
        Map<String, Integer> map1 = Map.of("lập", 2, "trình", 3, "mạng", 1);
        Map<String, Integer> map2 = Map.of("lập", 1, "trình", 1, "mạng", 4);

        ComparisonResult result = comparisonService.compare(map1, map2);

        assertEquals(Set.of("lập", "trình", "mạng"), result.commonWords());
        assertTrue(result.uniqueWordsFile1().isEmpty(), "Từ riêng tệp 1 phải rỗng");
        assertTrue(result.uniqueWordsFile2().isEmpty(), "Từ riêng tệp 2 phải rỗng");
        assertEquals(1.0, result.similarityRate(), 0.0001, "Tỉ lệ tương đồng của 2 tập giống hệt phải là 1.0");
        assertEquals(1.0, comparisonService.calculateSimilarity(map1.keySet(), map2.keySet()), 0.0001);
    }

    @Test
    @DisplayName("F11-07: Hai tập từ hoàn toàn khác nhau -> từ chung rỗng và tỉ lệ tương đồng = 0.0")
    void testCompare_disjointWordSets() {
        Map<String, Integer> map1 = Map.of("mèo", 2, "chuột", 1);
        Map<String, Integer> map2 = Map.of("xe", 3, "máy", 2, "ô", 1, "tô", 1);

        ComparisonResult result = comparisonService.compare(map1, map2);

        assertTrue(result.commonWords().isEmpty(), "Tập từ chung phải rỗng");
        assertEquals(Set.of("mèo", "chuột"), result.uniqueWordsFile1());
        assertEquals(Set.of("xe", "máy", "ô", "tô"), result.uniqueWordsFile2());
        assertEquals(0.0, result.similarityRate(), 0.0001, "Tỉ lệ tương đồng phải là 0.0");
        assertEquals(0.0, comparisonService.calculateSimilarity(map1.keySet(), map2.keySet()), 0.0001);
    }

    @Test
    @DisplayName("F11-08: Một hoặc cả hai tập rỗng -> tỉ lệ tương đồng = 0.0, không bị NaN hoặc chia cho 0")
    void testCompare_emptyOrNullSets_noDivisionByZero() {
        Map<String, Integer> emptyMap1 = Collections.emptyMap();
        Map<String, Integer> emptyMap2 = Collections.emptyMap();

        // Cả hai rỗng
        ComparisonResult bothEmpty = comparisonService.compare(emptyMap1, emptyMap2);
        assertTrue(bothEmpty.commonWords().isEmpty());
        assertTrue(bothEmpty.uniqueWordsFile1().isEmpty());
        assertTrue(bothEmpty.uniqueWordsFile2().isEmpty());
        assertEquals(0.0, bothEmpty.similarityRate(), 0.0001);
        assertFalse(Double.isNaN(bothEmpty.similarityRate()), "similarityRate không được là NaN");
        assertFalse(Double.isInfinite(bothEmpty.similarityRate()), "similarityRate không được là Infinite");

        // Một rỗng, một có dữ liệu
        Map<String, Integer> nonEmptyMap = Map.of("kiến", 1, "trúc", 2);
        ComparisonResult oneEmpty = comparisonService.compare(emptyMap1, nonEmptyMap);
        assertTrue(oneEmpty.commonWords().isEmpty());
        assertTrue(oneEmpty.uniqueWordsFile1().isEmpty());
        assertEquals(Set.of("kiến", "trúc"), oneEmpty.uniqueWordsFile2());
        assertEquals(0.0, oneEmpty.similarityRate(), 0.0001);
        assertFalse(Double.isNaN(oneEmpty.similarityRate()));

        // null map an toàn
        ComparisonResult nullSafeResult = comparisonService.compare(null, null);
        assertNotNull(nullSafeResult);
        assertEquals(0.0, nullSafeResult.similarityRate(), 0.0001);
    }
}
