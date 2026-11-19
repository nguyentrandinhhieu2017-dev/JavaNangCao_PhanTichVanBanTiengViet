package vn.edu.dau.ajp201.de07.dongthoi;

import vn.edu.dau.ajp201.de07.model.BenchmarkResult;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

/**
 * Bộ xử lý phân tích đồng thời nhiều tệp văn bản bằng ExecutorService và ConcurrentHashMap.
 * Phục vụ chức năng: F08 (Đếm song song nhiều tệp), F09 (Đo và so sánh thời gian benchmark).
 */
public class ParallelBatchAnalyzer implements AutoCloseable {

    private final ExecutorService threadPool;
    private final TextAnalyzer textAnalyzer;

    public ParallelBatchAnalyzer(ExecutorService threadPool, TextAnalyzer textAnalyzer) {
        this.threadPool = threadPool != null ? threadPool : Executors.newFixedThreadPool(
                Math.max(1, Runtime.getRuntime().availableProcessors()));
        this.textAnalyzer = textAnalyzer != null ? textAnalyzer : new TextAnalyzer();
    }

    public ParallelBatchAnalyzer(int threadPoolSize, TextAnalyzer textAnalyzer) {
        if (threadPoolSize <= 0) {
            throw new IllegalArgumentException("Số luồng trong bể phải lớn hơn 0: " + threadPoolSize);
        }
        this.threadPool = Executors.newFixedThreadPool(threadPoolSize);
        this.textAnalyzer = textAnalyzer != null ? textAnalyzer : new TextAnalyzer();
    }

    public ParallelBatchAnalyzer(TextAnalyzer textAnalyzer) {
        this(Executors.newFixedThreadPool(Math.max(1, Runtime.getRuntime().availableProcessors())), textAnalyzer);
    }

    public ParallelBatchAnalyzer() {
        this(new TextAnalyzer());
    }

    /**
     * Đếm nhiều tệp văn bản song song qua Callable và gộp bằng ConcurrentHashMap.merge (F08).
     *
     * @param files Danh sách đường dẫn tệp cần thống kê
     * @return Map chứa tổng tần suất từ của tất cả các tệp gộp lại
     * @throws FileProcessingException Nếu tệp không tồn tại hoặc lỗi đọc I/O
     */
    public Map<String, Integer> countMultipleFiles(List<Path> files) throws FileProcessingException {
        if (files == null || files.isEmpty()) {
            return new ConcurrentHashMap<>();
        }

        // Kiểm tra hợp lệ các tệp trước khi đưa vào hàng đợi luồng
        for (Path file : files) {
            if (file == null || !Files.exists(file) || !Files.isRegularFile(file)) {
                throw new FileProcessingException("Tệp không tồn tại hoặc không hợp lệ: " + file, file);
            }
        }

        ConcurrentHashMap<String, Integer> resultMap = new ConcurrentHashMap<>();

        // Khởi tạo tác vụ Callable cho từng tệp
        List<Callable<Map<String, Integer>>> tasks = files.stream()
                .<Callable<Map<String, Integer>>>map(file -> () -> {
                    Map<String, Integer> singleCounts = countSingleFile(file);
                    // Merge đồng thời vào ConcurrentHashMap dùng chung từ nhiều luồng
                    singleCounts.forEach((word, count) -> resultMap.merge(word, count, Integer::sum));
                    return singleCounts;
                })
                .toList();

        List<Future<Map<String, Integer>>> futures;
        try {
            futures = threadPool.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FileProcessingException("Quá trình xử lý song song bị gián đoạn", null, e);
        }

        // Chờ tất cả tác vụ hoàn thành và kiểm tra ngoại lệ
        for (Future<Map<String, Integer>> future : futures) {
            try {
                future.get();
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof FileProcessingException fpe) {
                    throw fpe;
                }
                throw new FileProcessingException("Lỗi xử lý tệp trong luồng con: " + cause.getMessage(), null, cause);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new FileProcessingException("Quá trình nhận kết quả song song bị gián đoạn", null, e);
            }
        }

        return resultMap;
    }

    /**
     * Đo lường và so sánh thời gian chạy tuần tự vs song song trên danh sách tệp (F09).
     *
     * @param files Danh sách đường dẫn tệp cần đo
     * @return BenchmarkResult chứa thời gian tuần tự (ms), song song (ms) và speedup
     * @throws FileProcessingException Nếu danh sách rỗng, null hoặc tệp không tồn tại
     */
    public BenchmarkResult runBenchmark(List<Path> files) throws FileProcessingException {
        if (files == null || files.isEmpty()) {
            throw new FileProcessingException("Danh sách tệp benchmark không được để trống hoặc null");
        }
        for (Path file : files) {
            if (file == null || !Files.exists(file) || !Files.isRegularFile(file)) {
                throw new FileProcessingException("Tệp không tồn tại hoặc không hợp lệ: " + file, file);
            }
        }

        // 1. Đo thời gian xử lý tuần tự (F04: HashMap.merge)
        long startSeq = System.nanoTime();
        Map<String, Integer> seqMap = new HashMap<>();
        for (Path file : files) {
            Map<String, Integer> singleCounts = countSingleFile(file);
            singleCounts.forEach((k, v) -> seqMap.merge(k, v, Integer::sum));
        }
        long endSeq = System.nanoTime();
        long seqDurationNs = endSeq - startSeq;

        // 2. Đo thời gian xử lý song song (F08: ExecutorService + ConcurrentHashMap.merge)
        long startPar = System.nanoTime();
        Map<String, Integer> parMap = countMultipleFiles(files);
        long endPar = System.nanoTime();
        long parDurationNs = endPar - startPar;

        // Quy đổi sang milliseconds, đảm bảo tối thiểu 1 ms để tránh chia cho 0 và đáp ứng yêu cầu > 0
        long seqTimeMs = Math.max(1, TimeUnit.NANOSECONDS.toMillis(seqDurationNs));
        long parTimeMs = Math.max(1, TimeUnit.NANOSECONDS.toMillis(parDurationNs));
        double speedup = (double) seqTimeMs / parTimeMs;

        return new BenchmarkResult(seqTimeMs, parTimeMs, speedup);
    }

    /**
     * Đọc và đếm tần suất từ của một tệp văn bản đơn lẻ bằng try-with-resources.
     */
    private Map<String, Integer> countSingleFile(Path filePath) throws FileProcessingException {
        if (filePath == null || !Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new FileProcessingException("Tệp không tồn tại hoặc không hợp lệ: " + filePath, filePath);
        }
        try (Stream<String> lines = Files.lines(filePath, StandardCharsets.UTF_8)) {
            Stream<String> words = lines.flatMap(textAnalyzer.getTokenizer()::tokenizeWords);
            return textAnalyzer.getWordService().countWords(words);
        } catch (IOException e) {
            throw new FileProcessingException("Lỗi đọc tệp văn bản: " + filePath, filePath, e);
        }
    }

    /**
     * Đóng an toàn ExecutorService bằng shutdown() và awaitTermination.
     */
    public void shutdown() {
        if (threadPool != null && !threadPool.isShutdown()) {
            threadPool.shutdown();
            try {
                if (!threadPool.awaitTermination(3, TimeUnit.SECONDS)) {
                    threadPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                threadPool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void close() {
        shutdown();
    }

    public ExecutorService getThreadPool() {
        return threadPool;
    }

    public TextAnalyzer getTextAnalyzer() {
        return textAnalyzer;
    }
}
