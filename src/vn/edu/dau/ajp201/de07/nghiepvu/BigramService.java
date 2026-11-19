package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.BigramStat;

import java.text.Collator;
import java.text.Normalizer;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dịch vụ thống kê các cặp từ liền nhau (bigram) trong văn bản.
 * Phục vụ chức năng mở rộng: F16* (Thống kê cặp từ liền nhau).
 */
public class BigramService {

    private Map<String, Integer> counts;

    public BigramService() {
        this.counts = new HashMap<>();
    }

    /**
     * Trích xuất và đếm tần suất các cặp từ liền kề từ danh sách từ.
     * Sử dụng HashMap.merge để cộng dồn tần suất.
     *
     * @param words Danh sách các từ đầu vào (đã hoặc chưa chuẩn hóa)
     * @return Map chứa cặp từ dạng "từ1 từ2" và số lần xuất hiện
     */
    public Map<String, Integer> extractBigrams(List<String> words) {
        if (words == null || words.size() < 2) {
            this.counts = new HashMap<>();
            return new HashMap<>();
        }

        Map<String, Integer> result = new HashMap<>();
        for (int i = 0; i < words.size() - 1; i++) {
            String w1 = normalizeWord(words.get(i));
            String w2 = normalizeWord(words.get(i + 1));

            if (w1.isEmpty() || w2.isEmpty()) {
                continue;
            }

            String bigram = w1 + " " + w2;
            result.merge(bigram, 1, Integer::sum);
        }

        this.counts = result;
        return result;
    }

    /**
     * Lấy top-N cặp từ xuất hiện nhiều nhất từ bảng tần suất chỉ định.
     * Sắp xếp giảm dần theo số lần xuất hiện; nếu trùng số lần thì sắp theo bảng chữ cái tiếng Việt.
     *
     * @param bigramCounts Map chứa các cặp từ và tần suất
     * @param n Số lượng cặp từ cần trích xuất (n > 0)
     * @return Danh sách BigramStat theo thứ tự ưu tiên
     */
    public List<BigramStat> getTopBigrams(Map<String, Integer> bigramCounts, int n) {
        if (bigramCounts == null || bigramCounts.isEmpty() || n <= 0) {
            return List.of();
        }

        Collator viCollator = Collator.getInstance(Locale.of("vi", "VN"));
        Comparator<Map.Entry<String, Integer>> comparator = Comparator
                .<Map.Entry<String, Integer>, Integer>comparing(Map.Entry::getValue, Comparator.reverseOrder())
                .thenComparing(Map.Entry::getKey, viCollator);

        return bigramCounts.entrySet().stream()
                .sorted(comparator)
                .limit(n)
                .map(e -> new BigramStat(e.getKey(), e.getValue()))
                .toList();
    }

    /**
     * Lấy top-N cặp từ từ lần trích xuất gần nhất.
     *
     * @param n Số lượng cặp từ cần lấy
     * @return Danh sách BigramStat
     */
    public List<BigramStat> getTopBigrams(int n) {
        return getTopBigrams(this.counts, n);
    }

    /**
     * Lấy bản đồ tần suất bigram đã tính toán gần nhất.
     */
    public Map<String, Integer> getCounts() {
        return counts != null ? Collections.unmodifiableMap(counts) : Map.of();
    }

    /**
     * Chuẩn hóa từ vựng: loại bỏ khoảng trắng thừa, đưa về chữ thường và dạng chuẩn Unicode NFC.
     */
    private String normalizeWord(String word) {
        if (word == null) {
            return "";
        }
        String trimmed = word.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(trimmed, Normalizer.Form.NFC);
    }
}
