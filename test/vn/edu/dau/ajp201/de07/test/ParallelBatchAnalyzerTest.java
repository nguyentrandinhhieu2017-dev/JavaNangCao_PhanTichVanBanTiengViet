package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.dongthoi.ParallelBatchAnalyzer;
import vn.edu.dau.ajp201.de07.mang.ProtocolParser;
import vn.edu.dau.ajp201.de07.model.BenchmarkResult;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;
import vn.edu.dau.ajp201.de07.ngoaile.InvalidCommandException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho ParallelBatchAnalyzer (F08, F09) và lệnh BENCHMARK trong ProtocolParser (F14).
 * Áp dụng quy trình TDD trong .agent/workflows/tdd.md.
 */
public class ParallelBatchAnalyzerTest {

    private ExecutorService threadPool;
    private TextAnalyzer textAnalyzer;
    private ParallelBatchAnalyzer batchAnalyzer;
    private ProtocolParser protocolParser;

    @BeforeEach
    void setUp() {
        threadPool = Executors.newFixedThreadPool(4);
        textAnalyzer = new TextAnalyzer();
        batchAnalyzer = new ParallelBatchAnalyzer(threadPool, textAnalyzer);
        protocolParser = new ProtocolParser();
    }

    @AfterEach
    void tearDown() {
        if (batchAnalyzer != null) {
            try {
                batchAnalyzer.shutdown();
            } catch (UnsupportedOperationException ignored) {
            }
        }
        if (threadPool != null && !threadPool.isShutdown()) {
            threadPool.shutdownNow();
        }
    }

    // =========================================================================
    // 1. F08: countMultipleFiles - Trường hợp biên (null, rỗng, file không tồn tại)
    // =========================================================================

    @Test
    @DisplayName("F08-01: countMultipleFiles với danh sách null phải trả về Map rỗng")
    void testCountMultipleFiles_nullList_returnsEmptyMap() throws FileProcessingException {
        Map<String, Integer> result = batchAnalyzer.countMultipleFiles(null);
        assertNotNull(result, "Kết quả trả về không được null");
        assertTrue(result.isEmpty(), "Kết quả trả về phải là Map rỗng");
    }

    @Test
    @DisplayName("F08-02: countMultipleFiles với danh sách rỗng phải trả về Map rỗng")
    void testCountMultipleFiles_emptyList_returnsEmptyMap() throws FileProcessingException {
        Map<String, Integer> result = batchAnalyzer.countMultipleFiles(Collections.emptyList());
        assertNotNull(result, "Kết quả trả về không được null");
        assertTrue(result.isEmpty(), "Kết quả trả về phải là Map rỗng");
    }

    @Test
    @DisplayName("F08-03: countMultipleFiles với danh sách chứa tệp không tồn tại phải ném FileProcessingException")
    void testCountMultipleFiles_nonExistentFile_throwsFileProcessingException() {
        List<Path> files = List.of(Path.of("khong_ton_tai_123456.txt"));
        assertThrows(FileProcessingException.class, () -> batchAnalyzer.countMultipleFiles(files),
                "Phải ném FileProcessingException khi tệp không tồn tại");
    }

    @Test
    @DisplayName("F08-04: countMultipleFiles với một tệp hợp lệ và một tệp không tồn tại phải ném FileProcessingException")
    void testCountMultipleFiles_mixedValidAndInvalidFiles_throwsFileProcessingException() {
        List<Path> files = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("tep_ao_khong_ton_tai.txt")
        );
        assertThrows(FileProcessingException.class, () -> batchAnalyzer.countMultipleFiles(files),
                "Phải ném FileProcessingException khi có ít nhất một tệp không tồn tại trong danh sách");
    }

    @Test
    @DisplayName("F08-05: countMultipleFiles với các tệp rỗng trả về Map rỗng")
    void testCountMultipleFiles_emptyFiles_returnsEmptyMap(@TempDir Path tempDir) throws IOException, FileProcessingException {
        Path empty1 = tempDir.resolve("empty1.txt");
        Path empty2 = tempDir.resolve("empty2.txt");
        Files.createFile(empty1);
        Files.writeString(empty2, "   \n\t  ", StandardCharsets.UTF_8);

        Map<String, Integer> result = batchAnalyzer.countMultipleFiles(List.of(empty1, empty2));
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Đếm các tệp rỗng phải cho kết quả Map rỗng");
    }

    // =========================================================================
    // 2. F08: countMultipleFiles - Đếm song song khớp tuyệt đối với tuần tự
    // =========================================================================

    @Test
    @DisplayName("F08-06: Đếm song song nhiều tệp mẫu cho tổng tần suất từng từ khớp tuyệt đối với cộng dồn tuần tự")
    void testCountMultipleFiles_multipleFiles_matchesSequentialCounts() throws Exception {
        List<Path> files = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("data/vanban2_nfd.txt"),
                Path.of("data/vanban_so_sanh.txt")
        );

        // Tính kết quả mong đợi tuần tự
        Map<String, Integer> expectedSequential = new HashMap<>();
        for (Path file : files) {
            try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
                Stream<String> words = lines.flatMap(textAnalyzer.getTokenizer()::tokenizeWords);
                Map<String, Integer> singleCounts = textAnalyzer.getWordService().countWords(words);
                singleCounts.forEach((k, v) -> expectedSequential.merge(k, v, Integer::sum));
            }
        }

        // Gọi xử lý song song
        Map<String, Integer> actualParallel = batchAnalyzer.countMultipleFiles(files);

        assertNotNull(actualParallel, "Kết quả song song không được null");
        assertEquals(expectedSequential.size(), actualParallel.size(), "Số lượng từ phân biệt phải khớp");
        assertEquals(expectedSequential, actualParallel, "Bản đồ tần suất song song phải khớp tuyệt đối với tuần tự");
    }

    @Test
    @DisplayName("F08-07: Đếm song song trên nhiều tệp tạm thời kiểm tra an toàn đa luồng của ConcurrentHashMap.merge")
    void testCountMultipleFiles_concurrentMergeSafety_withManyFiles(@TempDir Path tempDir) throws Exception {
        // Tạo 10 tệp văn bản có các từ trùng lặp lớn
        List<Path> files = new ArrayList<>();
        Map<String, Integer> expected = new HashMap<>();

        for (int i = 0; i < 10; i++) {
            Path file = tempDir.resolve("batch_file_" + i + ".txt");
            String content = "công nghệ trí tuệ nhân tạo java ajp201 đà nẵng " + i + " " +
                    "công nghệ java công nghệ " + (i % 2 == 0 ? "nâng cao" : "cơ bản");
            Files.writeString(file, content, StandardCharsets.UTF_8);
            files.add(file);

            // Cộng dồn mong đợi
            try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
                Stream<String> words = lines.flatMap(textAnalyzer.getTokenizer()::tokenizeWords);
                Map<String, Integer> singleCounts = textAnalyzer.getWordService().countWords(words);
                singleCounts.forEach((k, v) -> expected.merge(k, v, Integer::sum));
            }
        }

        Map<String, Integer> actual = batchAnalyzer.countMultipleFiles(files);

        assertNotNull(actual);
        assertEquals(expected.size(), actual.size());
        assertEquals(expected, actual, "Tổng tần suất từng từ sau khi merge đồng thời phải chính xác tuyệt đối");
        assertEquals(30, actual.get("công"), "Từ 'công' lặp 3 lần mỗi tệp x 10 tệp = 30 lần");
        assertEquals(30, actual.get("nghệ"), "Từ 'nghệ' lặp 3 lần mỗi tệp x 10 tệp = 30 lần");
    }

    // =========================================================================
    // 3. F09: runBenchmark - Đo và so sánh thời gian tuần tự vs song song
    // =========================================================================

    @Test
    @DisplayName("F09-01: runBenchmark trả về BenchmarkResult có seqTimeMs > 0, parTimeMs > 0 và speedup > 0")
    void testRunBenchmark_validFiles_returnsPositiveTimesAndSpeedup() throws FileProcessingException {
        List<Path> files = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("data/vanban2_nfd.txt"),
                Path.of("data/vanban_so_sanh.txt")
        );

        BenchmarkResult result = batchAnalyzer.runBenchmark(files);

        assertNotNull(result, "BenchmarkResult không được null");
        assertTrue(result.seqTimeMs() > 0, "Thời gian tuần tự phải > 0 ms, thực tế: " + result.seqTimeMs());
        assertTrue(result.parTimeMs() > 0, "Thời gian song song phải > 0 ms, thực tế: " + result.parTimeMs());
        assertTrue(result.speedup() > 0, "Hệ số tăng tốc speedup phải > 0, thực tế: " + result.speedup());
        assertEquals((double) result.seqTimeMs() / result.parTimeMs(), result.speedup(), 0.001,
                "speedup phải bằng (double) seqTimeMs / parTimeMs");
    }

    @Test
    @DisplayName("F09-02: runBenchmark với danh sách tệp rỗng hoặc null phải ném FileProcessingException")
    void testRunBenchmark_emptyOrNullList_throwsFileProcessingException() {
        assertThrows(FileProcessingException.class, () -> batchAnalyzer.runBenchmark(null),
                "runBenchmark(null) phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> batchAnalyzer.runBenchmark(Collections.emptyList()),
                "runBenchmark(emptyList) phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F09-03: runBenchmark với tệp không tồn tại phải ném FileProcessingException")
    void testRunBenchmark_nonExistentFile_throwsFileProcessingException() {
        List<Path> files = List.of(Path.of("file_khong_co_that.txt"));
        assertThrows(FileProcessingException.class, () -> batchAnalyzer.runBenchmark(files),
                "runBenchmark với tệp không tồn tại phải ném FileProcessingException");
    }

    // =========================================================================
    // 4. F14 + F09: Lệnh BENCHMARK qua ProtocolParser
    // =========================================================================

    @Test
    @DisplayName("F14-BENCH-01: Lệnh BENCHMARK thiếu đường dẫn tệp phải ném InvalidCommandException")
    void testProtocolParser_benchmark_missingFiles_throwsInvalidCommandException() {
        assertThrows(InvalidCommandException.class,
                () -> protocolParser.processCommand("BENCHMARK", textAnalyzer, batchAnalyzer),
                "BENCHMARK không có tham số phải ném InvalidCommandException");

        assertThrows(InvalidCommandException.class,
                () -> protocolParser.processCommand("   benchmark   ", textAnalyzer, batchAnalyzer),
                "benchmark với khoảng trắng phải ném InvalidCommandException");
    }

    @Test
    @DisplayName("F14-BENCH-02: Lệnh BENCHMARK với các tệp hợp lệ trả về bảng so sánh thời gian chạy rõ ràng")
    void testProtocolParser_benchmark_validFiles_returnsComparisonTable() throws InvalidCommandException {
        String command = "BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt";
        String response = protocolParser.processCommand(command, textAnalyzer, batchAnalyzer);

        assertNotNull(response, "Phản hồi không được null");
        assertTrue(response.contains("BENCHMARK") || response.contains("HIỆU NĂNG"),
                "Phản hồi phải có tiêu đề BENCHMARK hoặc HIỆU NĂNG");
        assertTrue(response.contains("tuần tự") || response.contains("seq"),
                "Phản hồi phải hiển thị thông tin thời gian tuần tự");
        assertTrue(response.contains("song song") || response.contains("par"),
                "Phản hồi phải hiển thị thông tin thời gian song song");
        assertTrue(response.contains("tăng tốc") || response.contains("speedup"),
                "Phản hồi phải hiển thị hệ số tăng tốc speedup");
    }

    @Test
    @DisplayName("F14-BENCH-03: Lệnh BENCHMARK khi batchAnalyzer truyền vào là null vẫn tự động khởi tạo và chạy thành công")
    void testProtocolParser_benchmark_nullBatchAnalyzer_fallbackSucceeds() throws InvalidCommandException {
        String command = "BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt";
        String response = protocolParser.processCommand(command, textAnalyzer, null);

        assertNotNull(response);
        assertTrue(response.contains("BENCHMARK") || response.contains("HIỆU NĂNG"));
    }

    @Test
    @DisplayName("F14-BENCH-04: Lệnh BENCHMARK với tệp không tồn tại trả về thông báo lỗi rõ ràng")
    void testProtocolParser_benchmark_nonExistentFile_returnsErrorMessage() throws InvalidCommandException {
        String command = "BENCHMARK khong_ton_tai_1.txt khong_ton_tai_2.txt";
        String response = protocolParser.processCommand(command, textAnalyzer, batchAnalyzer);

        assertNotNull(response);
        assertTrue(response.contains("LỖI") || response.contains("không tồn tại"),
                "Khi tệp không tồn tại, phải trả về chuỗi thông báo lỗi có chứa [LỖI] hoặc không tồn tại");
    }

    @Test
    @DisplayName("F14-BENCH-05: Lệnh BENCHMARK hỗ trợ đường dẫn có khoảng trắng được bọc trong dấu ngoặc kép")
    void testProtocolParser_benchmark_quotedPathsWithSpaces(@TempDir Path tempDir) throws IOException, InvalidCommandException {
        Path f1 = tempDir.resolve("tập tin 1.txt");
        Path f2 = tempDir.resolve("tập tin 2.txt");
        Files.writeString(f1, "Nội dung tập tin 1 tiếng Việt.", StandardCharsets.UTF_8);
        Files.writeString(f2, "Nội dung tập tin 2 tiếng Việt.", StandardCharsets.UTF_8);

        String command = "BENCHMARK \"" + f1.toAbsolutePath() + "\" \"" + f2.toAbsolutePath() + "\"";
        String response = protocolParser.processCommand(command, textAnalyzer, batchAnalyzer);

        assertNotNull(response);
        assertTrue(response.contains("BENCHMARK") || response.contains("HIỆU NĂNG"));
    }

    @Test
    @DisplayName("F08-08: Phương thức shutdown đóng ExecutorService an toàn")
    void testParallelBatchAnalyzer_shutdown() {
        assertDoesNotThrow(() -> batchAnalyzer.shutdown(),
                "Gọi shutdown() không được ném ngoại lệ");
        assertTrue(threadPool.isShutdown(), "Bể luồng phải ở trạng thái đã shutdown");
    }
}
