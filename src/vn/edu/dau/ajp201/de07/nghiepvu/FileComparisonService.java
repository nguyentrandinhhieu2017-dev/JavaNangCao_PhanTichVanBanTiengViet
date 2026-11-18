package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.ComparisonResult;

import java.util.Map;
import java.util.Set;

/**
 * Dịch vụ so sánh sự trùng khớp và khác biệt từ vựng giữa hai tệp văn bản.
 * Phục vụ chức năng: F11 (So sánh hai tệp: từ chung và từ riêng).
 */
public class FileComparisonService {

    public FileComparisonService() {
    }

    /**
     * So sánh hai bảng từ vựng để trích xuất từ chung và từ riêng.
     */
    public ComparisonResult compare(Map<String, Integer> wordsFile1, Map<String, Integer> wordsFile2) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Lấy tập hợp các từ xuất hiện ở cả hai tệp (Set retainAll).
     */
    public Set<String> getCommonWords(Set<String> set1, Set<String> set2) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Lấy tập hợp các từ chỉ xuất hiện ở tệp 1 (Set removeAll).
     */
    public Set<String> getUniqueWords(Set<String> set1, Set<String> set2) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
