package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.model.KetQuaSoSanh;
import vn.edu.dau.ajp201.de07.model.ThongKeTep;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class BoPhanTichVanBanTest {

    private BoPhanTichVanBan boPhanTich;

    @BeforeEach
    void khoiTao() {
        boPhanTich = new BoPhanTichVanBan();
    }

    @Test
    @DisplayName("BoPhanTichVanBan-01: Đường dẫn null hoặc không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraDuongDanKhongHopLe() {
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTich.phanTich((Path) null, 5, false));

        Path khongTonTai = Path.of("tep_khong_ton_tai_123456.txt");
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTich.phanTich(khongTonTai, 5, false));
    }

    @Test
    @DisplayName("BoPhanTichVanBan-02: Tệp rỗng hoặc chỉ có dấu câu trả về ThongKeTep với các giá trị rỗng/0")
    void kiemTraTepRongHoacChiDauCau(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepRong = thuMucTam.resolve("rong.txt");
        Files.createFile(tepRong);

        ThongKeTep ketQuaRong = boPhanTich.phanTich(tepRong, 5, false);
        assertNotNull(ketQuaRong);
        assertTrue(ketQuaRong.tenTep().contains("rong.txt"));
        assertEquals(0, ketQuaRong.tongSoTu());
        assertTrue(ketQuaRong.tuPhoBienNhat().isEmpty());
        assertEquals(0, ketQuaRong.thongKeCau().soCau());
        assertEquals(0.0, ketQuaRong.thongKeCau().doDaiTrungBinh(), 0.001);

        Path tepDauCau = thuMucTam.resolve("daucau.txt");
        Files.writeString(tepDauCau, "   ...  \n  !!!   ???  \n", StandardCharsets.UTF_8);

        ThongKeTep ketQuaDauCau = boPhanTich.phanTich(tepDauCau, 5, false);
        assertNotNull(ketQuaDauCau);
        assertEquals(0, ketQuaDauCau.tongSoTu());
        assertTrue(ketQuaDauCau.tuPhoBienNhat().isEmpty());
        assertEquals(0, ketQuaDauCau.thongKeCau().soCau());
        assertEquals(0.0, ketQuaDauCau.thongKeCau().doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("BoPhanTichVanBan-03: phanTich kết hợp trọn vẹn F03 + F04 + F05 + F06 trên tệp data/vanban1_nfc.txt")
    void kiemTraPhanTichTepMauThucTe() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        assertTrue(Files.exists(duongDan));

        ThongKeTep thongKe = boPhanTich.phanTich(duongDan, 5, false);
        assertNotNull(thongKe);
        assertTrue(thongKe.tenTep().contains("vanban1_nfc.txt"));
        assertEquals(145, thongKe.tongSoTu());

        List<ThongKeTu> tuPhoBien = thongKe.tuPhoBienNhat();
        assertEquals(5, tuPhoBien.size());
        assertEquals("và", tuPhoBien.get(0).tu());
        assertEquals(5, tuPhoBien.get(0).soLan());

        for (int i = 0; i < tuPhoBien.size() - 1; i++) {
            assertTrue(tuPhoBien.get(i).soLan() >= tuPhoBien.get(i + 1).soLan());
        }

        assertNotNull(thongKe.thongKeCau());
        assertEquals(7, thongKe.thongKeCau().soCau());
        assertEquals(146.0 / 7.0, thongKe.thongKeCau().doDaiTrungBinh(), 0.01);
    }

    @Test
    @DisplayName("BoPhanTichVanBan-04: topN = 0 trả về tuPhoBienNhat rỗng nhưng vẫn tính đúng tongSoTu và thongKeCau")
    void kiemTraTopNBangKhong() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        ThongKeTep thongKe = boPhanTich.phanTich(duongDan, 0, false);

        assertNotNull(thongKe);
        assertEquals(145, thongKe.tongSoTu());
        assertTrue(thongKe.tuPhoBienNhat().isEmpty());
        assertEquals(7, thongKe.thongKeCau().soCau());
    }

    @Test
    @DisplayName("BoPhanTichVanBan-05: topN lớn hơn số từ duy nhất thì trả về toàn bộ từ duy nhất")
    void kiemTraTopNLonHonTongSoTu() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        ThongKeTep thongKe = boPhanTich.phanTich(duongDan, 1000, false);

        assertNotNull(thongKe);
        assertFalse(thongKe.tuPhoBienNhat().isEmpty());
        assertEquals(114, thongKe.tuPhoBienNhat().size());
    }

    @Test
    @DisplayName("BoPhanTichVanBan-06: dungTuDung = true hoạt động an toàn và trả về đủ kết quả")
    void kiemTraCoDungTuDung() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        ThongKeTep thongKe = boPhanTich.phanTich(duongDan, 5, true);
        assertNotNull(thongKe);
        assertEquals(145, thongKe.tongSoTu());
        assertEquals(5, thongKe.tuPhoBienNhat().size());
        assertEquals(7, thongKe.thongKeCau().soCau());
    }

    @Test
    @DisplayName("BoPhanTichVanBan-07: Các phương thức lấy dịch vụ con không được null")
    void kiemTraCacDichVuCon() {
        assertNotNull(boPhanTich.layBoTachTu());
        assertNotNull(boPhanTich.layDichVuTanSuatTu());
        assertNotNull(boPhanTich.layDichVuPhanTichCau());
        assertNotNull(boPhanTich.layDichVuSoSanhTep());
        assertNotNull(boPhanTich.layBoLocTuDung());
        assertNotNull(boPhanTich.layDichVuCapTu());
    }

    @Test
    @DisplayName("BoPhanTichVanBan-08: soSanhTep với đường dẫn null hoặc không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraSoSanhTepDuongDanKhongHopLe() {
        Path tepHopLe = Path.of("data/vanban1_nfc.txt");
        Path khongTonTai = Path.of("khong_ton_tai_123.txt");

        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTich.soSanhTep(null, tepHopLe));
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTich.soSanhTep(tepHopLe, null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTich.soSanhTep(khongTonTai, tepHopLe));
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTich.soSanhTep(tepHopLe, khongTonTai));
    }

    @Test
    @DisplayName("BoPhanTichVanBan-09: Hai tệp giống hệt nội dung (NFC và NFD) -> tỉ lệ tương đồng 1.0 và từ riêng rỗng")
    void kiemTraSoSanhTepGiongHetNfcVaNfd(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        String noiDungGoc = Files.readString(Path.of("data/vanban1_nfc.txt"), StandardCharsets.UTF_8);

        Path tepNfc = thuMucTam.resolve("tep_nfc.txt");
        Files.writeString(tepNfc, Normalizer.normalize(noiDungGoc, Normalizer.Form.NFC), StandardCharsets.UTF_8);

        Path tepNfd = thuMucTam.resolve("tep_nfd.txt");
        Files.writeString(tepNfd, Normalizer.normalize(noiDungGoc, Normalizer.Form.NFD), StandardCharsets.UTF_8);

        KetQuaSoSanh ketQua = boPhanTich.soSanhTep(tepNfc, tepNfd);

        assertNotNull(ketQua);
        assertFalse(ketQua.tuChung().isEmpty());
        assertEquals(114, ketQua.tuChung().size());
        assertTrue(ketQua.tuRiengTep1().isEmpty());
        assertTrue(ketQua.tuRiengTep2().isEmpty());
        assertEquals(1.0, ketQua.tiLeTuongDong(), 0.0001);

        KetQuaSoSanh ketQuaRutGon = boPhanTich.soSanh(tepNfc, tepNfd);
        assertEquals(ketQua.tuChung(), ketQuaRutGon.tuChung());
    }

    @Test
    @DisplayName("BoPhanTichVanBan-10: So sánh hai tệp thực tế data/vanban1_nfc.txt và data/vanban2_nfd.txt -> từ chung chính xác")
    void kiemTraSoSanhHaiTepThucTe() throws NgoaiLeXuLyTep {
        Path tep1 = Path.of("data/vanban1_nfc.txt");
        Path tep2 = Path.of("data/vanban2_nfd.txt");

        KetQuaSoSanh ketQua = boPhanTich.soSanhTep(tep1, tep2);

        assertNotNull(ketQua);
        assertFalse(ketQua.tuChung().isEmpty());
        assertTrue(ketQua.tuChung().contains("đại"));
        assertTrue(ketQua.tuChung().contains("học"));
        assertTrue(ketQua.tuChung().contains("đà"));
        assertTrue(ketQua.tuChung().contains("nẵng"));
        assertTrue(ketQua.tuChung().contains("kỹ"));
        assertTrue(ketQua.tuChung().contains("sư"));
        assertTrue(ketQua.tuChung().contains("công"));
        assertTrue(ketQua.tuChung().contains("nghệ"));
        assertTrue(ketQua.tuChung().contains("covid-19"));
        assertTrue(ketQua.tuChung().contains("ajp201"));

        assertTrue(ketQua.tiLeTuongDong() > 0.15 && ketQua.tiLeTuongDong() < 1.0);
    }

    @Test
    @DisplayName("BoPhanTichVanBan-11: Hai tệp hoàn toàn khác nhau -> từ chung rỗng và tỉ lệ tương đồng 0.0")
    void kiemTraSoSanhHaiTepKhacNhauHoanToan(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tep1 = thuMucTam.resolve("tep_dong_vat.txt");
        Path tep2 = thuMucTam.resolve("tep_xe_co.txt");

        Files.writeString(tep1, "chó mèo chuột gà vịt cá chim thú", StandardCharsets.UTF_8);
        Files.writeString(tep2, "xe máy ô tô tàu thủy máy bay trực thăng", StandardCharsets.UTF_8);

        KetQuaSoSanh ketQua = boPhanTich.soSanhTep(tep1, tep2);

        assertNotNull(ketQua);
        assertTrue(ketQua.tuChung().isEmpty());
        assertEquals(8, ketQua.tuRiengTep1().size());
        assertEquals(9, ketQua.tuRiengTep2().size());
        assertEquals(0.0, ketQua.tiLeTuongDong(), 0.0001);
    }

    @Test
    @DisplayName("BoPhanTichVanBan-12: Tệp rỗng so sánh với tệp khác -> không bị chia cho 0 hay NaN")
    void kiemTraSoSanhTepRong(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepRong1 = thuMucTam.resolve("rong1.txt");
        Path tepRong2 = thuMucTam.resolve("rong2.txt");
        Files.createFile(tepRong1);
        Files.createFile(tepRong2);

        KetQuaSoSanh caHaiRong = boPhanTich.soSanhTep(tepRong1, tepRong2);
        assertNotNull(caHaiRong);
        assertTrue(caHaiRong.tuChung().isEmpty());
        assertEquals(0.0, caHaiRong.tiLeTuongDong(), 0.0001);
        assertFalse(Double.isNaN(caHaiRong.tiLeTuongDong()));

        Path tepCoNoiDung = thuMucTam.resolve("co_noi_dung.txt");
        Files.writeString(tepCoNoiDung, "kiến trúc công trình", StandardCharsets.UTF_8);

        KetQuaSoSanh motRong = boPhanTich.soSanhTep(tepRong1, tepCoNoiDung);
        assertNotNull(motRong);
        assertTrue(motRong.tuChung().isEmpty());
        assertEquals(0.0, motRong.tiLeTuongDong(), 0.0001);
        assertFalse(Double.isNaN(motRong.tiLeTuongDong()));
        assertEquals(Set.of("kiến", "trúc", "công", "trình"), motRong.tuRiengTep2());
    }

    public static void main(String[] args) {
        System.out.println("=== CHẠY KIỂM THỬ ĐỘC LẬP TẦNG NGHIỆP VỤ (F03, F04, F05, F06, F11) ===");
        try {
            BoPhanTichVanBan boPhanTich = new BoPhanTichVanBan();
            Path duongDan = Path.of("data/vanban1_nfc.txt");
            if (Files.exists(duongDan)) {
                ThongKeTep thongKe = boPhanTich.phanTich(duongDan, 5, false);
                System.out.println("Tệp phân tích: " + thongKe.tenTep());
                System.out.println("Tổng số từ: " + thongKe.tongSoTu());
                System.out.println("Top 5 từ nhiều nhất: " + thongKe.tuPhoBienNhat());
                System.out.println("Thống kê câu: " + thongKe.thongKeCau());
                System.out.println("=> Phân tích nghiệp vụ thành công 100%!");
            } else {
                System.out.println("Không tìm thấy tệp data/vanban1_nfc.txt");
            }

            Path duongDan2 = Path.of("data/vanban2_nfd.txt");
            if (Files.exists(duongDan) && Files.exists(duongDan2)) {
                System.out.println("\n--- SO SÁNH HAI TỆP (F11) ---");
                KetQuaSoSanh ketQua = boPhanTich.soSanhTep(duongDan, duongDan2);
                System.out.println("Số từ chung: " + ketQua.tuChung().size());
                System.out.println("Số từ riêng tệp 1: " + ketQua.tuRiengTep1().size());
                System.out.println("Số từ riêng tệp 2: " + ketQua.tuRiengTep2().size());
                System.out.printf("Tỉ lệ tương đồng Jaccard: %.2f%%\n", ketQua.phanTramTuongDong());
                System.out.println("=> So sánh F11 thành công 100%!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
