package vn.edu.dau.ajp201.de07.luutru;

import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.nio.file.Path;
import java.util.List;

/**
 * Tiện ích xuất dữ liệu báo cáo thống kê ra định dạng tệp CSV.
 * Phục vụ chức năng: F12 (Xuất kết quả thống kê ra tệp CSV).
 */
public class CsvExporter {
    private static final String CSV_DELIMITER = ",";

    public CsvExporter() {
    }

    /**
     * Xuất danh sách WordStat ra tệp CSV dạng UTF-8.
     */
    public void exportWordStats(List<WordStat> stats, Path outputPath) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Xuất toàn bộ kết quả phân tích FileStat ra tệp CSV.
     */
    public void exportFileStat(FileStat stat, Path outputPath) throws FileProcessingException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
