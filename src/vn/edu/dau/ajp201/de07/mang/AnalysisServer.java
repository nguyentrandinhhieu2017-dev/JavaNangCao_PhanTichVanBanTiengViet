package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Máy chủ TCP đa luồng nhận yêu cầu phân tích từ khách và trả về kết quả qua socket.
 * Phục vụ chức năng: F01 (Khởi động máy chủ TCP đa luồng), F07 (Phục vụ nhiều khách đồng thời).
 */
public class AnalysisServer {

    private final int port;
    private final int threadPoolSize;
    private final TextAnalyzer textAnalyzer;
    private ServerSocket serverSocket;
    private ExecutorService clientPool;
    private volatile boolean isRunning;
    private final CountDownLatch startLatch;

    public AnalysisServer(int port, int threadPoolSize) {
        this(port, threadPoolSize, new TextAnalyzer());
    }

    public AnalysisServer(int port, int threadPoolSize, TextAnalyzer textAnalyzer) {
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Cổng không hợp lệ: " + port + " (phải từ 0 đến 65535)");
        }
        if (threadPoolSize <= 0) {
            throw new IllegalArgumentException("Số luồng trong bể phải lớn hơn 0: " + threadPoolSize);
        }
        this.port = port;
        this.threadPoolSize = threadPoolSize;
        this.textAnalyzer = textAnalyzer != null ? textAnalyzer : new TextAnalyzer();
        this.isRunning = false;
        this.startLatch = new CountDownLatch(1);
    }

    /**
     * Khởi tạo ServerSocket và vòng lặp tiếp nhận khách kết nối.
     */
    public void start() {
        if (isRunning) {
            return;
        }
        isRunning = true;
        clientPool = Executors.newFixedThreadPool(threadPoolSize);

        try (ServerSocket ss = new ServerSocket(port)) {
            this.serverSocket = ss;
            startLatch.countDown();
            System.out.println("Máy chủ TCP đang lắng nghe tại cổng " + ss.getLocalPort()
                    + " với bể " + threadPoolSize + " luồng.");

            while (isRunning && !ss.isClosed()) {
                try {
                    Socket clientSocket = ss.accept();
                    if (!isRunning || ss.isClosed()) {
                        if (clientSocket != null && !clientSocket.isClosed()) {
                            clientSocket.close();
                        }
                        break;
                    }
                    clientPool.submit(new ClientHandler(clientSocket, textAnalyzer));
                } catch (SocketException e) {
                    // Xảy ra khi serverSocket.close() được gọi từ stop()
                    if (!isRunning || ss.isClosed()) {
                        break;
                    }
                    System.err.println("Lỗi tiếp nhận kết nối Socket: " + e.getMessage());
                } catch (IOException e) {
                    if (isRunning && !ss.isClosed()) {
                        System.err.println("Lỗi I/O khi nhận kết nối: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            if (isRunning) {
                System.err.println("Không thể khởi động ServerSocket tại cổng " + port + ": " + e.getMessage());
            }
        } finally {
            startLatch.countDown();
            stop();
        }
    }

    /**
     * Dừng máy chủ, đóng cổng và hủy bể luồng an toàn.
     */
    public void stop() {
        isRunning = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
        if (clientPool != null && !clientPool.isShutdown()) {
            clientPool.shutdown();
            try {
                if (!clientPool.awaitTermination(2, TimeUnit.SECONDS)) {
                    clientPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                clientPool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Chờ cho đến khi ServerSocket đã mở cổng và sẵn sàng tiếp nhận kết nối.
     */
    public boolean awaitStarted(long timeout, TimeUnit unit) throws InterruptedException {
        boolean ready = startLatch.await(timeout, unit);
        return ready && isRunning();
    }

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public int getPort() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            return serverSocket.getLocalPort();
        }
        return port;
    }

    public boolean isRunning() {
        return isRunning && serverSocket != null && !serverSocket.isClosed();
    }

    public static void main(String[] args) {
        int port = 8888;
        int poolSize = 10;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        }
        if (args.length > 1) {
            try {
                poolSize = Integer.parseInt(args[1]);
            } catch (NumberFormatException ignored) {
            }
        }

        AnalysisServer server = new AnalysisServer(port, poolSize);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
    }
}
