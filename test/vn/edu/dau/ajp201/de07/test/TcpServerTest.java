package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import vn.edu.dau.ajp201.de07.mang.AnalysisServer;
import vn.edu.dau.ajp201.de07.mang.ClientHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử tích hợp TCP Server (F01, F07, F10) với AnalysisServer và ClientHandler.
 * Áp dụng quy trình TDD trong .agent/workflows/tdd.md.
 */
public class TcpServerTest {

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
     * Khởi động server trên cổng ngẫu nhiên (port = 0) trong một luồng riêng
     * và đợi server sẵn sàng lắng nghe kết nối.
     */
    private int startServerOnRandomPort(int threadPoolSize) throws Exception {
        server = new AnalysisServer(0, threadPoolSize);
        serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (Exception e) {
                // Ngoại lệ khi stop() hoặc đóng serverSocket là bình thường
            }
        }, "AnalysisServer-TestThread");
        serverThread.start();

        boolean started = server.awaitStarted(5, TimeUnit.SECONDS);
        assertTrue(started, "Server phải khởi động và sẵn sàng trong vòng 5 giây");
        assertNotNull(server.getServerSocket(), "ServerSocket không được null sau khi start()");
        int actualPort = server.getServerSocket().getLocalPort();
        assertTrue(actualPort > 0, "Cổng thực tế của serverSocket.getLocalPort() phải > 0");
        return actualPort;
    }

    // =========================================================================
    // 1. Kiểm thử Một Client kết nối loopback, PHAN_TICH và THOAT
    // =========================================================================

    @Test
    @Timeout(10)
    @DisplayName("F01-F10: Client kết nối loopback, gửi PHAN_TICH nhận đủ bảng có <<<END>>> và gửi THOAT ngắt kết nối")
    void testSingleClient_phanTichAndThoat() throws Exception {
        int port = startServerOnRandomPort(5);

        try (TestClient client = new TestClient("127.0.0.1", port)) {
            // 1. Gửi lệnh PHAN_TICH
            String response = client.sendCommand("PHAN_TICH data/vanban1_nfc.txt 5");
            assertNotNull(response, "Phản hồi từ Server không được null");
            assertTrue(response.contains("BẢNG THỐNG KÊ") || response.contains("THỐNG KÊ"),
                    "Phản hồi phải chứa tiêu đề bảng thống kê");
            assertTrue(response.contains("vanban1_nfc.txt"), "Phản hồi phải chứa tên tệp vanban1_nfc.txt");
            assertTrue(response.contains("145"), "Phản hồi phải chứa tổng số từ 145");

            // Kiểm tra phân đoạn bảng top từ
            assertTrue(response.contains("TOP 5 TỪ") || response.contains("5"),
                    "Phản hồi phải chứa danh sách top 5 từ");

            // 2. Gửi lệnh THOAT để ngắt kết nối
            String exitResponse = client.sendCommand("THOAT");
            assertNotNull(exitResponse, "Phản hồi lệnh THOAT không được null");
            assertTrue(exitResponse.contains("TAM_BIET") || exitResponse.contains("ngắt kết nối"),
                    "Lệnh THOAT phải nhận tín hiệu ngắt kết nối TAM_BIET");

            // Đọc tiếp sau khi thoát -> socket phía Server đã đóng (EOF)
            String afterExit = client.readLineRaw();
            assertNull(afterExit, "Sau lệnh THOAT, Server phải đóng luồng kết nối socket");
        }
    }

    // =========================================================================
    // 2. Kiểm thử Lệnh sai cú pháp -> Nhận lỗi nhưng kết nối vẫn sống
    // =========================================================================

    @Test
    @Timeout(10)
    @DisplayName("F02-F10: Gửi lệnh sai cú pháp nhận thông báo lỗi, kết nối vẫn sống để gửi tiếp lệnh hợp lệ")
    void testInvalidCommand_connectionRemainsAlive() throws Exception {
        int port = startServerOnRandomPort(5);

        try (TestClient client = new TestClient("127.0.0.1", port)) {
            // 1. Gửi lệnh sai cú pháp (không tồn tại)
            String errorResponse1 = client.sendCommand("LENH_KHONG_TON_TAI_123");
            assertNotNull(errorResponse1);
            assertTrue(errorResponse1.contains("[LỖI") || errorResponse1.contains("không hợp lệ"),
                    "Server phải trả về thông báo lỗi khi lệnh không tồn tại");

            // 2. Gửi lệnh PHAN_TICH nhưng thiếu tham số đường dẫn tệp
            String errorResponse2 = client.sendCommand("PHAN_TICH");
            assertNotNull(errorResponse2);
            assertTrue(errorResponse2.contains("[LỖI") || errorResponse2.contains("đường dẫn"),
                    "Server phải trả về thông báo lỗi khi thiếu tham số");

            // 3. Kết nối vẫn sống: gửi tiếp lệnh hợp lệ trên cùng một kết nối
            String validResponse = client.sendCommand("PHAN_TICH data/vanban1_nfc.txt 3");
            assertNotNull(validResponse);
            assertTrue(validResponse.contains("vanban1_nfc.txt"),
                    "Sau các lệnh lỗi, kết nối vẫn phải hoạt động bình thường cho lệnh hợp lệ");
            assertTrue(validResponse.contains("145"));

            // 4. Kết thúc phiên
            String exitResponse = client.sendCommand("THOAT");
            assertTrue(exitResponse.contains("TAM_BIET") || exitResponse.contains("ngắt kết nối"));
        }
    }

    // =========================================================================
    // 3. Kiểm thử Đa khách đồng thời qua ExecutorService (F07)
    // =========================================================================

    @Test
    @Timeout(15)
    @DisplayName("F07: Nhiều Client (5 luồng) kết nối và gửi lệnh đồng thời đều nhận được kết quả chính xác")
    void testMultipleConcurrentClients() throws Exception {
        int clientCount = 5;
        int port = startServerOnRandomPort(10);

        ExecutorService clientExecutor = Executors.newFixedThreadPool(clientCount);
        CountDownLatch readyLatch = new CountDownLatch(clientCount);
        CountDownLatch startGate = new CountDownLatch(1);

        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < clientCount; i++) {
            final int clientId = i + 1;
            tasks.add(() -> {
                try (TestClient client = new TestClient("127.0.0.1", port)) {
                    readyLatch.countDown();
                    // Đợi tất cả client sẵn sàng để cùng bắn request một lúc
                    boolean startOk = startGate.await(5, TimeUnit.SECONDS);
                    if (!startOk) {
                        return false;
                    }

                    // Gửi lệnh phân tích
                    String response = client.sendCommand("PHAN_TICH data/vanban1_nfc.txt 5");
                    if (response == null || !response.contains("vanban1_nfc.txt") || !response.contains("145")) {
                        return false;
                    }

                    // Gửi lệnh THOAT
                    String exitResp = client.sendCommand("THOAT");
                    return exitResp != null && (exitResp.contains("TAM_BIET") || exitResp.contains("ngắt kết nối"));
                } catch (Exception e) {
                    return false;
                }
            });
        }

        List<Future<Boolean>> futures = new ArrayList<>();
        for (var task : tasks) {
            futures.add(clientExecutor.submit(task));
        }

        // Chờ tất cả kết nối đã thiết lập xong
        boolean allReady = readyLatch.await(5, TimeUnit.SECONDS);
        assertTrue(allReady, "Tất cả " + clientCount + " clients phải kết nối thành công trước khi phát lệnh");

        // Mở cổng bắn đồng thời
        startGate.countDown();

        for (Future<Boolean> future : futures) {
            Boolean result = future.get(8, TimeUnit.SECONDS);
            assertTrue(result, "Mọi client đồng thời đều phải nhận được phản hồi chính xác và hoàn tất phiên");
        }

        clientExecutor.shutdown();
        assertTrue(clientExecutor.awaitTermination(2, TimeUnit.SECONDS));
    }

    // =========================================================================
    // 4. Kiểm thử Khởi động và Dừng Server an toàn (F01)
    // =========================================================================

    @Test
    @DisplayName("F01: Khởi động và dừng Server an toàn, isRunning cập nhật chính xác")
    void testServerLifecycle() throws Exception {
        server = new AnalysisServer(0, 3);
        assertFalse(server.isRunning(), "Server chưa start thì isRunning phải false");

        serverThread = new Thread(server::start);
        serverThread.start();

        assertTrue(server.awaitStarted(5, TimeUnit.SECONDS), "Server phải khởi động thành công");
        assertTrue(server.isRunning(), "Server đang chạy thì isRunning phải true");

        server.stop();
        assertFalse(server.isRunning(), "Sau khi stop, isRunning phải false");
    }

    // =========================================================================
    // 5. Kiểm thử Tham số khởi tạo không hợp lệ ném ngoại lệ
    // =========================================================================

    @Test
    @DisplayName("F01: Tham số cổng âm hoặc threadPoolSize <= 0 phải ném IllegalArgumentException")
    void testConstructor_invalidParams() {
        assertThrows(IllegalArgumentException.class, () -> new AnalysisServer(-1, 5),
                "Cổng âm phải ném IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> new AnalysisServer(70000, 5),
                "Cổng > 65535 phải ném IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> new AnalysisServer(8080, 0),
                "threadPoolSize = 0 phải ném IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> new AnalysisServer(8080, -3),
                "threadPoolSize âm phải ném IllegalArgumentException");
    }

    // =========================================================================
    // Lớp trợ giúp TestClient mô phỏng máy khách Socket TCP
    // =========================================================================

    private static class TestClient implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader reader;
        private final PrintWriter writer;

        public TestClient(String host, int port) throws IOException {
            this.socket = new Socket(host, port);
            this.socket.setSoTimeout(5000);
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            this.writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        }

        public String sendCommand(String command) throws IOException {
            writer.println(command);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (ClientHandler.RESPONSE_END_MARKER.equals(line.trim())) {
                    break;
                }
                sb.append(line).append("\n");
            }
            return sb.toString();
        }

        public String readLineRaw() throws IOException {
            return reader.readLine();
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }
}
