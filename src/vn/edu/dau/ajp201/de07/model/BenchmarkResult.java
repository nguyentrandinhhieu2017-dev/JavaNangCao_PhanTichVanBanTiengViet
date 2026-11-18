package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;

/**
 * Record lưu trữ kết quả đo thời gian thực thi giữa xử lý tuần tự và song song.
 * Phục vụ chức năng: F09 (Đo và so sánh thời gian: song song vs tuần tự).
 *
 * @param seqTimeMs Thời gian xử lý tuần tự (milliseconds)
 * @param parTimeMs Thời gian xử lý song song với ThreadPool (milliseconds)
 * @param speedup Hệ số tăng tốc (seqTimeMs / parTimeMs)
 */
public record BenchmarkResult(
        long seqTimeMs,
        long parTimeMs,
        double speedup
) implements Serializable {

    /**
     * Kiểm tra xem xử lý song song có nhanh hơn tuần tự hay không.
     */
    public boolean isParallelFaster() {
        return parTimeMs < seqTimeMs;
    }
}
