package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.model.SentenceStat;
import vn.edu.dau.ajp201.de07.model.BenchmarkResult;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử mẫu xác nhận môi trường chạy JUnit 5 Standalone với JDK 21.
 */
public class SampleJUnit5Test {

    @Test
    @DisplayName("Kiểm thử khởi tạo WordStat record bất biến")
    void testWordStatRecord() {
        WordStat stat = new WordStat("tiếng-việt", 42);
        assertEquals("tiếng-việt", stat.word());
        assertEquals(42, stat.count());
    }

    @Test
    @DisplayName("Kiểm thử SentenceStat record")
    void testSentenceStatRecord() {
        SentenceStat sentenceStat = new SentenceStat(5, 12.5);
        assertEquals(5, sentenceStat.sentenceCount());
        assertEquals(12.5, sentenceStat.averageLength(), 0.001);
    }

    @Test
    @DisplayName("Kiểm thử BenchmarkResult và phương thức isParallelFaster")
    void testBenchmarkResult() {
        BenchmarkResult result = new BenchmarkResult(100L, 40L, 2.5);
        assertEquals(100L, result.seqTimeMs());
        assertEquals(40L, result.parTimeMs());
        assertEquals(2.5, result.speedup(), 0.001);
        assertTrue(result.isParallelFaster(), "Xử lý song song phải nhanh hơn tuần tự");
    }
}
