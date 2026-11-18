package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.BigramStat;

import java.util.List;
import java.util.Map;

/**
 * Dịch vụ thống kê các cặp từ liền nhau (bigram) trong văn bản.
 * Phục vụ chức năng mở rộng: F16* (Thống kê cặp từ liền nhau).
 */
public class BigramService {

    public BigramService() {
    }

    /**
     * Trích xuất và đếm tần suất các cặp từ liền kề từ danh sách từ.
     */
    public Map<String, Integer> extractBigrams(List<String> words) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Lấy top-N cặp từ xuất hiện nhiều nhất.
     */
    public List<BigramStat> getTopBigrams(Map<String, Integer> bigramCounts, int n) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
