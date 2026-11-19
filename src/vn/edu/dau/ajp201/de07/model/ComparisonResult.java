package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashSet;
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

    public ComparisonResult {
        commonWords = (commonWords == null)
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(commonWords));
        uniqueWordsFile1 = (uniqueWordsFile1 == null)
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(uniqueWordsFile1));
        uniqueWordsFile2 = (uniqueWordsFile2 == null)
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(uniqueWordsFile2));
    }

    /**
     * Tính toán tỉ lệ tương đồng từ vựng (chỉ số Jaccard) giữa hai tệp [0.0 - 1.0].
     * Jaccard = |A ∩ B| / |A ∪ B| = |common| / (|common| + |unique1| + |unique2|).
     * Tránh chia cho 0 khi cả hai tệp đều rỗng từ.
     *
     * @return Tỉ lệ tương đồng từ 0.0 đến 1.0
     */
    public double similarityRate() {
        int unionSize = commonWords.size() + uniqueWordsFile1.size() + uniqueWordsFile2.size();
        if (unionSize == 0) {
            return 0.0;
        }
        return (double) commonWords.size() / unionSize;
    }

    /**
     * Tương đương similarityRate() theo chuẩn Java bean.
     */
    public double getSimilarityRate() {
        return similarityRate();
    }

    /**
     * Tỉ lệ tương đồng quy đổi ra phần trăm [0.0% - 100.0%].
     */
    public double similarityPercentage() {
        return similarityRate() * 100.0;
    }
}
