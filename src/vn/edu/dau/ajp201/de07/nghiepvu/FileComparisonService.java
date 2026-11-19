package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.ComparisonResult;

import java.util.*;

/**
 * Dịch vụ so sánh sự trùng khớp và khác biệt từ vựng giữa hai tệp văn bản.
 * Áp dụng các thao tác tập hợp trên Set: retainAll (giao) và removeAll (hiệu).
 * Phục vụ chức năng: F11 (So sánh hai tệp: từ chung và từ riêng).
 */
public class FileComparisonService {

    public FileComparisonService() {
    }

    /**
     * So sánh hai bảng từ vựng để trích xuất từ chung và từ riêng.
     *
     * @param wordsFile1 Bảng thống kê từ vựng của tệp 1
     * @param wordsFile2 Bảng thống kê từ vựng của tệp 2
     * @return ComparisonResult chứa từ chung và từ riêng của từng tệp
     */
    public ComparisonResult compare(Map<String, Integer> wordsFile1, Map<String, Integer> wordsFile2) {
        Set<String> keys1 = (wordsFile1 != null) ? wordsFile1.keySet() : Collections.emptySet();
        Set<String> keys2 = (wordsFile2 != null) ? wordsFile2.keySet() : Collections.emptySet();

        Set<String> common = getCommonWords(keys1, keys2);
        Set<String> unique1 = getUniqueWords(keys1, keys2);
        Set<String> unique2 = getUniqueWords(keys2, keys1);

        return new ComparisonResult(common, unique1, unique2);
    }

    /**
     * Lấy tập hợp các từ xuất hiện ở cả hai tệp (phép giao dùng Set.retainAll).
     *
     * @param set1 Tập từ thứ nhất
     * @param set2 Tập từ thứ hai
     * @return Tập hợp các từ chung (được sắp xếp theo thứ tự từ điển)
     */
    public Set<String> getCommonWords(Set<String> set1, Set<String> set2) {
        if (set1 == null || set1.isEmpty() || set2 == null || set2.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = new TreeSet<>(set1);
        result.retainAll(set2);
        return result;
    }

    /**
     * Tương đương getCommonWords theo sơ đồ lớp UML.
     */
    public Set<String> getCommon(Set<String> set1, Set<String> set2) {
        return getCommonWords(set1, set2);
    }

    /**
     * Lấy tập hợp các từ chỉ xuất hiện ở tệp 1 (phép hiệu dùng Set.removeAll).
     *
     * @param set1 Tập từ nguồn
     * @param set2 Tập từ cần loại bỏ
     * @return Tập hợp các từ chỉ có trong set1
     */
    public Set<String> getUniqueWords(Set<String> set1, Set<String> set2) {
        if (set1 == null || set1.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = new TreeSet<>(set1);
        if (set2 != null && !set2.isEmpty()) {
            result.removeAll(set2);
        }
        return result;
    }

    /**
     * Tương đương getUniqueWords theo sơ đồ lớp UML.
     */
    public Set<String> getUnique(Set<String> set1, Set<String> set2) {
        return getUniqueWords(set1, set2);
    }

    /**
     * Tính toán chỉ số tương đồng Jaccard giữa hai tập từ [0.0 - 1.0].
     * Jaccard = |A ∩ B| / |A ∪ B|.
     * Tránh chia cho 0 khi cả hai tập đều rỗng.
     *
     * @param set1 Tập từ thứ nhất
     * @param set2 Tập từ thứ hai
     * @return Tỉ lệ tương đồng từ 0.0 đến 1.0
     */
    public double calculateSimilarity(Set<String> set1, Set<String> set2) {
        if (set1 == null && set2 == null) {
            return 0.0;
        }
        Set<String> s1 = (set1 != null) ? set1 : Collections.emptySet();
        Set<String> s2 = (set2 != null) ? set2 : Collections.emptySet();

        Set<String> union = new HashSet<>(s1);
        union.addAll(s2);
        if (union.isEmpty()) {
            return 0.0;
        }

        Set<String> common = new HashSet<>(s1);
        common.retainAll(s2);
        return (double) common.size() / union.size();
    }
}
