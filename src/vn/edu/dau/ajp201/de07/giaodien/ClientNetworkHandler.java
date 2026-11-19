package vn.edu.dau.ajp201.de07.giaodien;

import vn.edu.dau.ajp201.de07.mang.ClientHandler;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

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
     * Mở kết nối Socket tới Server với mã hóa UTF-8.
     *
     * @param host Địa chỉ máy chủ (IP hoặc hostname)
     * @param port Cổng dịch vụ của máy chủ (0 - 65535)
     * @throws FileProcessingException Nếu không thể kết nối hoặc có lỗi mạng
     */
    public void connect(String host, int port) throws FileProcessingException {
        if (host == null || host.isBlank()) {
            throw new FileProcessingException("Địa chỉ host không được null hoặc rỗng");
        }
        if (port < 0 || port > 65535) {
            throw new FileProcessingException("Cổng không hợp lệ: " + port + " (phải từ 0 đến 65535)");
        }

        close();

        try {
            this.socket = new Socket(host, port);
            this.socket.setSoTimeout(10000);
            this.reader = new BufferedReader(
                    new InputStreamReader(this.socket.getInputStream(), StandardCharsets.UTF_8));
            this.writer = new PrintWriter(
                    new OutputStreamWriter(this.socket.getOutputStream(), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            close();
            throw new FileProcessingException("Không thể kết nối tới máy chủ TCP tại " + host + ":" + port + ": " + e.getMessage(), e);
        }
    }

    /**
     * Gửi dòng lệnh dạng text và nhận toàn bộ phản hồi từ Server, tự động đọc qua các dòng
     * cho đến khi gặp RESPONSE_END_MARKER ("<<<END>>>") và loại bỏ marker này khỏi chuỗi trả về.
     *
     * @param command Lệnh cần gửi
     * @return Chuỗi phản hồi từ máy chủ đã loại bỏ marker kết thúc
     * @throws FileProcessingException Nếu có lỗi truyền thông I/O
     * @throws IllegalStateException Nếu chưa kết nối hoặc kết nối đã bị đóng
     * @throws IllegalArgumentException Nếu command là null
     */
    public String sendCommand(String command) throws FileProcessingException {
        if (command == null) {
            throw new IllegalArgumentException("Lệnh gửi đi không được null");
        }
        if (!isConnected()) {
            throw new IllegalStateException("Chưa kết nối tới máy chủ hoặc kết nối đã bị đóng.");
        }

        try {
            writer.println(command);
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (ClientHandler.RESPONSE_END_MARKER.equals(line.trim())) {
                    break;
                }
                response.append(line).append("\n");
            }
            return response.toString();
        } catch (IOException e) {
            throw new FileProcessingException("Lỗi giao tiếp khi gửi lệnh tới máy chủ: " + e.getMessage(), e);
        }
    }

    /**
     * Kiểm tra trạng thái kết nối của Socket.
     *
     * @return true nếu socket đã khởi tạo, đã kết nối và chưa đóng
     */
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    @Override
    public void close() {
        if (writer != null) {
            try {
                writer.close();
            } catch (Exception ignored) {
            }
            writer = null;
        }
        if (reader != null) {
            try {
                reader.close();
            } catch (Exception ignored) {
            }
            reader = null;
        }
        if (socket != null) {
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException ignored) {
            }
            socket = null;
        }
    }
}
