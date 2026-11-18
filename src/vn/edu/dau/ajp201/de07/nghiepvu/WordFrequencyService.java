package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.WordStat;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Dịch vụ thống kê tần suất xuất hiện của các từ.
 * Phục vụ chức năng: F04 (Đếm tần suất từ bằng HashMap), F05 (Lấy N từ xuất hiện nhiều nhất).
 */
public class WordFrequencyService {
    private final StopWordFilter stopWordFilter;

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
     */
    public List<WordStat> getTopN(Map<String, Integer> counts, int n) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Sắp xếp bảng tần suất từ theo thứ tự bảng chữ cái bằng TreeMap.
     */
    public Map<String, Integer> sortAlphabetical(Map<String, Integer> counts) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
