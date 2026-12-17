package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import vn.edu.dau.ajp201.de07.mang.BoXuLyMayKhach;
import vn.edu.dau.ajp201.de07.mang.MayChuPhanTich;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class MayChuTcpTest {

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

    private int khoiDongMayChuCongNgauNhien(int soLuong) throws Exception {
        mayChu = new MayChuPhanTich(0, soLuong);
        luongMayChu = new Thread(() -> {
            try {
                mayChu.khoiDong();
            } catch (Exception ignored) {
            }
        }, "MayChuPhanTich-KiemThuTcp");
        luongMayChu.start();

        boolean daKhoiDong = mayChu.choKhoiDong(5, TimeUnit.SECONDS);
        assertTrue(daKhoiDong, "Máy chủ phải khởi động và sẵn sàng trong vòng 5 giây");
        assertNotNull(mayChu.layMayChuSocket(), "Socket máy chủ không được null");
        int congThucTe = mayChu.layMayChuSocket().getLocalPort();
        assertTrue(congThucTe > 0, "Cổng thực tế phải lớn hơn 0");
        return congThucTe;
    }

    @Test
    @Timeout(10)
    @DisplayName("F01-F10: Máy khách kết nối loopback, gửi PHAN_TICH nhận đủ bảng có <<<END>>> và gửi THOAT ngắt kết nối")
    void kiemTraMotMayKhachPhanTichVaThoat() throws Exception {
        int cong = khoiDongMayChuCongNgauNhien(5);

        try (MayKhachKiemThu mayKhach = new MayKhachKiemThu("127.0.0.1", cong)) {
            String phanHoi = mayKhach.guiLenh("PHAN_TICH data/vanban1_nfc.txt 5");
            assertNotNull(phanHoi);
            assertTrue(phanHoi.contains("BẢNG THỐNG KÊ") || phanHoi.contains("THỐNG KÊ"));
            assertTrue(phanHoi.contains("vanban1_nfc.txt"));
            assertTrue(phanHoi.contains("145"));
            assertTrue(phanHoi.contains("TOP 5 TỪ") || phanHoi.contains("5"));

            String phanHoiThoat = mayKhach.guiLenh("THOAT");
            assertNotNull(phanHoiThoat);
            assertTrue(phanHoiThoat.contains("TAM_BIET") || phanHoiThoat.contains("ngắt kết nối"));

            String dongSauThoat = mayKhach.docDongTho();
            assertNull(dongSauThoat, "Sau lệnh THOAT, máy chủ phải đóng luồng kết nối");
        }
    }

    @Test
    @Timeout(10)
    @DisplayName("F02-F10: Gửi lệnh sai cú pháp nhận thông báo lỗi, kết nối vẫn sống để gửi tiếp lệnh hợp lệ")
    void kiemTraLenhSaiCuPhapKetNoiVanSong() throws Exception {
        int cong = khoiDongMayChuCongNgauNhien(5);

        try (MayKhachKiemThu mayKhach = new MayKhachKiemThu("127.0.0.1", cong)) {
            String phanHoiLoi1 = mayKhach.guiLenh("LENH_KHONG_TON_TAI_123");
            assertNotNull(phanHoiLoi1);
            assertTrue(phanHoiLoi1.contains("[LỖI") || phanHoiLoi1.contains("không hợp lệ"));

            String phanHoiLoi2 = mayKhach.guiLenh("PHAN_TICH");
            assertNotNull(phanHoiLoi2);
            assertTrue(phanHoiLoi2.contains("[LỖI") || phanHoiLoi2.contains("đường dẫn"));

            String phanHoiHopLe = mayKhach.guiLenh("PHAN_TICH data/vanban1_nfc.txt 3");
            assertNotNull(phanHoiHopLe);
            assertTrue(phanHoiHopLe.contains("vanban1_nfc.txt"));
            assertTrue(phanHoiHopLe.contains("145"));

            String phanHoiThoat = mayKhach.guiLenh("THOAT");
            assertTrue(phanHoiThoat.contains("TAM_BIET") || phanHoiThoat.contains("ngắt kết nối"));
        }
    }

    @Test
    @Timeout(15)
    @DisplayName("F07: Nhiều máy khách (5 luồng) kết nối và gửi lệnh đồng thời đều nhận được kết quả chính xác")
    void kiemTraNhieuMayKhachDongThoi() throws Exception {
        int soMayKhach = 5;
        int cong = khoiDongMayChuCongNgauNhien(10);

        ExecutorService beLuongKhach = Executors.newFixedThreadPool(soMayKhach);
        CountDownLatch chotSanSang = new CountDownLatch(soMayKhach);
        CountDownLatch congBatDau = new CountDownLatch(1);

        List<Callable<Boolean>> danhSachTacVu = new ArrayList<>();
        for (int i = 0; i < soMayKhach; i++) {
            danhSachTacVu.add(() -> {
                try (MayKhachKiemThu mayKhach = new MayKhachKiemThu("127.0.0.1", cong)) {
                    chotSanSang.countDown();
                    if (!congBatDau.await(5, TimeUnit.SECONDS)) {
                        return false;
                    }

                    String phanHoi = mayKhach.guiLenh("PHAN_TICH data/vanban1_nfc.txt 5");
                    if (phanHoi == null || !phanHoi.contains("vanban1_nfc.txt") || !phanHoi.contains("145")) {
                        return false;
                    }

                    String phanHoiThoat = mayKhach.guiLenh("THOAT");
                    return phanHoiThoat != null && (phanHoiThoat.contains("TAM_BIET") || phanHoiThoat.contains("ngắt kết nối"));
                } catch (Exception e) {
                    return false;
                }
            });
        }

        List<Future<Boolean>> danhSachKetQua = new ArrayList<>();
        for (var tacVu : danhSachTacVu) {
            danhSachKetQua.add(beLuongKhach.submit(tacVu));
        }

        assertTrue(chotSanSang.await(5, TimeUnit.SECONDS));
        congBatDau.countDown();

        for (Future<Boolean> ketQua : danhSachKetQua) {
            assertTrue(ketQua.get(8, TimeUnit.SECONDS));
        }

        beLuongKhach.shutdown();
        assertTrue(beLuongKhach.awaitTermination(2, TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("F01: Khởi động và dừng máy chủ an toàn, dangChay cập nhật chính xác")
    void kiemTraVongDoiMayChu() throws Exception {
        mayChu = new MayChuPhanTich(0, 3);
        assertFalse(mayChu.dangChay());

        luongMayChu = new Thread(mayChu::khoiDong);
        luongMayChu.start();

        assertTrue(mayChu.choKhoiDong(5, TimeUnit.SECONDS));
        assertTrue(mayChu.dangChay());

        mayChu.dungLai();
        assertFalse(mayChu.dangChay());
    }

    @Test
    @DisplayName("F01: Tham số cổng âm hoặc số luồng <= 0 phải ném IllegalArgumentException")
    void kiemTraThamSoKhoiTaoKhongHopLe() {
        assertThrows(IllegalArgumentException.class, () -> new MayChuPhanTich(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> new MayChuPhanTich(70000, 5));
        assertThrows(IllegalArgumentException.class, () -> new MayChuPhanTich(8080, 0));
        assertThrows(IllegalArgumentException.class, () -> new MayChuPhanTich(8080, -3));
    }

    private static class MayKhachKiemThu implements AutoCloseable {
        private final Socket ketNoi;
        private final BufferedReader boDoc;
        private final PrintWriter boGhi;

        public MayKhachKiemThu(String diaChi, int cong) throws IOException {
            this.ketNoi = new Socket(diaChi, cong);
            this.ketNoi.setSoTimeout(5000);
            this.boDoc = new BufferedReader(new InputStreamReader(ketNoi.getInputStream(), StandardCharsets.UTF_8));
            this.boGhi = new PrintWriter(new OutputStreamWriter(ketNoi.getOutputStream(), StandardCharsets.UTF_8), true);
        }

        public String guiLenh(String lenh) throws IOException {
            boGhi.println(lenh);
            StringBuilder boDem = new StringBuilder();
            String dong;
            while ((dong = boDoc.readLine()) != null) {
                if (BoXuLyMayKhach.DAU_HIEU_KET_THUC_PHAN_HOI.equals(dong.trim())) {
                    break;
                }
                boDem.append(dong).append("\n");
            }
            return boDem.toString();
        }

        public String docDongTho() throws IOException {
            return boDoc.readLine();
        }

        @Override
        public void close() throws IOException {
            ketNoi.close();
        }
    }
}
