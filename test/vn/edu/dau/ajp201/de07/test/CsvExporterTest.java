package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.luutru.CsvExporter;
import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.SentenceStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị theo quy trình TDD cho chức năng F12 (CsvExporter: Xuất báo cáo thống kê ra tệp .csv).
 * Kiểm tra:
 * - Đường dẫn null/rỗng hoặc FileStat null ném FileProcessingException
 * - Xuất tệp có UTF-8 BOM (\uFEFF) ở đầu tệp
 * - Chứa đầy đủ header và dữ liệu Top từ
 * - Tự động tạo thư mục cha nếu chưa tồn tại
 * - Xử lý thoát ký tự đặc biệt (dấu phẩy, ngoặc kép) theo chuẩn CSV
 */
public class CsvExporterTest {

    private CsvExporter csvExporter;

    @BeforeEach
    void setUp() {
        csvExporter = new CsvExporter();
    }

    @Test
    @DisplayName("F12-01: Đường dẫn null hoặc rỗng phải ném FileProcessingException")
    void testExport_nullOrEmptyPath_throwsFileProcessingException(@TempDir Path tempDir) {
        FileStat dummyStat = new FileStat("test.txt", 10,
                List.of(new WordStat("tiếng", 6), new WordStat("việt", 4)),
                new SentenceStat(2, 5.0));

        // Đường dẫn null
        assertThrows(FileProcessingException.class, () -> csvExporter.exportFileStat(dummyStat, (Path) null),
                "exportFileStat với Path null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportFileStat(dummyStat, (String) null),
                "exportFileStat với String null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportToFile(dummyStat, (Path) null),
                "exportToFile với Path null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportToFile(dummyStat, (String) null),
                "exportToFile với String null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportWordStats(dummyStat.topWords(), (Path) null),
                "exportWordStats với Path null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportWordStats(dummyStat.topWords(), (String) null),
                "exportWordStats với String null phải ném FileProcessingException");

        // Đường dẫn rỗng (Path)
        assertThrows(FileProcessingException.class, () -> csvExporter.exportFileStat(dummyStat, Path.of("")),
                "exportFileStat với Path rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportToFile(dummyStat, Path.of("")),
                "exportToFile với Path rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportWordStats(dummyStat.topWords(), Path.of("")),
                "exportWordStats với Path rỗng phải ném FileProcessingException");

        // Đường dẫn rỗng hoặc khoảng trắng (String)
        assertThrows(FileProcessingException.class, () -> csvExporter.exportFileStat(dummyStat, ""),
                "exportFileStat với String rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportToFile(dummyStat, "   "),
                "exportToFile với String khoảng trắng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportWordStats(dummyStat.topWords(), ""),
                "exportWordStats với String rỗng phải ném FileProcessingException");

        // Dữ liệu null
        Path validPath = tempDir.resolve("out.csv");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportFileStat(null, validPath),
                "exportFileStat với stat null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportToFile(null, validPath),
                "exportToFile với stat null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> csvExporter.exportWordStats(null, validPath),
                "exportWordStats với stats null phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F12-02: Xuất FileStat ra CSV có UTF-8 BOM, đầy đủ header và dữ liệu Top từ")
    void testExportFileStat_validData_writesUtf8BomAndHeaderAndData(@TempDir Path tempDir) throws IOException, FileProcessingException {
        Path csvFile = tempDir.resolve("report.csv");
        List<WordStat> topWords = List.of(
                new WordStat("tiếng việt", 15),
                new WordStat("lập trình", 12),
                new WordStat("mạng máy tính", 9)
        );
        FileStat stat = new FileStat("vanban1_nfc.txt", 36, topWords, new SentenceStat(3, 12.0));

        csvExporter.exportFileStat(stat, csvFile);

        assertTrue(Files.exists(csvFile), "Tệp CSV phải được tạo ra sau khi xuất");
        assertTrue(Files.size(csvFile) > 0, "Tệp CSV không được có dung lượng 0 byte");

        // Kiểm tra UTF-8 BOM ở đầu tệp (3 bytes: 0xEF, 0xBB, 0xBF)
        byte[] bytes = Files.readAllBytes(csvFile);
        assertTrue(bytes.length >= 3, "Tệp phải có ít nhất 3 bytes");
        assertEquals((byte) 0xEF, bytes[0], "Byte 0 phải là 0xEF (UTF-8 BOM)");
        assertEquals((byte) 0xBB, bytes[1], "Byte 1 phải là 0xBB (UTF-8 BOM)");
        assertEquals((byte) 0xBF, bytes[2], "Byte 2 phải là 0xBF (UTF-8 BOM)");

        // Đọc nội dung chuỗi (bỏ ký tự BOM nếu có)
        String content = Files.readString(csvFile, StandardCharsets.UTF_8);
        if (content.startsWith("\uFEFF")) {
            content = content.substring(1);
        }

        List<String> lines = content.lines().filter(line -> !line.trim().isEmpty()).toList();
        assertFalse(lines.isEmpty(), "Tệp CSV phải có nội dung dòng");

        // Dòng header phải có cột STT, Từ, Số lần
        String header = lines.getFirst();
        assertTrue(header.contains("STT") && header.contains("Từ") && (header.contains("Số lần") || header.contains("Tần suất")),
                "Header CSV phải chứa các cột STT, Từ, Số lần. Thực tế: " + header);

        // Các dòng dữ liệu
        assertEquals(4, lines.size(), "Tệp phải gồm 1 dòng header và 3 dòng top words");
        assertTrue(lines.get(1).contains("1") && lines.get(1).contains("tiếng việt") && lines.get(1).contains("15"));
        assertTrue(lines.get(2).contains("2") && lines.get(2).contains("lập trình") && lines.get(2).contains("12"));
        assertTrue(lines.get(3).contains("3") && lines.get(3).contains("mạng máy tính") && lines.get(3).contains("9"));
    }

    @Test
    @DisplayName("F12-03: exportToFile theo sơ đồ lớp UML hoạt động tương đương exportFileStat")
    void testExportToFile_umlMethod_worksCorrectly(@TempDir Path tempDir) throws IOException, FileProcessingException {
        Path csvFile = tempDir.resolve("export_to_file.csv");
        List<WordStat> topWords = List.of(
                new WordStat("máy chủ", 5),
                new WordStat("máy khách", 3)
        );
        FileStat stat = new FileStat("server_log.txt", 8, topWords, new SentenceStat(1, 8.0));

        csvExporter.exportToFile(stat, csvFile);

        assertTrue(Files.exists(csvFile));
        byte[] bytes = Files.readAllBytes(csvFile);
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);

        String content = Files.readString(csvFile, StandardCharsets.UTF_8);
        assertTrue(content.contains("máy chủ"));
        assertTrue(content.contains("máy khách"));
    }

    @Test
    @DisplayName("F12-04: Tự động tạo thư mục cha khi đường dẫn tệp nằm trong thư mục con chưa tồn tại")
    void testExport_nestedDirectories_createsDirectoriesAutomatically(@TempDir Path tempDir) throws FileProcessingException {
        Path nestedCsv = tempDir.resolve("nested").resolve("deep").resolve("reports.csv");
        FileStat stat = new FileStat("doc.txt", 5, List.of(new WordStat("học", 5)), new SentenceStat(1, 5.0));

        csvExporter.exportFileStat(stat, nestedCsv);

        assertTrue(Files.exists(nestedCsv), "Tệp CSV trong thư mục sâu phải được tạo thành công");
    }

    @Test
    @DisplayName("F12-05: Ký tự đặc biệt (dấu phẩy, dấu ngoặc kép) trong từ được bao bọc và thoát chuẩn CSV")
    void testExport_specialCharacters_escapedProperly(@TempDir Path tempDir) throws IOException, FileProcessingException {
        Path csvFile = tempDir.resolve("special_chars.csv");
        List<WordStat> specialWords = List.of(
                new WordStat("chữ, có phẩy", 10),
                new WordStat("từ có \"ngoặc kép\"", 7)
        );
        FileStat stat = new FileStat("special.txt", 17, specialWords, new SentenceStat(2, 8.5));

        csvExporter.exportFileStat(stat, csvFile);

        String content = Files.readString(csvFile, StandardCharsets.UTF_8);
        // Dấu phẩy phải được bọc trong nháy kép: "chữ, có phẩy"
        assertTrue(content.contains("\"chữ, có phẩy\""), "Từ chứa dấu phẩy phải được bao bọc trong ngoặc kép");
        // Ngoặc kép phải được nhân đôi: "từ có ""ngoặc kép"""
        assertTrue(content.contains("\"từ có \"\"ngoặc kép\"\"\""), "Dấu ngoặc kép trong từ phải được nhân đôi và bọc ngoài");
    }

    @Test
    @DisplayName("F12-06: exportWordStats xuất danh sách List<WordStat> với header và BOM UTF-8")
    void testExportWordStats_validList_writesCorrectCsv(@TempDir Path tempDir) throws IOException, FileProcessingException {
        Path csvFile = tempDir.resolve("word_stats.csv");
        List<WordStat> words = List.of(
                new WordStat("khoa học", 20),
                new WordStat("công nghệ", 18)
        );

        csvExporter.exportWordStats(words, csvFile);

        assertTrue(Files.exists(csvFile));
        byte[] bytes = Files.readAllBytes(csvFile);
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);

        String content = Files.readString(csvFile, StandardCharsets.UTF_8);
        assertTrue(content.contains("khoa học"));
        assertTrue(content.contains("công nghệ"));
    }
}
