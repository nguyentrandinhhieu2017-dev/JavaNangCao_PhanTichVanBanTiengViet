package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.SentenceStat;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Dịch vụ phân tích số lượng câu và độ dài trung bình của câu.
 * Phục vụ chức năng: F06 (Đếm số câu và tính độ dài câu trung bình).
 */
public class SentenceAnalyzerService {
    private static final Pattern SENTENCE_SPLIT_PATTERN = Pattern.compile("[.?!]+");
    private final TextTokenizer tokenizer;

    public SentenceAnalyzerService() {
        this(new TextTokenizer());
    }

    public SentenceAnalyzerService(TextTokenizer tokenizer) {
        this.tokenizer = tokenizer != null ? tokenizer : new TextTokenizer();
    }

    /**
     * Phân tích các dòng văn bản để tính tổng số câu và độ dài câu trung bình (OptionalDouble).
     *
     * @param lines Danh sách các dòng văn bản
     * @return SentenceStat chứa tổng số câu và độ dài trung bình (số từ/câu)
     */
    public SentenceStat analyzeSentences(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return new SentenceStat(0, 0.0);
        }

        // Lọc các dòng hợp lệ và gộp thành chuỗi văn bản hoàn chỉnh
        String fullText = lines.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.joining(" "));

        if (fullText.trim().isEmpty()) {
            return new SentenceStat(0, 0.0);
        }

        // Chuẩn hóa Unicode NFC trước khi tách câu
        String normalizedText = tokenizer.normalizeUnicode(fullText);

        // Tách câu bằng regex [.?!]+ và lọc các câu hợp lệ chứa ít nhất một từ
        List<String> validSentences = SENTENCE_SPLIT_PATTERN.splitAsStream(normalizedText)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> tokenizer.tokenizeWords(s).findAny().isPresent())
                .toList();

        if (validSentences.isEmpty()) {
            return new SentenceStat(0, 0.0);
        }

        // Tính độ dài (số từ) cho từng câu qua IntStream và tính trung bình qua OptionalDouble
        double averageLength = calcAverage(validSentences.stream()
                .mapToInt(s -> (int) tokenizer.tokenizeWords(s).count()));

        return new SentenceStat(validSentences.size(), averageLength);
    }

    /**
     * Tính giá trị trung bình từ IntStream bằng Stream.average() -> OptionalDouble.
     * Tránh chia cho 0 hoặc trả về NaN khi luồng rỗng.
     *
     * @param stream IntStream chứa độ dài các câu
     * @return Giá trị trung bình hoặc 0.0 nếu rỗng
     */
    private double calcAverage(IntStream stream) {
        if (stream == null) {
            return 0.0;
        }
        OptionalDouble avg = stream.average();
        return avg.orElse(0.0);
    }

    /**
     * Phương thức tiện ích phân tích câu từ danh sách dòng.
     */
    public SentenceStat analyze(List<String> lines) {
        return analyzeSentences(lines);
    }

    /**
     * Phương thức tiện ích phân tích câu từ chuỗi văn bản đơn.
     */
    public SentenceStat analyze(String text) {
        if (text == null) {
            return new SentenceStat(0, 0.0);
        }
        return analyzeSentences(List.of(text));
    }
}
