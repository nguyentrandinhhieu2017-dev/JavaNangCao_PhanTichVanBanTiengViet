package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Bộ lọc từ dừng đọc danh mục từ tệp cấu hình.
 * Phục vụ chức năng mở rộng: F15* (Từ dừng: đọc từ tệp và lọc trước khi đếm).
 */
public class StopWordFilter {
    private Set<String> stopWords;

    public StopWordFilter() {
    }

    /**
     * Nạp danh mục từ dừng từ tệp văn bản UTF-8 bằng Files.lines.
     */
    public void loadFromFile(Path stopWordsPath) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Kiểm tra xem từ chỉ định có nằm trong danh mục từ dừng hay không.
     */
    public boolean isStopWord(String word) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Lọc luồng từ bằng Stream.filter kết hợp Predicate loại bỏ từ dừng.
     */
    public Stream<String> filter(Stream<String> words) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
