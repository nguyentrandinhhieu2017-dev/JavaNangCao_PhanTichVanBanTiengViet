package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;
import java.util.Set;

/**
 * Record lưu trữ kết quả so sánh từ vựng giữa hai tệp văn bản.
 * Phục vụ chức năng: F11 (So sánh hai tệp: từ chung và từ riêng).
 *
 * @param commonWords Tập hợp các từ xuất hiện ở cả hai tệp (phép giao)
 * @param uniqueWordsFile1 Tập hợp các từ chỉ xuất hiện ở tệp 1 (phép hiệu)
 * @param uniqueWordsFile2 Tập hợp các từ chỉ xuất hiện ở tệp 2 (phép hiệu)
 */
public record ComparisonResult(
        Set<String> commonWords,
        Set<String> uniqueWordsFile1,
        Set<String> uniqueWordsFile2
) implements Serializable {
}
