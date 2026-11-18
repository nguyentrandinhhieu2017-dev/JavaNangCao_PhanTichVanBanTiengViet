package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;

/**
 * Record lưu trữ thông tin thống kê về câu trong văn bản.
 * Phục vụ chức năng: F06 (Đếm số câu và tính độ dài câu trung bình).
 *
 * @param sentenceCount Tổng số câu trong văn bản
 * @param averageLength Độ dài trung bình của câu (số từ/câu)
 */
public record SentenceStat(int sentenceCount, double averageLength) implements Serializable {
}
