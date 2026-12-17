package vn.edu.dau.ajp201.de07.test;

import vn.edu.dau.ajp201.de07.dongthoi.BoPhanTichSongSong;
import vn.edu.dau.ajp201.de07.model.KetQuaDoHieuNang;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

public class KiemThuDoHieuNangSongSong {

    public static void main(String[] args) {
        System.out.println("=== KIỂM THỬ XỬ LÝ ĐỒNG THỜI VÀ ĐO HIỆU NĂNG (F08, F09) ===");

        BoPhanTichVanBan boPhanTich = new BoPhanTichVanBan();
        List<Path> danhSachTep = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("data/vanban2_nfd.txt"),
                Path.of("data/vanban_so_sanh.txt")
        );

        try (BoPhanTichSongSong boPhanTichSongSong = new BoPhanTichSongSong(
                Executors.newFixedThreadPool(4), boPhanTich)) {

            System.out.println("1. Đang chạy đếm tần suất song song trên 3 tệp...");
            Map<String, Integer> bangTanSuat = boPhanTichSongSong.demNhieuTep(danhSachTep);
            System.out.println("-> Tổng số từ phân biệt tìm thấy: " + bangTanSuat.size());
            System.out.println("-> Top 5 từ xuất hiện nhiều nhất:");
            bangTanSuat.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .limit(5)
                    .forEach(e -> System.out.printf("   + '%s': %d lần\n", e.getKey(), e.getValue()));

            System.out.println("\n2. Đang thực thi đo hiệu năng (Tuần tự so với Song song)...");
            KetQuaDoHieuNang ketQua = boPhanTichSongSong.chayDoHieuNang(danhSachTep);
            System.out.printf("-> Thời gian tuần tự   : %d ms\n", ketQua.thoiGianTuanTuMs());
            System.out.printf("-> Thời gian song song : %d ms\n", ketQua.thoiGianSongSongMs());
            System.out.printf("-> Hệ số tăng tốc      : %.2fx\n", ketQua.heSoTangToc());
            System.out.printf("-> Đánh giá            : %s\n",
                    ketQua.laSongSongNhanhHon() ? "Song song nhanh hơn" : "Tuần tự nhanh hơn hoặc tương đương (tệp nhỏ)");

            System.out.println("\n=== HOÀN TẤT KIỂM THỬ THÀNH CÔNG ===");
        } catch (Exception e) {
            System.err.println("[LỖI] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
