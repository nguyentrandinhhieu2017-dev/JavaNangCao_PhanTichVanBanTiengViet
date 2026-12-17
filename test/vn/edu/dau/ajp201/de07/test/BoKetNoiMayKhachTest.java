package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import vn.edu.dau.ajp201.de07.giaodien.BoKetNoiMayKhach;
import vn.edu.dau.ajp201.de07.giaodien.MayKhachPhanTich;
import vn.edu.dau.ajp201.de07.mang.BoXuLyMayKhach;
import vn.edu.dau.ajp201.de07.mang.MayChuPhanTich;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class BoKetNoiMayKhachTest {

    private MayChuPhanTich mayChu;
    private Thread luongMayChu;

    @AfterEach
    void donDep() {
        if (mayChu != null) {
            mayChu.dungLai();
        }
        if (luongMayChu != null && luongMayChu.isAlive()) {
            luongMayChu.interrupt();
            try {
                luongMayChu.join(2000);
            } catch (InterruptedException ignored) {
            }
        }
    }

    private int khoiDongMayChuCongNgauNhien() throws Exception {
        mayChu = new MayChuPhanTich(0, 5);
        luongMayChu = new Thread(() -> {
            try {
                mayChu.khoiDong();
            } catch (Exception ignored) {
            }
        }, "MayChuPhanTich-KiemThuMayKhach");
        luongMayChu.start();

        boolean daKhoiDong = mayChu.choKhoiDong(5, TimeUnit.SECONDS);
        assertTrue(daKhoiDong, "Máy chủ phải khởi động thành công trong vòng 5 giây");
        assertNotNull(mayChu.layMayChuSocket(), "Socket máy chủ không được null");
        return mayChu.layMayChuSocket().getLocalPort();
    }

    private int layCongDaDong() throws IOException {
        try (ServerSocket socketTam = new ServerSocket(0)) {
            socketTam.setReuseAddress(true);
            return socketTam.getLocalPort();
        }
    }

    @Test
    @DisplayName("F02-01: Kết nối tới cổng không mở ném NgoaiLeXuLyTep")
    void kiemTraKetNoiCongDong() throws Exception {
        int congDong = layCongDaDong();
        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            NgoaiLeXuLyTep ngoaiLe = assertThrows(NgoaiLeXuLyTep.class, () ->
                    boKetNoi.ketNoi("127.0.0.1", congDong));
            assertNotNull(ngoaiLe.getMessage(), "Thông báo lỗi ngoại lệ không được null");
            assertFalse(boKetNoi.daKetNoi(), "Chưa kết nối thì daKetNoi() phải trả về false");
        }
    }

    @Test
    @DisplayName("F02-02: Kết nối tới địa chỉ máy chủ không xác định ném NgoaiLeXuLyTep")
    void kiemTraKetNoiDiaChiKhongTonTai() {
        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            assertThrows(NgoaiLeXuLyTep.class, () ->
                    boKetNoi.ketNoi("host.khong.ton.tai.local.ajp201", 9999));
            assertFalse(boKetNoi.daKetNoi(), "Không kết nối được thì daKetNoi() phải trả về false");
        }
    }

    @Test
    @DisplayName("F02-03: Gửi lệnh khi chưa kết nối ném IllegalStateException")
    void kiemTraGuiLenhKhiChuaKetNoi() {
        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            assertThrows(IllegalStateException.class, () ->
                    boKetNoi.guiLenh("PHAN_TICH data/vanban1_nfc.txt 5"));
        }
    }

    @Test
    @DisplayName("F02-04: Gửi lệnh sau khi đã đóng kết nối ném IllegalStateException")
    void kiemTraGuiLenhSauKhiDong() throws Exception {
        int cong = khoiDongMayChuCongNgauNhien();
        BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach();
        boKetNoi.ketNoi("127.0.0.1", cong);
        assertTrue(boKetNoi.daKetNoi(), "Sau khi kết nối thành công thì daKetNoi() phải true");

        boKetNoi.close();
        assertFalse(boKetNoi.daKetNoi(), "Sau khi đóng thì daKetNoi() phải false");

        assertThrows(IllegalStateException.class, () ->
                boKetNoi.guiLenh("PHAN_TICH data/vanban1_nfc.txt 5"));
    }

    @Test
    @DisplayName("F02-05: Gửi lệnh null ném IllegalArgumentException")
    void kiemTraGuiLenhNull() throws Exception {
        int cong = khoiDongMayChuCongNgauNhien();
        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            boKetNoi.ketNoi("127.0.0.1", cong);
            assertThrows(IllegalArgumentException.class, () -> boKetNoi.guiLenh(null));
        }
    }

    @Test
    @Timeout(10)
    @DisplayName("F02-06: Kết nối tới máy chủ, gửi PHAN_TICH, nhận đủ bảng loại bỏ <<<END>>>, gửi THOAT và đóng sạch sẽ")
    void kiemTraKetNoiPhanTichVaThoat() throws Exception {
        int cong = khoiDongMayChuCongNgauNhien();

        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            boKetNoi.ketNoi("127.0.0.1", cong);
            assertTrue(boKetNoi.daKetNoi(), "Kết nối phải ở trạng thái hoạt động");

            String phanHoi = boKetNoi.guiLenh("PHAN_TICH data/vanban1_nfc.txt 5");
            assertNotNull(phanHoi, "Phản hồi từ máy chủ không được null");
            assertTrue(phanHoi.contains("BẢNG THỐNG KÊ") || phanHoi.contains("THỐNG KÊ"),
                    "Phản hồi phải chứa tiêu đề bảng thống kê");
            assertTrue(phanHoi.contains("vanban1_nfc.txt"), "Phản hồi phải chứa tên tệp");
            assertTrue(phanHoi.contains("145"), "Phản hồi phải chứa tổng số từ 145");
            assertFalse(phanHoi.contains(BoXuLyMayKhach.DAU_HIEU_KET_THUC_PHAN_HOI),
                    "Dấu hiệu kết thúc phải được loại bỏ khỏi chuỗi phản hồi");

            String phanHoiThoat = boKetNoi.guiLenh("THOAT");
            assertNotNull(phanHoiThoat, "Phản hồi lệnh THOAT không được null");
            assertTrue(phanHoiThoat.contains("TAM_BIET") || phanHoiThoat.contains("ngắt kết nối"),
                    "Lệnh THOAT phải nhận tín hiệu ngắt kết nối");
            assertFalse(phanHoiThoat.contains(BoXuLyMayKhach.DAU_HIEU_KET_THUC_PHAN_HOI),
                    "Dấu hiệu kết thúc không được xuất hiện trong phản hồi THOAT");

            boKetNoi.close();
            assertFalse(boKetNoi.daKetNoi(), "Sau khi đóng daKetNoi() phải false");
        }
    }

    @Test
    @Timeout(10)
    @DisplayName("F02-07: Gửi lệnh lỗi nhận thông báo lỗi (không có dấu hiệu kết thúc), kết nối vẫn gửi tiếp lệnh hợp lệ được")
    void kiemTraLenhKhongHopLe() throws Exception {
        int cong = khoiDongMayChuCongNgauNhien();

        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            boKetNoi.ketNoi("127.0.0.1", cong);

            String phanHoiLoi = boKetNoi.guiLenh("LENH_LA_123");
            assertNotNull(phanHoiLoi);
            assertTrue(phanHoiLoi.contains("[LỖI") || phanHoiLoi.contains("không hợp lệ"));
            assertFalse(phanHoiLoi.contains(BoXuLyMayKhach.DAU_HIEU_KET_THUC_PHAN_HOI));

            String phanHoiHopLe = boKetNoi.guiLenh("PHAN_TICH data/vanban1_nfc.txt 3");
            assertNotNull(phanHoiHopLe);
            assertTrue(phanHoiHopLe.contains("vanban1_nfc.txt"));
            assertFalse(phanHoiHopLe.contains(BoXuLyMayKhach.DAU_HIEU_KET_THUC_PHAN_HOI));

            String phanHoiThoat = boKetNoi.guiLenh("THOAT");
            assertNotNull(phanHoiThoat);
            assertFalse(phanHoiThoat.contains(BoXuLyMayKhach.DAU_HIEU_KET_THUC_PHAN_HOI));
        }
    }

    @Test
    @Timeout(10)
    @DisplayName("F02-08: MayKhachPhanTich tương tác dòng lệnh gửi PHAN_TICH và THOAT thoát vòng lặp thành công")
    void kiemTraPhienTuongTacMayKhach() throws Exception {
        int cong = khoiDongMayChuCongNgauNhien();

        String dauVaoMoPhong = "PHAN_TICH data/vanban1_nfc.txt 5\nTHOAT\n";
        Scanner boDoc = new Scanner(new ByteArrayInputStream(dauVaoMoPhong.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        ByteArrayOutputStream boDemXuat = new ByteArrayOutputStream();
        PrintStream luongXuat = new PrintStream(boDemXuat, true, StandardCharsets.UTF_8);

        try (BoKetNoiMayKhach boKetNoi = new BoKetNoiMayKhach()) {
            boKetNoi.ketNoi("127.0.0.1", cong);
            MayKhachPhanTich.chayPhienLamViec(boDoc, luongXuat, boKetNoi);
        }

        String ketQuaManHinh = boDemXuat.toString(StandardCharsets.UTF_8);
        assertTrue(ketQuaManHinh.contains("PHAN_TICH") || ketQuaManHinh.contains("CÚ PHÁP") || ketQuaManHinh.contains("HƯỚNG DẪN"),
                "Giao diện dòng lệnh phải hiển thị hướng dẫn cú pháp");
        assertTrue(ketQuaManHinh.contains("vanban1_nfc.txt"), "Giao diện dòng lệnh phải in kết quả phân tích tệp");
        assertTrue(ketQuaManHinh.contains("TAM_BIET") || ketQuaManHinh.contains("Tạm biệt") || ketQuaManHinh.contains("Đã đóng"),
                "Giao diện dòng lệnh phải thông báo thoát khi người dùng gõ THOAT");
    }
}
