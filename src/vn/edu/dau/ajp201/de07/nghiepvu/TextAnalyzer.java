package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.ComparisonResult;
import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;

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
     */
    public FileStat analyze(Path filePath, int topN, boolean useStopWords) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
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
