package vn.edu.dau.ajp201.de07.giaodien;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Quản lý kết nối Socket TCP phía Client, gửi câu lệnh và nhận bảng phản hồi từ Server.
 * Phục vụ chức năng: F02 (Khách kết nối qua Socket TCP).
 */
public class ClientNetworkHandler implements AutoCloseable {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    public ClientNetworkHandler() {
    }

    /**
     * Mở kết nối Socket tới Server.
     */
    public void connect(String host, int port) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Gửi dòng lệnh dạng text và nhận toàn bộ phản hồi từ Server.
     */
    public String sendCommand(String command) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
