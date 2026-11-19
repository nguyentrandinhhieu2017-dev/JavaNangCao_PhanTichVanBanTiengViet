package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.InvalidCommandException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Nhiệm vụ luồng phục vụ một kết nối máy khách qua Socket TCP.
 * Phục vụ chức năng: F02, F07, F10 (Trả bảng thống kê cho máy khách qua socket).
 */
public class ClientHandler implements Runnable {

    public static final String RESPONSE_END_MARKER = "<<<END>>>";

    private final Socket socket;
    private final TextAnalyzer textAnalyzer;
    private final ProtocolParser protocolParser;

    public ClientHandler(Socket socket, TextAnalyzer textAnalyzer) {
        this(socket, textAnalyzer, new ProtocolParser());
    }

    public ClientHandler(Socket socket, TextAnalyzer textAnalyzer, ProtocolParser protocolParser) {
        this.socket = socket;
        this.textAnalyzer = textAnalyzer;
        this.protocolParser = protocolParser != null ? protocolParser : new ProtocolParser();
    }

    @Override
    public void run() {
        try (
            Socket clientSocket = this.socket;
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                try {
                    String response = protocolParser.processCommand(line, textAnalyzer);
                    sendResponse(writer, response);
                    if (response != null && response.startsWith(ProtocolParser.DISCONNECT_SIGNAL)) {
                        break;
                    }
                } catch (InvalidCommandException e) {
                    sendResponse(writer, "[LỖI CÚ PHÁP] " + e.getMessage());
                } catch (Exception e) {
                    sendResponse(writer, "[LỖI HỆ THỐNG] " + e.getMessage());
                }
            }
        } catch (IOException e) {
            // Khách đóng kết nối hoặc ngắt mạng đột ngột
        }
    }

    /**
     * Gửi chuỗi phản hồi định dạng text UTF-8 về máy khách qua PrintWriter kèm dấu hiệu kết thúc.
     */
    public void sendResponse(PrintWriter writer, String response) {
        if (response != null) {
            writer.print(response);
            if (!response.endsWith("\n")) {
                writer.println();
            }
        }
        writer.println(RESPONSE_END_MARKER);
    }
}
