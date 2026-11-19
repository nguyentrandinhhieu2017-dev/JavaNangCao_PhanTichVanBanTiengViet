package vn.edu.dau.ajp201.de07.test;

import vn.edu.dau.ajp201.de07.dongthoi.ParallelBatchAnalyzer;
import vn.edu.dau.ajp201.de07.model.BenchmarkResult;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Lớp kiểm thử độc lập cho xử lý song song và đo thời gian benchmark (F08, F09).
 */
public class ParallelBenchmarkTest {

    public static void main(String[] args) {
        System.out.println("=== TEST XỬ LÝ ĐỒNG THỜI VÀ BENCHMARK (F08, F09) ===");

        TextAnalyzer analyzer = new TextAnalyzer();
        List<Path> files = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("data/vanban2_nfd.txt"),
                Path.of("data/vanban_so_sanh.txt")
        );

        try (ParallelBatchAnalyzer batchAnalyzer = new ParallelBatchAnalyzer(
                Executors.newFixedThreadPool(4), analyzer)) {

            System.out.println("1. Đang chạy đếm tần suất song song trên 3 tệp...");
            Map<String, Integer> wordCounts = batchAnalyzer.countMultipleFiles(files);
            System.out.println("-> Tổng số từ phân biệt tìm thấy: " + wordCounts.size());
            System.out.println("-> Top 5 từ xuất hiện nhiều nhất:");
            wordCounts.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .limit(5)
                    .forEach(e -> System.out.printf("   + '%s': %d lần\n", e.getKey(), e.getValue()));

            System.out.println("\n2. Đang thực thi benchmark (Tuần tự vs Song song)...");
            BenchmarkResult benchmark = batchAnalyzer.runBenchmark(files);
            System.out.printf("-> Thời gian tuần tự   : %d ms\n", benchmark.seqTimeMs());
            System.out.printf("-> Thời gian song song : %d ms\n", benchmark.parTimeMs());
            System.out.printf("-> Hệ số tăng tốc      : %.2fx\n", benchmark.speedup());
            System.out.printf("-> Đánh giá            : %s\n",
                    benchmark.isParallelFaster() ? "Song song nhanh hơn" : "Tuần tự nhanh hơn hoặc tương đương (tệp nhỏ)");

            System.out.println("\n=== HOÀN TẤT KIỂM THỬ THÀNH CÔNG ===");
        } catch (Exception e) {
            System.err.println("[LỖI] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
