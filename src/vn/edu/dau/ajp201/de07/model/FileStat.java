package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;
import java.util.List;

/**
 * Record DTO đóng gói toàn bộ kết quả phân tích thống kê của một tệp văn bản.
 * Phục vụ chức năng: F03, F04, F05, F06, F10 (Trả bảng thống kê qua socket).
 *
 * @param fileName Tên hoặc đường dẫn tệp đã phân tích
 * @param totalWords Tổng số từ trong tệp
 * @param topWords Danh sách top-N từ xuất hiện nhiều nhất
 * @param sentenceStat Thống kê về số câu và độ dài câu trung bình
 */
public record FileStat(
        String fileName,
        int totalWords,
        List<WordStat> topWords,
        SentenceStat sentenceStat
) implements Serializable {
}
