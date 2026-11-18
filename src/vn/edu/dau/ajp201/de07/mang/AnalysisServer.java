package vn.edu.dau.ajp201.de07.mang;

import java.util.concurrent.ExecutorService;

/**
 * Máy chủ TCP đa luồng nhận yêu cầu phân tích từ khách và trả về kết quả qua socket.
 * Phục vụ chức năng: F01 (Khởi động máy chủ TCP đa luồng), F07 (Phục vụ nhiều khách đồng thời).
 */
public class AnalysisServer {
    private final int port;
    private final int threadPoolSize;
    private ExecutorService clientPool;
    private volatile boolean isRunning;

    public AnalysisServer(int port, int threadPoolSize) {
        this.port = port;
        this.threadPoolSize = threadPoolSize;
        this.isRunning = false;
    }

    /**
     * Khởi tạo ServerSocket và vòng lặp tiếp nhận khách kết nối.
     */
    public void start() {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Dừng máy chủ, đóng cổng và hủy bể luồng an toàn.
     */
    public void stop() {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    public static void main(String[] args) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
