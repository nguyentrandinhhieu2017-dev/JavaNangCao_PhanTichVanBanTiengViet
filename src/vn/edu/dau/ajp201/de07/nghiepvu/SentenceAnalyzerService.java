package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.SentenceStat;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Dịch vụ phân tích số lượng câu và độ dài trung bình của câu.
 * Phục vụ chức năng: F06 (Đếm số câu và tính độ dài câu trung bình).
 */
public class SentenceAnalyzerService {
    private static final Pattern SENTENCE_SPLIT_PATTERN = Pattern.compile("[.?!]+");

    public SentenceAnalyzerService() {
    }

    /**
     * Phân tích các dòng văn bản để tính tổng số câu và độ dài câu trung bình (OptionalDouble).
     */
    public SentenceStat analyzeSentences(List<String> lines) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
