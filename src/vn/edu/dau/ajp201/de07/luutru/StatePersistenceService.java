package vn.edu.dau.ajp201.de07.luutru;

import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Dịch vụ tuần tự hóa lưu trữ và khôi phục trạng thái thống kê.
 * Phục vụ chức năng: F13 (Lưu và nạp lại dữ liệu thống kê - persistence).
 * Kỹ thuật:
 * - Sử dụng ObjectOutputStream và ObjectInputStream để tuần tự hóa và giải tuần tự hóa đối tượng.
 * - Tuân thủ try-with-resources giải phóng tài nguyên luồng an toàn.
 * - Xử lý bắt các ngoại lệ I/O hoặc ClassNotFoundException và chuyển thành FileProcessingException.
 */
public class StatePersistenceService {

    public StatePersistenceService() {
    }

    /**
     * Lưu đối tượng Serializable xuống tệp nhị phân qua ObjectOutputStream.
     *
     * @param data Đối tượng cần lưu (phải implements Serializable)
     * @param outputPath Đường dẫn tệp nhị phân đích
     * @throws FileProcessingException nếu đường dẫn null/rỗng, dữ liệu null hoặc có lỗi I/O
     */
    public void saveState(Object data, Path outputPath) throws FileProcessingException {
        validatePath(outputPath);
        if (data == null) {
            throw new FileProcessingException("Dữ liệu cần lưu không được null", outputPath);
        }

        prepareParentDirectory(outputPath);

        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(outputPath))) {
            oos.writeObject(data);
            oos.flush();
        } catch (IOException e) {
            throw new FileProcessingException("Lỗi I/O khi lưu trạng thái đối tượng xuống tệp: " + outputPath, outputPath, e);
        }
    }

    /**
     * Quá tải lưu đối tượng từ đường dẫn dạng String.
     *
     * @param data Đối tượng cần lưu
     * @param outputPath Chuỗi đường dẫn tệp đích
     * @throws FileProcessingException nếu đường dẫn null/rỗng hoặc lỗi I/O
     */
    public void saveState(Object data, String outputPath) throws FileProcessingException {
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp không được rỗng hoặc null");
        }
        saveState(data, Path.of(outputPath.trim()));
    }

    /**
     * Nạp lại đối tượng từ tệp nhị phân qua ObjectInputStream.
     *
     * @param inputPath Đường dẫn tệp nhị phân cần nạp
     * @return Đối tượng đã giải tuần tự hóa
     * @throws FileProcessingException nếu tệp không tồn tại, tệp hỏng hoặc lỗi giải tuần tự hóa
     */
    public Object loadState(Path inputPath) throws FileProcessingException {
        validatePath(inputPath);
        if (!Files.exists(inputPath) || !Files.isRegularFile(inputPath)) {
            throw new FileProcessingException("Tệp trạng thái không tồn tại hoặc không phải là tệp: " + inputPath, inputPath);
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(inputPath))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new FileProcessingException("Lỗi khi đọc hoặc giải tuần tự hóa tệp trạng thái: " + inputPath, inputPath, e);
        }
    }

    /**
     * Quá tải nạp đối tượng từ đường dẫn dạng String.
     *
     * @param inputPath Chuỗi đường dẫn tệp cần nạp
     * @return Đối tượng đã giải tuần tự hóa
     * @throws FileProcessingException nếu đường dẫn null/rỗng hoặc lỗi đọc tệp
     */
    public Object loadState(String inputPath) throws FileProcessingException {
        if (inputPath == null || inputPath.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp không được rỗng hoặc null");
        }
        return loadState(Path.of(inputPath.trim()));
    }

    private void validatePath(Path path) throws FileProcessingException {
        if (path == null || path.toString().trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp không được rỗng hoặc null", path);
        }
    }

    private void prepareParentDirectory(Path path) throws FileProcessingException {
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new FileProcessingException("Không thể tạo thư mục cha cho tệp: " + path, path, e);
        }
    }
}
