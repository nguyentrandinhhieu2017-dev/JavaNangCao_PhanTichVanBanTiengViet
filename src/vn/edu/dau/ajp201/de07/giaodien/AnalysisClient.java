package vn.edu.dau.ajp201.de07.giaodien;

import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Giao diện điều khiển dòng lệnh Console UI cho người dùng phía máy khách.
 * Phục vụ chức năng: F02 (Khách kết nối và gửi đường dẫn tệp / văn bản).
 */
public class AnalysisClient {

    public static final String DEFAULT_HOST = "127.0.0.1";
    public static final int DEFAULT_PORT = 9999;

    /**
     * Điểm nhập chính khi chạy ứng dụng máy khách từ dòng lệnh.
     */
    public static void main(String[] args) {
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;

        if (args.length > 0 && args[0] != null && !args[0].isBlank()) {
            host = args[0].trim();
        }
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1].trim());
            } catch (NumberFormatException ignored) {
            }
        }

        System.out.println("Đang kết nối tới máy chủ TCP tại " + host + ":" + port + "...");

        try (ClientNetworkHandler networkHandler = new ClientNetworkHandler()) {
            networkHandler.connect(host, port);
            System.out.println("Kết nối thành công tới máy chủ " + host + ":" + port + "!");

            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
            runSession(scanner, System.out, networkHandler);
        } catch (FileProcessingException e) {
            System.err.println("Lỗi kết nối tới máy chủ: " + e.getMessage());
        }
    }

    /**
     * Chạy phiên tương tác console giữa người dùng và máy chủ.
     *
     * @param scanner Scanner đọc dữ liệu người dùng nhập vào (UTF-8)
     * @param out Luồng in đầu ra (console output)
     * @param networkHandler Trình quản lý kết nối socket tới server
     */
    public static void runSession(Scanner scanner, PrintStream out, ClientNetworkHandler networkHandler) {
        printBanner(out);

        while (true) {
            out.print("AJP201-Client> ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            try {
                String response = networkHandler.sendCommand(line);
                out.println(response);

                if ("THOAT".equalsIgnoreCase(line) || (response != null && response.contains("TAM_BIET"))) {
                    out.println("Tạm biệt! Đã đóng kết nối với máy chủ.");
                    break;
                }
            } catch (FileProcessingException e) {
                out.println("[LỖI KẾT NỐI] " + e.getMessage());
                break;
            } catch (Exception e) {
                out.println("[LỖI] " + e.getMessage());
            }
        }
    }

    /**
     * In hướng dẫn cú pháp lệnh cho người dùng.
     */
    private static void printBanner(PrintStream out) {
        out.println("================================================================================");
        out.println("   AJP201 — HỆ THỐNG THỐNG KÊ VĂN BẢN TIẾNG VIỆT QUA MẠNG TCP (CLIENT)");
        out.println("================================================================================");
        out.println("HƯỚNG DẪN CÚ PHÁP LỆNH:");
        out.println("  1. PHAN_TICH <đường_dẫn_tệp> [topN]");
        out.println("     Ví dụ: PHAN_TICH data/vanban1_nfc.txt 5");
        out.println("  2. SO_SANH <tệp_1> <tệp_2>");
        out.println("     Ví dụ: SO_SANH data/vanban1_nfc.txt data/vanban_so_sanh.txt");
        out.println("  3. BENCHMARK <tệp_1> [tệp_2 ...]");
        out.println("     Ví dụ: BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt");
        out.println("  4. THOAT");
        out.println("     Ngắt kết nối và thoát chương trình.");
        out.println("================================================================================");
    }
}
