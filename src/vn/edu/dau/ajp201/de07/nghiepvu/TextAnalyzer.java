package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.ComparisonResult;
import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.SentenceStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Lớp Facade cung cấp giao diện nghiệp vụ cấp cao phân tích văn bản độc lập với Socket mạng.
 * Phục vụ chức năng: F03, F04, F05, F06, F11, F15*, F16*.
 */
public class TextAnalyzer {
    private final TextTokenizer tokenizer;
    private final WordFrequencyService wordService;
    private final SentenceAnalyzerService sentenceService;
    private final FileComparisonService compareService;
    private final StopWordFilter stopWordFilter;
    private final BigramService bigramService;

    public TextAnalyzer() {
        this(new TextTokenizer(), new WordFrequencyService(), new SentenceAnalyzerService(),
                new FileComparisonService(), new StopWordFilter(), new BigramService());
    }

    public TextAnalyzer(TextTokenizer tokenizer,
                        WordFrequencyService wordService,
                        SentenceAnalyzerService sentenceService,
                        FileComparisonService compareService,
                        StopWordFilter stopWordFilter,
                        BigramService bigramService) {
        this.tokenizer = tokenizer;
        this.wordService = wordService;
        this.sentenceService = sentenceService;
        this.compareService = compareService;
        this.stopWordFilter = stopWordFilter;
        this.bigramService = bigramService;
    }

    /**
     * Đọc tệp văn bản và phân tích tần suất từ, top-N, số câu và độ dài trung bình.
     * Kết hợp F03 (TextTokenizer), F04 (WordFrequencyService.countWords),
     * F05 (WordFrequencyService.getTopN) và F06 (SentenceAnalyzerService.analyzeSentences).
     *
     * @param filePath Đường dẫn tệp văn bản
     * @param topN Số lượng từ xuất hiện nhiều nhất cần trích xuất
     * @param useStopWords Cờ kích hoạt lọc từ dừng (F15*)
     * @return FileStat chứa thông tin thống kê hoàn chỉnh của tệp
     * @throws FileProcessingException nếu tệp không tồn tại, đường dẫn rỗng hoặc lỗi I/O
     */
    public FileStat analyze(Path filePath, int topN, boolean useStopWords) throws FileProcessingException {
        if (filePath == null || filePath.toString().trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp không được rỗng hoặc null", filePath);
        }
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new FileProcessingException("Tệp không tồn tại hoặc không phải là tệp thông thường: " + filePath, filePath);
        }

        List<String> lines;
        try (Stream<String> lineStream = Files.lines(filePath, StandardCharsets.UTF_8)) {
            lines = lineStream.toList();
        } catch (IOException e) {
            throw new FileProcessingException("Lỗi khi đọc tệp văn bản: " + filePath, filePath, e);
        }

        // F06: Phân tích số câu và độ dài trung bình
        SentenceStat sentenceStat = sentenceService.analyzeSentences(lines);

        // F03: Tách từ
        List<String> allWords = lines.stream()
                .flatMap(tokenizer::tokenizeWords)
                .toList();

        int totalWords = allWords.size();

        // Xử lý từ dừng (F15*) nếu được kích hoạt và đã cài đặt
        Stream<String> wordStream = allWords.stream();
        if (useStopWords && stopWordFilter != null) {
            try {
                wordStream = stopWordFilter.filter(wordStream);
            } catch (UnsupportedOperationException ignored) {
                // Tạm thời bỏ qua nếu F15 chưa được cài đặt theo tài liệu đặc tả
            }
        }

        // F04: Đếm tần suất từ bằng HashMap.merge
        Map<String, Integer> counts = wordService.countWords(wordStream);

        // F05: Trích xuất top-N từ xuất hiện nhiều nhất
        List<WordStat> topWords = wordService.getTopN(counts, topN);

        // Tên tệp hiển thị
        String fileName = filePath.getFileName() != null ? filePath.getFileName().toString() : filePath.toString();

        return new FileStat(fileName, totalWords, topWords, sentenceStat);
    }

    /**
     * Quá tải tiện ích phân tích với useStopWords mặc định là false.
     */
    public FileStat analyze(Path filePath, int topN) throws FileProcessingException {
        return analyze(filePath, topN, false);
    }

    /**
     * Quá tải tiện ích phân tích từ đường dẫn dạng String.
     */
    public FileStat analyze(String filePath, int topN, boolean useStopWords) throws FileProcessingException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp không được rỗng hoặc null");
        }
        return analyze(Path.of(filePath), topN, useStopWords);
    }

    /**
     * So sánh từ vựng giữa hai tệp văn bản.
     */
    public ComparisonResult compareFiles(Path file1, Path file2) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    public TextTokenizer getTokenizer() {
        return tokenizer;
    }

    public WordFrequencyService getWordService() {
        return wordService;
    }

    public SentenceAnalyzerService getSentenceService() {
        return sentenceService;
    }

    public FileComparisonService getCompareService() {
        return compareService;
    }

    public StopWordFilter getStopWordFilter() {
        return stopWordFilter;
    }

    public BigramService getBigramService() {
        return bigramService;
    }
}
