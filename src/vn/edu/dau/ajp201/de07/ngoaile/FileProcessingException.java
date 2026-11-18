package vn.edu.dau.ajp201.de07.ngoaile;

import java.nio.file.Path;

/**
 * Ngoại lệ ném ra khi có lỗi trong quá trình đọc, ghi hoặc xử lý tệp văn bản.
 * Phục vụ chức năng: F02, F03, F12, F13.
 */
public class FileProcessingException extends Exception {
    private final Path filePath;

    public FileProcessingException(String message) {
        super(message);
        this.filePath = null;
    }

    public FileProcessingException(String message, Path filePath) {
        super(message);
        this.filePath = filePath;
    }

    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.filePath = null;
    }

    public FileProcessingException(String message, Path filePath, Throwable cause) {
        super(message, cause);
        this.filePath = filePath;
    }

    public Path getFilePath() {
        return filePath;
    }
}
