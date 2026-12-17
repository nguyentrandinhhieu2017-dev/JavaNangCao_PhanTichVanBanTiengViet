package vn.edu.dau.ajp201.de07.giaodien;

import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class MayKhachPhanTich {

    public static final String DIA_CHI_MAC_DINH = "127.0.0.1";
    public static final int CONG_MAC_DINH = 9999;

    public static void main(String[] args) {
        String diaChi = DIA_CHI_MAC_DINH;
        int cong = CONG_MAC_DINH;

        if (args.length > 0 && args[0] != null && !args[0].isBlank()) {
            diaChi = args[0].trim();
        }
        if (args.length > 1) {
            try {
                cong = Integer.parseInt(args[1].trim());
            } catch (NumberFormatException ignored) {
            }
        }

        System.out.println("Đang kết nối tới máy chủ TCP tại " + diaChi + ":" + cong + "...");

        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            boKetNoi.ketNoi(diaChi, cong);
            System.out.println("Kết nối thành công tới máy chủ " + diaChi + ":" + cong + "!");

            Scanner boDoc = new Scanner(System.in, StandardCharsets.UTF_8);
            chayPhienLamViec(boDoc, System.out, boKetNoi);
        } catch (NgoaiLeXuLyTep e) {
            System.err.println("Lỗi kết nối tới máy chủ: " + e.getMessage());
        }
    }

    public static void chayPhienLamViec(Scanner boDoc, PrintStream luongXuat, BoKetNoiMayKhach boKetNoi) {
        inHuongDan(luongXuat);

        while (true) {
            luongXuat.print("AJP201-MayKhach> ");
            if (!boDoc.hasNextLine()) {
                break;
            }

            String dongLenh = boDoc.nextLine().trim();
            if (dongLenh.isEmpty()) {
                continue;
            }

            try {
                String phanHoi = boKetNoi.guiLenh(dongLenh);
                luongXuat.println(phanHoi);

                if ("THOAT".equalsIgnoreCase(dongLenh) || (phanHoi != null && phanHoi.contains("TAM_BIET"))) {
                    luongXuat.println("Tạm biệt! Đã đóng kết nối với máy chủ.");
                    break;
                }
            } catch (NgoaiLeXuLyTep e) {
                luongXuat.println("[LỖI KẾT NỐI] " + e.getMessage());
                break;
            } catch (Exception e) {
                luongXuat.println("[LỖI] " + e.getMessage());
            }
        }
    }

    private static void inHuongDan(PrintStream luongXuat) {
        luongXuat.println("================================================================================");
        luongXuat.println("   AJP201 — HỆ THỐNG THỐNG KÊ VĂN BẢN TIẾNG VIỆT QUA MẠNG TCP (MÁY KHÁCH)");
        luongXuat.println("================================================================================");
        luongXuat.println("HƯỚNG DẪN CÚ PHÁP LỆNH:");
        luongXuat.println("  1. PHAN_TICH <đường_dẫn_tệp> [topN]");
        luongXuat.println("     Ví dụ: PHAN_TICH data/vanban1_nfc.txt 5");
        luongXuat.println("  2. SO_SANH <tệp_1> <tệp_2>");
        luongXuat.println("     Ví dụ: SO_SANH data/vanban1_nfc.txt data/vanban_so_sanh.txt");
        luongXuat.println("  3. BENCHMARK <tệp_1> [tệp_2 ...]");
        luongXuat.println("     Ví dụ: BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt");
        luongXuat.println("  4. THOAT");
        luongXuat.println("     Ngắt kết nối và thoát chương trình.");
        luongXuat.println("================================================================================");
    }
}
