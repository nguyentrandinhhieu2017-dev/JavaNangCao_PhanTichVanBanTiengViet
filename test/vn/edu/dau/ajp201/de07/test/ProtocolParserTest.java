package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.mang.ProtocolParser;
import vn.edu.dau.ajp201.de07.model.ClientCommand;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.InvalidCommandException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho ClientCommand enum và ProtocolParser (Chức năng F14).
 * Áp dụng quy trình TDD trong .agent/workflows/tdd.md.
 */
public class ProtocolParserTest {

    private ProtocolParser parser;
    private TextAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        parser = new ProtocolParser();
        analyzer = new TextAnalyzer();
    }

    // =========================================================================
    // 1. Kiểm thử ClientCommand.fromString
    // =========================================================================

    @Test
    @DisplayName("F14-01: fromString với chuỗi null, rỗng hoặc chỉ khoảng trắng phải ném InvalidCommandException")
    void testFromString_nullOrBlank_throwsInvalidCommandException() {
        assertThrows(InvalidCommandException.class, () -> ClientCommand.fromString(null),
                "fromString(null) phải ném InvalidCommandException");
        assertThrows(InvalidCommandException.class, () -> ClientCommand.fromString(""),
                "fromString(\"\") phải ném InvalidCommandException");
        assertThrows(InvalidCommandException.class, () -> ClientCommand.fromString("   "),
                "fromString(\"   \") phải ném InvalidCommandException");
    }

    @Test
    @DisplayName("F14-02: fromString với tên lệnh không hợp lệ phải ném InvalidCommandException")
    void testFromString_unknownCommand_throwsInvalidCommandException() {
        assertThrows(InvalidCommandException.class, () -> ClientCommand.fromString("XOA_FILE"),
                "Lệnh không tồn tại 'XOA_FILE' phải ném InvalidCommandException");
        assertThrows(InvalidCommandException.class, () -> ClientCommand.fromString("HELLO"),
                "Lệnh không tồn tại 'HELLO' phải ném InvalidCommandException");
    }

    @Test
    @DisplayName("F14-03: fromString nhận diện đúng enum chuẩn xác và không phân biệt chữ hoa/thường")
    void testFromString_validCommands_caseInsensitive() throws InvalidCommandException {
        assertEquals(ClientCommand.PHAN_TICH, ClientCommand.fromString("PHAN_TICH"));
        assertEquals(ClientCommand.PHAN_TICH, ClientCommand.fromString("phan_tich"));
        assertEquals(ClientCommand.PHAN_TICH, ClientCommand.fromString("  Phan_Tich  "));

        assertEquals(ClientCommand.SO_SANH, ClientCommand.fromString("SO_SANH"));
        assertEquals(ClientCommand.SO_SANH, ClientCommand.fromString("so_sanh"));
        assertEquals(ClientCommand.SO_SANH, ClientCommand.fromString("So_Sanh"));

        assertEquals(ClientCommand.BENCHMARK, ClientCommand.fromString("BENCHMARK"));
        assertEquals(ClientCommand.BENCHMARK, ClientCommand.fromString("benchmark"));
        assertEquals(ClientCommand.BENCHMARK, ClientCommand.fromString("BenchMark"));

        assertEquals(ClientCommand.THOAT, ClientCommand.fromString("THOAT"));
        assertEquals(ClientCommand.THOAT, ClientCommand.fromString("thoat"));
        assertEquals(ClientCommand.THOAT, ClientCommand.fromString("Thoat"));
    }

    // =========================================================================
    // 2. Kiểm thử ProtocolParser.processCommand - Trường hợp biên lệnh không hợp lệ
    // =========================================================================

    @Test
    @DisplayName("F14-04: processCommand với lệnh null, rỗng hoặc khoảng trắng phải ném InvalidCommandException")
    void testProcessCommand_nullOrBlank_throwsInvalidCommandException() {
        assertThrows(InvalidCommandException.class, () -> parser.processCommand(null, analyzer, null));
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("", analyzer, null));
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("   ", analyzer, null));
    }

    @Test
    @DisplayName("F14-05: processCommand với lệnh không xác định phải ném InvalidCommandException")
    void testProcessCommand_unknownCommand_throwsInvalidCommandException() {
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("XOA_FILE abc", analyzer, null));
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("DOWLOAD file.txt", analyzer, null));
    }

    // =========================================================================
    // 3. Kiểm thử ProtocolParser.processCommand - Lệnh PHAN_TICH thiếu hoặc sai tham số
    // =========================================================================

    @Test
    @DisplayName("F14-06: processCommand PHAN_TICH thiếu đường dẫn tệp phải ném InvalidCommandException")
    void testProcessCommand_phanTich_missingPath_throwsInvalidCommandException() {
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("PHAN_TICH", analyzer, null));
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("  phan_tich   ", analyzer, null));
    }

    @Test
    @DisplayName("F14-07: processCommand PHAN_TICH có topN không phải số nguyên dương (> 0) phải ném InvalidCommandException")
    void testProcessCommand_phanTich_invalidTopN_throwsInvalidCommandException() {
        // topN không phải là số
        assertThrows(InvalidCommandException.class,
                () -> parser.processCommand("PHAN_TICH data/vanban1_nfc.txt abc", analyzer, null),
                "topN là chữ 'abc' phải ném InvalidCommandException");

        // topN = 0
        assertThrows(InvalidCommandException.class,
                () -> parser.processCommand("PHAN_TICH data/vanban1_nfc.txt 0", analyzer, null),
                "topN = 0 phải ném InvalidCommandException");

        // topN là số âm
        assertThrows(InvalidCommandException.class,
                () -> parser.processCommand("PHAN_TICH data/vanban1_nfc.txt -5", analyzer, null),
                "topN = -5 phải ném InvalidCommandException");
    }

    // =========================================================================
    // 4. Kiểm thử ProtocolParser.processCommand - Lệnh PHAN_TICH thành công
    // =========================================================================

    @Test
    @DisplayName("F14-08: processCommand PHAN_TICH đầy đủ tham số gọi TextAnalyzer và định dạng bảng kết quả rõ ràng")
    void testProcessCommand_phanTich_withTopN() throws InvalidCommandException {
        String command = "PHAN_TICH data/vanban1_nfc.txt 5";
        String response = parser.processCommand(command, analyzer, null);

        assertNotNull(response, "Phản hồi không được null");
        assertTrue(response.contains("vanban1_nfc.txt"), "Phản hồi phải chứa tên tệp");
        assertTrue(response.contains("145"), "Phản hồi phải chứa tổng số từ 145");
        assertTrue(response.contains("BẢNG THỐNG KÊ") || response.contains("THỐNG KÊ"),
                "Phản hồi phải có tiêu đề bảng thống kê");
    }

    @Test
    @DisplayName("F14-09: processCommand PHAN_TICH không truyền topN thì mặc định topN = 10")
    void testProcessCommand_phanTich_defaultTopN() throws InvalidCommandException {
        String command = "PHAN_TICH data/vanban1_nfc.txt";
        String response = parser.processCommand(command, analyzer, null);

        assertNotNull(response);
        assertTrue(response.contains("vanban1_nfc.txt"));
        assertTrue(response.contains("145"));
    }

    @Test
    @DisplayName("F14-10: processCommand PHAN_TICH hỗ trợ đường dẫn có khoảng trắng được bọc dấu ngoặc kép")
    void testProcessCommand_phanTich_quotedPathWithSpaces(@TempDir Path tempDir) throws IOException, InvalidCommandException {
        Path fileWithSpaces = tempDir.resolve("tep mau van ban.txt");
        Files.writeString(fileWithSpaces, "Đây là văn bản thử nghiệm có khoảng trắng trong tên tệp.", StandardCharsets.UTF_8);

        String command = "PHAN_TICH \"" + fileWithSpaces.toAbsolutePath() + "\" 5";
        String response = parser.processCommand(command, analyzer, null);

        assertNotNull(response);
        assertTrue(response.contains("tep mau van ban.txt"));
        assertTrue(response.contains("BẢNG THỐNG KÊ") || response.contains("THỐNG KÊ"));
    }

    @Test
    @DisplayName("F14-11: processCommand PHAN_TICH hỗ trợ đường dẫn có khoảng trắng không bọc ngoặc kép")
    void testProcessCommand_phanTich_unquotedPathWithSpaces(@TempDir Path tempDir) throws IOException, InvalidCommandException {
        Path fileWithSpaces = tempDir.resolve("tep thu hai.txt");
        Files.writeString(fileWithSpaces, "Một hai ba bốn năm sáu.", StandardCharsets.UTF_8);

        // Trường hợp kèm topN
        String commandWithTopN = "PHAN_TICH " + fileWithSpaces.toAbsolutePath() + " 3";
        String response1 = parser.processCommand(commandWithTopN, analyzer, null);
        assertNotNull(response1);
        assertTrue(response1.contains("tep thu hai.txt"));

        // Trường hợp không kèm topN (mặc định 10)
        String commandNoTopN = "PHAN_TICH " + fileWithSpaces.toAbsolutePath();
        String response2 = parser.processCommand(commandNoTopN, analyzer, null);
        assertNotNull(response2);
        assertTrue(response2.contains("tep thu hai.txt"));
    }

    @Test
    @DisplayName("F14-12: processCommand PHAN_TICH với tệp không tồn tại trả về thông báo lỗi rõ ràng")
    void testProcessCommand_phanTich_fileNotFound_returnsErrorMessage() throws InvalidCommandException {
        String command = "PHAN_TICH khong_ton_tai_9999.txt 5";
        String response = parser.processCommand(command, analyzer, null);

        assertNotNull(response);
        assertTrue(response.contains("LỖI") || response.contains("không tồn tại"),
                "Phản hồi tệp không tồn tại phải chứa thông báo lỗi rõ ràng");
    }

    // =========================================================================
    // 5. Kiểm thử ProtocolParser.processCommand - Lệnh THOAT, SO_SANH, BENCHMARK
    // =========================================================================

    @Test
    @DisplayName("F14-13: processCommand THOAT trả về tín hiệu ngắt kết nối chuẩn xác")
    void testProcessCommand_thoat_returnsDisconnectSignal() throws InvalidCommandException {
        String responseUpper = parser.processCommand("THOAT", analyzer, null);
        assertNotNull(responseUpper);
        assertTrue(responseUpper.contains(ProtocolParser.DISCONNECT_SIGNAL) || responseUpper.contains("TAM_BIET"),
                "Lệnh THOAT phải trả về tín hiệu ngắt kết nối");

        String responseLower = parser.processCommand("thoat", analyzer, null);
        assertNotNull(responseLower);
        assertTrue(responseLower.contains(ProtocolParser.DISCONNECT_SIGNAL) || responseLower.contains("TAM_BIET"),
                "Lệnh thoat chữ thường cũng phải trả về tín hiệu ngắt kết nối");
    }

    @Test
    @DisplayName("F14-14a: processCommand SO_SANH thiếu tham số (0 hoặc 1 đường dẫn) phải ném InvalidCommandException")
    void testProcessCommand_soSanh_missingArguments_throwsInvalidCommandException() {
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("SO_SANH", analyzer, null),
                "SO_SANH không có tham số phải ném InvalidCommandException");
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("  so_sanh  ", analyzer, null),
                "so_sanh viết thường không có tham số phải ném InvalidCommandException");
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("SO_SANH file1.txt", analyzer, null),
                "SO_SANH chỉ có 1 tham số phải ném InvalidCommandException");
    }

    @Test
    @DisplayName("F14-14b: processCommand SO_SANH với tệp không tồn tại trả về thông báo lỗi rõ ràng")
    void testProcessCommand_soSanh_fileNotFound_returnsErrorMessage() throws InvalidCommandException {
        String response = parser.processCommand("SO_SANH file_khong_ton_tai_1.txt file_khong_ton_tai_2.txt", analyzer, null);
        assertNotNull(response);
        assertTrue(response.contains("[LỖI]") || response.contains("không tồn tại"),
                "Phản hồi khi tệp không tồn tại phải chứa thông báo lỗi rõ ràng");
    }

    @Test
    @DisplayName("F14-14c: processCommand SO_SANH với hai tệp hợp lệ trả về bảng so sánh chi tiết")
    void testProcessCommand_soSanh_validFiles_returnsComparisonTable() throws InvalidCommandException {
        String command = "SO_SANH data/vanban1_nfc.txt data/vanban2_nfd.txt";
        String response = parser.processCommand(command, analyzer, null);

        assertNotNull(response, "Phản hồi không được null");
        assertTrue(response.contains("SO SÁNH") || response.contains("BẢNG SO SÁNH"),
                "Phản hồi phải chứa tiêu đề bảng so sánh");
        assertTrue(response.contains("vanban1_nfc.txt"), "Phải chứa tên tệp 1");
        assertTrue(response.contains("vanban2_nfd.txt"), "Phải chứa tên tệp 2");
        assertTrue(response.contains("chung") || response.contains("Chung"), "Phải có mục từ chung");
        assertTrue(response.contains("riêng") || response.contains("Riêng"), "Phải có mục từ riêng");
        assertTrue(response.contains("tương đồng") || response.contains("Tương đồng") || response.contains("Jaccard"),
                "Phải hiển thị tỉ lệ tương đồng");
    }

    @Test
    @DisplayName("F14-14d: processCommand SO_SANH hỗ trợ đường dẫn có khoảng trắng được bọc trong dấu ngoặc kép")
    void testProcessCommand_soSanh_quotedPathsWithSpaces(@TempDir Path tempDir) throws IOException, InvalidCommandException {
        Path file1 = tempDir.resolve("tep mau mot.txt");
        Path file2 = tempDir.resolve("tep mau hai.txt");

        Files.writeString(file1, "Lập trình Java nâng cao kiến trúc hệ thống.", StandardCharsets.UTF_8);
        Files.writeString(file2, "Lập trình hệ thống đa luồng mạng TCP.", StandardCharsets.UTF_8);

        String command = String.format("SO_SANH \"%s\" \"%s\"", file1.toAbsolutePath(), file2.toAbsolutePath());
        String response = parser.processCommand(command, analyzer, null);

        assertNotNull(response);
        assertTrue(response.contains("tep mau mot.txt"));
        assertTrue(response.contains("tep mau hai.txt"));
        assertTrue(response.contains("SO SÁNH") || response.contains("BẢNG SO SÁNH"));
    }

    @Test
    @DisplayName("F14-15: processCommand BENCHMARK nhận diện đúng ClientCommand.BENCHMARK và trả về kết quả đo hiệu năng")
    void testProcessCommand_benchmark_returnsNotImplementedNotice() throws InvalidCommandException {
        String response = parser.processCommand("BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt", analyzer, null);
        assertNotNull(response);
        assertTrue(response.contains("BENCHMARK") || response.contains("HIỆU NĂNG"),
                "Phải nhận diện lệnh BENCHMARK và trả về kết quả so sánh hiệu năng");

        // Khi thiếu tham số đường dẫn tệp, phải ném InvalidCommandException
        assertThrows(InvalidCommandException.class, () -> parser.processCommand("benchmark", analyzer, null));
    }
}
