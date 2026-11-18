package vn.edu.dau.ajp201.de07.dongthoi;

import vn.edu.dau.ajp201.de07.model.BenchmarkResult;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * Bộ xử lý phân tích đồng thời nhiều tệp văn bản bằng ExecutorService và ConcurrentHashMap.
 * Phục vụ chức năng: F08 (Đếm song song nhiều tệp), F09 (Đo và so sánh thời gian benchmark).
 */
public class ParallelBatchAnalyzer {
    private final ExecutorService threadPool;
    private final TextAnalyzer textAnalyzer;

    public ParallelBatchAnalyzer(ExecutorService threadPool, TextAnalyzer textAnalyzer) {
        this.threadPool = threadPool;
        this.textAnalyzer = textAnalyzer;
    }

    /**
     * Đếm nhiều tệp văn bản song song qua Callable và gộp bằng ConcurrentHashMap.merge.
     */
    public Map<String, Integer> countMultipleFiles(List<Path> files) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Đo lường và so sánh thời gian chạy tuần tự vs song song trên danh sách tệp.
     */
    public BenchmarkResult runBenchmark(List<Path> files) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
