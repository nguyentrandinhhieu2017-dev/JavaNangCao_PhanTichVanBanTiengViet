package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import vn.edu.dau.ajp201.de07.giaodien.AnalysisClient;
import vn.edu.dau.ajp201.de07.giaodien.ClientNetworkHandler;
import vn.edu.dau.ajp201.de07.mang.AnalysisServer;
import vn.edu.dau.ajp201.de07.mang.ClientHandler;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử tầng mạng Client (F02) với ClientNetworkHandler và AnalysisClient.
 * Áp dụng quy trình TDD trong .agent/workflows/tdd.md.
 */
public class ClientNetworkHandlerTest {

    private AnalysisServer server;
    private Thread serverThread;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop();
        }
        if (serverThread != null && serverThread.isAlive()) {
            serverThread.interrupt();
            try {
                serverThread.join(2000);
            } catch (InterruptedException ignored) {
            }
        }
    }

    /**
     * Khởi động server trên cổng ngẫu nhiên (port = 0) và chờ sẵn sàng.
     */
    private int startServerOnRandomPort() throws Exception {
        server = new AnalysisServer(0, 5);
        serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (Exception ignored) {
            }
        }, "AnalysisServer-ClientTestThread");
        serverThread.start();

        boolean started = server.awaitStarted(5, TimeUnit.SECONDS);
        assertTrue(started, "Server phải khởi động thành công trong vòng 5 giây");
        assertNotNull(server.getServerSocket(), "ServerSocket không được null");
        return server.getServerSocket().getLocalPort();
    }

    /**
     * Tìm một cổng loopback chắc chắn đang đóng để thử kết nối lỗi.
     */
    private int getClosedPort() throws IOException {
        try (ServerSocket tempSocket = new ServerSocket(0)) {
            tempSocket.setReuseAddress(true);
            return tempSocket.getLocalPort();
        }
    }

    // =========================================================================
    // 1. Trường hợp biên: Kết nối tới cổng không mở hoặc địa chỉ không tồn tại
    // =========================================================================

    @Test
    @DisplayName("F02-01: Kết nối tới cổng không mở ném FileProcessingException")
    void testConnect_unopenedPort_throwsFileProcessingException() throws Exception {
        int closedPort = getClosedPort();
        try (ClientNetworkHandler handler = new ClientNetworkHandler()) {
            FileProcessingException ex = assertThrows(FileProcessingException.class, () ->
                    handler.connect("127.0.0.1", closedPort));
            assertNotNull(ex.getMessage(), "Thông báo lỗi ngoại lệ không được null");
            assertFalse(handler.isConnected(), "Handler chưa kết nối thì isConnected() phải false");
        }
    }

    @Test
    @DisplayName("F02-02: Kết nối tới hostname không xác định ném FileProcessingException")
    void testConnect_unknownHost_throwsFileProcessingException() {
        try (ClientNetworkHandler handler = new ClientNetworkHandler()) {
            assertThrows(FileProcessingException.class, () ->
                    handler.connect("host.khong.ton.tai.local.ajp201", 9999));
            assertFalse(handler.isConnected(), "Không kết nối được thì isConnected() phải false");
        }
    }

    // =========================================================================
    // 2. Trường hợp biên: Gửi lệnh khi chưa kết nối hoặc đã đóng kết nối
    // =========================================================================

    @Test
    @DisplayName("F02-03: Gửi lệnh khi chưa kết nối ném IllegalStateException")
    void testSendCommand_beforeConnect_throwsIllegalStateException() {
        try (ClientNetworkHandler handler = new ClientNetworkHandler()) {
            assertThrows(IllegalStateException.class, () ->
                    handler.sendCommand("PHAN_TICH data/vanban1_nfc.txt 5"));
        }
    }

    @Test
    @DisplayName("F02-04: Gửi lệnh sau khi đã đóng kết nối ném IllegalStateException")
    void testSendCommand_afterClose_throwsIllegalStateException() throws Exception {
        int port = startServerOnRandomPort();
        ClientNetworkHandler handler = new ClientNetworkHandler();
        handler.connect("127.0.0.1", port);
        assertTrue(handler.isConnected(), "Sau khi connect thành công thì isConnected() phải true");

        handler.close();
        assertFalse(handler.isConnected(), "Sau khi close() thì isConnected() phải false");

        assertThrows(IllegalStateException.class, () ->
                handler.sendCommand("PHAN_TICH data/vanban1_nfc.txt 5"));
    }

    @Test
    @DisplayName("F02-05: Gửi lệnh null ném IllegalArgumentException")
    void testSendCommand_nullCommand_throwsIllegalArgumentException() throws Exception {
        int port = startServerOnRandomPort();
        try (ClientNetworkHandler handler = new ClientNetworkHandler()) {
            handler.connect("127.0.0.1", port);
            assertThrows(IllegalArgumentException.class, () -> handler.sendCommand(null));
        }
    }

    // =========================================================================
    // 3. Tích hợp trọn vẹn: Kết nối, gửi PHAN_TICH, nhận kết quả không có <<<END>>>, gửi THOAT và đóng
    // =========================================================================

    @Test
    @Timeout(10)
    @DisplayName("F02-06: Kết nối tới server, gửi PHAN_TICH, nhận đủ bảng loại bỏ <<<END>>>, gửi THOAT và đóng sạch sẽ")
    void testConnect_phanTichAndThoat() throws Exception {
        int port = startServerOnRandomPort();

        try (ClientNetworkHandler handler = new ClientNetworkHandler()) {
            handler.connect("127.0.0.1", port);
            assertTrue(handler.isConnected(), "Socket phải ở trạng thái đã kết nối");

            // 1. Gửi lệnh PHAN_TICH và nhận trọn vẹn kết quả
            String response = handler.sendCommand("PHAN_TICH data/vanban1_nfc.txt 5");
            assertNotNull(response, "Phản hồi từ Server không được null");
            assertTrue(response.contains("BẢNG THỐNG KÊ") || response.contains("THỐNG KÊ"),
                    "Phản hồi phải chứa tiêu đề bảng thống kê");
            assertTrue(response.contains("vanban1_nfc.txt"), "Phản hồi phải chứa tên tệp");
            assertTrue(response.contains("145"), "Phản hồi phải chứa tổng số từ 145");
            assertFalse(response.contains(ClientHandler.RESPONSE_END_MARKER),
                    "Marker " + ClientHandler.RESPONSE_END_MARKER + " phải được loại bỏ khỏi chuỗi phản hồi");

            // 2. Gửi lệnh THOAT
            String exitResponse = handler.sendCommand("THOAT");
            assertNotNull(exitResponse, "Phản hồi lệnh THOAT không được null");
            assertTrue(exitResponse.contains("TAM_BIET") || exitResponse.contains("ngắt kết nối"),
                    "Lệnh THOAT phải nhận tín hiệu ngắt kết nối");
            assertFalse(exitResponse.contains(ClientHandler.RESPONSE_END_MARKER),
                    "Marker kết thúc không được xuất hiện trong chuỗi phản hồi THOAT");

            // Đóng kết nối
            handler.close();
            assertFalse(handler.isConnected(), "Sau khi close() isConnected() phải false");
        }
    }

    @Test
    @Timeout(10)
    @DisplayName("F02-07: Gửi lệnh lỗi nhận thông báo lỗi (không có marker), kết nối vẫn gửi tiếp lệnh hợp lệ được")
    void testInvalidCommand_flow() throws Exception {
        int port = startServerOnRandomPort();

        try (ClientNetworkHandler handler = new ClientNetworkHandler()) {
            handler.connect("127.0.0.1", port);

            // Gửi lệnh không hợp lệ
            String errResponse = handler.sendCommand("LENH_LA_123");
            assertNotNull(errResponse);
            assertTrue(errResponse.contains("[LỖI") || errResponse.contains("không hợp lệ"));
            assertFalse(errResponse.contains(ClientHandler.RESPONSE_END_MARKER));

            // Tiếp tục gửi lệnh hợp lệ trên cùng kết nối
            String okResponse = handler.sendCommand("PHAN_TICH data/vanban1_nfc.txt 3");
            assertNotNull(okResponse);
            assertTrue(okResponse.contains("vanban1_nfc.txt"));
            assertFalse(okResponse.contains(ClientHandler.RESPONSE_END_MARKER));

            // Thoát
            String exitResponse = handler.sendCommand("THOAT");
            assertNotNull(exitResponse);
            assertFalse(exitResponse.contains(ClientHandler.RESPONSE_END_MARKER));
        }
    }

    // =========================================================================
    // 4. Kiểm thử giao diện dòng lệnh AnalysisClient Console UI
    // =========================================================================

    @Test
    @Timeout(10)
    @DisplayName("F02-08: AnalysisClient tương tác console gửi lệnh PHAN_TICH và THOAT thoát vòng lặp thành công")
    void testAnalysisClient_interactiveSession() throws Exception {
        int port = startServerOnRandomPort();

        String simulatedUserInput = "PHAN_TICH data/vanban1_nfc.txt 5\nTHOAT\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedUserInput.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        try (ClientNetworkHandler handler = new ClientNetworkHandler()) {
            handler.connect("127.0.0.1", port);
            AnalysisClient.runSession(scanner, printStream, handler);
        }

        String consoleOutput = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("PHAN_TICH") || consoleOutput.contains("CÚ PHÁP") || consoleOutput.contains("HƯỚNG DẪN"),
                "Console UI phải hiển thị hướng dẫn cú pháp");
        assertTrue(consoleOutput.contains("vanban1_nfc.txt"), "Console UI phải in kết quả phân tích tệp");
        assertTrue(consoleOutput.contains("TAM_BIET") || consoleOutput.contains("Tạm biệt") || consoleOutput.contains("Đã đóng"),
                "Console UI phải thông báo thoát khi người dùng gõ THOAT");
    }
}
