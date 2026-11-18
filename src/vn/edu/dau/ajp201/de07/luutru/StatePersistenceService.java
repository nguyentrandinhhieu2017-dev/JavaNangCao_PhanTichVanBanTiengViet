package vn.edu.dau.ajp201.de07.luutru;

import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;

/**
 * Dịch vụ tuần tự hóa lưu trữ và khôi phục trạng thái thống kê.
 * Phục vụ chức năng: F13 (Lưu và nạp lại dữ liệu thống kê - persistence).
 */
public class StatePersistenceService {

    public StatePersistenceService() {
    }

    /**
     * Lưu đối tượng tuần tự hóa xuống tệp nhị phân qua ObjectOutputStream.
     */
    public void saveState(Object data, Path outputPath) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Nạp lại đối tượng từ tệp nhị phân qua ObjectInputStream.
     */
    public Object loadState(Path inputPath) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
