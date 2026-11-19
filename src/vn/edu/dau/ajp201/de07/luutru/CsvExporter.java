package vn.edu.dau.ajp201.de07.luutru;

import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Tiện ích xuất dữ liệu báo cáo thống kê ra định dạng tệp CSV.
 * Phục vụ chức năng: F12 (Xuất kết quả thống kê ra tệp CSV).
 * Kỹ thuật:
 * - Ghi ký tự UTF-8 BOM (\uFEFF) ở đầu tệp để tương thích tốt với Microsoft Excel khi hiển thị tiếng Việt có dấu.
 * - Sử dụng try-with-resources để giải phóng luồng ghi tệp an toàn.
 * - Thoát ký tự đặc biệt theo chuẩn RFC 4180 khi từ chứa dấu phẩy hoặc dấu ngoặc kép.
 */
public class CsvExporter {
    private static final String CSV_DELIMITER = ",";
    private static final String UTF8_BOM = "\uFEFF";
    private static final String HEADER_TOP_WORDS = "STT,Từ,Số lần";

    public CsvExporter() {
    }

    /**
     * Xuất danh sách WordStat ra tệp CSV dạng UTF-8 kèm UTF-8 BOM.
     *
     * @param stats Danh sách các mục thống kê từ
     * @param outputPath Đường dẫn tệp đích cần ghi
     * @throws FileProcessingException nếu đường dẫn null/rỗng hoặc xảy ra lỗi I/O
     */
    public void exportWordStats(List<WordStat> stats, Path outputPath) throws FileProcessingException {
        validatePath(outputPath);
        if (stats == null) {
            throw new FileProcessingException("Danh sách dữ liệu từ thống kê không được null", outputPath);
        }

        prepareParentDirectory(outputPath);

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            // Ghi UTF-8 BOM ở đầu tệp
            writer.write(UTF8_BOM);

            // Ghi dòng tiêu đề bảng
            writer.write(HEADER_TOP_WORDS);
            writer.newLine();

            // Ghi dữ liệu từng dòng
            int rank = 1;
            for (WordStat ws : stats) {
                if (ws != null) {
                    writer.write(rank++ + CSV_DELIMITER + escapeCsv(ws.word()) + CSV_DELIMITER + ws.count());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new FileProcessingException("Lỗi I/O khi xuất dữ liệu ra tệp CSV: " + outputPath, outputPath, e);
        }
    }

    /**
     * Quá tải xuất danh sách WordStat từ đường dẫn dạng String.
     */
    public void exportWordStats(List<WordStat> stats, String outputPath) throws FileProcessingException {
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp CSV không được rỗng hoặc null");
        }
        exportWordStats(stats, Path.of(outputPath.trim()));
    }

    /**
     * Xuất toàn bộ kết quả phân tích FileStat ra tệp CSV (theo sơ đồ lớp UML).
     *
     * @param stat Đối tượng FileStat chứa dữ liệu thống kê
     * @param outputPath Đường dẫn tệp CSV đích
     * @throws FileProcessingException nếu đường dẫn null/rỗng hoặc lỗi I/O
     */
    public void exportToFile(FileStat stat, Path outputPath) throws FileProcessingException {
        exportFileStat(stat, outputPath);
    }

    /**
     * Quá tải exportToFile nhận đường dẫn dạng String.
     */
    public void exportToFile(FileStat stat, String outputPath) throws FileProcessingException {
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp CSV không được rỗng hoặc null");
        }
        exportToFile(stat, Path.of(outputPath.trim()));
    }

    /**
     * Xuất toàn bộ kết quả phân tích FileStat ra tệp CSV.
     *
     * @param stat Đối tượng FileStat chứa dữ liệu thống kê
     * @param outputPath Đường dẫn tệp CSV đích
     * @throws FileProcessingException nếu đường dẫn null/rỗng hoặc lỗi I/O
     */
    public void exportFileStat(FileStat stat, Path outputPath) throws FileProcessingException {
        validatePath(outputPath);
        if (stat == null) {
            throw new FileProcessingException("Đối tượng FileStat không được null", outputPath);
        }

        List<WordStat> wordsToExport = (stat.topWords() != null) ? stat.topWords() : List.of();
        exportWordStats(wordsToExport, outputPath);
    }

    /**
     * Quá tải exportFileStat nhận đường dẫn dạng String.
     */
    public void exportFileStat(FileStat stat, String outputPath) throws FileProcessingException {
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp CSV không được rỗng hoặc null");
        }
        exportFileStat(stat, Path.of(outputPath.trim()));
    }

    private void validatePath(Path outputPath) throws FileProcessingException {
        if (outputPath == null || outputPath.toString().trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp CSV không được rỗng hoặc null", outputPath);
        }
    }

    private void prepareParentDirectory(Path outputPath) throws FileProcessingException {
        try {
            Path parent = outputPath.toAbsolutePath().getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new FileProcessingException("Không thể tạo thư mục cha cho tệp CSV: " + outputPath, outputPath, e);
        }
    }

    /**
     * Thoát chuỗi theo chuẩn CSV RFC 4180.
     * Nếu chuỗi chứa dấu phẩy, dấu nháy kép hoặc ký tự xuống dòng, bao chuỗi trong nháy kép
     * và nhân đôi các dấu nháy kép bên trong.
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(CSV_DELIMITER) || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
