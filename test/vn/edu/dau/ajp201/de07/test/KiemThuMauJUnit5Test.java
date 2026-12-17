package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.KetQuaDoHieuNang;
import vn.edu.dau.ajp201.de07.model.ThongKeCau;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;

import static org.junit.jupiter.api.Assertions.*;

public class KiemThuMauJUnit5Test {

    @Test
    @DisplayName("Kiểm thử khởi tạo bản ghi ThongKeTu bất biến")
    void kiemTraThongKeTu() {
        ThongKeTu thongKe = new ThongKeTu("tiếng-việt", 42);
        assertEquals("tiếng-việt", thongKe.tu());
        assertEquals(42, thongKe.soLan());
    }

    @Test
    @DisplayName("Kiểm thử bản ghi ThongKeCau")
    void kiemTraThongKeCau() {
        ThongKeCau thongKeCau = new ThongKeCau(5, 12.5);
        assertEquals(5, thongKeCau.soCau());
        assertEquals(12.5, thongKeCau.doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("Kiểm thử KetQuaDoHieuNang và phương thức laSongSongNhanhHon")
    void kiemTraKetQuaDoHieuNang() {
        KetQuaDoHieuNang ketQua = new KetQuaDoHieuNang(100L, 40L, 2.5);
        assertEquals(100L, ketQua.thoiGianTuanTuMs());
        assertEquals(40L, ketQua.thoiGianSongSongMs());
        assertEquals(2.5, ketQua.heSoTangToc(), 0.001);
        assertTrue(ketQua.laSongSongNhanhHon(), "Xử lý song song phải nhanh hơn tuần tự");
    }
}
