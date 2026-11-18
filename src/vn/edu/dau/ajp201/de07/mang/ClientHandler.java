package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;

import java.io.PrintWriter;
import java.net.Socket;

/**
 * Nhiệm vụ luồng phục vụ một kết nối máy khách qua Socket TCP.
 * Phục vụ chức năng: F02, F07, F10 (Trả bảng thống kê cho máy khách qua socket).
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final TextAnalyzer textAnalyzer;

    public ClientHandler(Socket socket, TextAnalyzer textAnalyzer) {
        this.socket = socket;
        this.textAnalyzer = textAnalyzer;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Gửi chuỗi phản hồi định dạng text UTF-8 về máy khách qua PrintWriter.
     */
    public void sendResponse(PrintWriter writer, String response) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
