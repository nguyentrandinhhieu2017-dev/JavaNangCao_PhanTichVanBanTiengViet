package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.WordStat;

import java.text.Collator;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Stream;

/**
 * Dịch vụ thống kê tần suất xuất hiện của các từ.
 * Phục vụ chức năng: F04 (Đếm tần suất từ bằng HashMap), F05 (Lấy N từ xuất hiện nhiều nhất).
 */
public class WordFrequencyService {
    private final StopWordFilter stopWordFilter;
    private static final Locale VIETNAMESE_LOCALE = Locale.of("vi", "VN");

    public WordFrequencyService() {
        this(null);
    }

    public WordFrequencyService(StopWordFilter stopWordFilter) {
        this.stopWordFilter = stopWordFilter;
    }

    /**
     * Đếm tần suất từ xuất hiện trong luồng từ bằng HashMap.merge.
     * Tự động chuẩn hóa chữ thường, chuẩn hóa Unicode NFC và bỏ qua các phần tử null/rỗng.
     *
     * @param words Luồng các từ cần thống kê
     * @return Map chứa tần suất xuất hiện của từng từ (khóa là từ viết thường chuẩn NFC)
     */
    public Map<String, Integer> countWords(Stream<String> words) {
        if (words == null) {
            return new HashMap<>();
        }

        Map<String, Integer> frequencyMap = new HashMap<>();
        words.filter(Objects::nonNull)
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .map(word -> Normalizer.normalize(word, Normalizer.Form.NFC))
                .map(String::toLowerCase)
                .forEach(word -> frequencyMap.merge(word, 1, Integer::sum));

        return frequencyMap;
    }

    /**
     * Trích xuất top-N từ xuất hiện nhiều nhất bằng Streams sorted và limit.
     * Thứ tự chính giảm dần theo tần suất (count). Nếu cùng tần suất (tie-breaker),
     * sắp xếp phụ theo bảng chữ cái tiếng Việt A-Z.
     *
     * @param counts Map chứa tần suất từ
     * @param n Số lượng từ nhiều nhất cần lấy
     * @return Danh sách WordStat của top-N từ (rỗng nếu counts rỗng/null hoặc n <= 0)
     */
    public List<WordStat> getTopN(Map<String, Integer> counts, int n) {
        if (counts == null || counts.isEmpty() || n <= 0) {
            return Collections.emptyList();
        }

        Collator collator = Collator.getInstance(VIETNAMESE_LOCALE);
        Comparator<Map.Entry<String, Integer>> comparator =
                Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry::getKey, collator);

        return counts.entrySet().stream()
                .filter(entry -> entry.getKey() != null && entry.getValue() != null)
                .sorted(comparator)
                .limit(n)
                .map(entry -> new WordStat(entry.getKey(), entry.getValue()))
                .toList();
    }

    /**
     * Sắp xếp bảng tần suất từ theo thứ tự bảng chữ cái bằng TreeMap.
     * Sử dụng Collator theo Locale tiếng Việt để đảm bảo thứ tự A-Z chính xác.
     *
     * @param counts Map chứa tần suất từ
     * @return TreeMap với các khóa được sắp xếp theo thứ tự bảng chữ cái tiếng Việt
     */
    public Map<String, Integer> sortAlphabetical(Map<String, Integer> counts) {
        Collator collator = Collator.getInstance(VIETNAMESE_LOCALE);
        Map<String, Integer> sortedMap = new TreeMap<>(collator);

        if (counts != null) {
            counts.forEach((word, count) -> {
                if (word != null && count != null) {
                    sortedMap.put(word, count);
                }
            });
        }

        return sortedMap;
    }
}
