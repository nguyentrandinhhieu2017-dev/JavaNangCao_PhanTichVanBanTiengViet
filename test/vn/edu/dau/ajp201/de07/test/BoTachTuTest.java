package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.nghiepvu.BoTachTu;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class BoTachTuTest {

    private BoTachTu boTachTu;

    @BeforeEach
    void khoiTao() {
        boTachTu = new BoTachTu();
    }

    @Test
    @DisplayName("F03-01: Đường dẫn rỗng hoặc tệp không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraDuongDanKhongHopLe() {
        assertThrows(NgoaiLeXuLyTep.class, () -> boTachTu.tachTuTuTep((Path) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boTachTu.tachTuTuTep((String) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boTachTu.tachTuTuTep(""));
        assertThrows(NgoaiLeXuLyTep.class, () -> boTachTu.tachTuTuTep("   "));
        assertThrows(NgoaiLeXuLyTep.class, () -> boTachTu.tachTuTuTep(Path.of("")));

        Path khongTonTai = Path.of("data/file_khong_ton_tai_123456.txt");
        assertThrows(NgoaiLeXuLyTep.class, () -> boTachTu.tachTuTuTep(khongTonTai));
    }

    @Test
    @DisplayName("F03-02: Tệp rỗng hoặc chỉ chứa khoảng trắng/dấu câu trả về danh sách rỗng")
    void kiemTraTepRongHoacChiDauCau(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepRong = thuMucTam.resolve("rong.txt");
        Files.createFile(tepRong);
        List<String> tuRong = boTachTu.tachTuTuTep(tepRong);
        assertNotNull(tuRong);
        assertTrue(tuRong.isEmpty());

        Path tepKhoangTrang = thuMucTam.resolve("khoangtrang.txt");
        Files.writeString(tepKhoangTrang, "   \n\t  \r\n   ", StandardCharsets.UTF_8);
        List<String> tuKhoangTrang = boTachTu.tachTuTuTep(tepKhoangTrang);
        assertNotNull(tuKhoangTrang);
        assertTrue(tuKhoangTrang.isEmpty());

        Path tepDauCau = thuMucTam.resolve("daucau.txt");
        Files.writeString(tepDauCau, "!@#$,.? -- ;: () ... «» [] {}", StandardCharsets.UTF_8);
        List<String> tuDauCau = boTachTu.tachTuTuTep(tepDauCau);
        assertNotNull(tuDauCau);
        assertTrue(tuDauCau.isEmpty());
    }

    @Test
    @DisplayName("F03-03: Chuẩn hóa Unicode tiếng Việt NFC và NFD cho ra các từ giống hệt nhau")
    void kiemTraChuanHoaNfcVaNfd(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path duongDanNfc = Path.of("data/vanban1_nfc.txt");
        Path duongDanNfd = Path.of("data/vanban2_nfd.txt");

        assertTrue(Files.exists(duongDanNfc));
        assertTrue(Files.exists(duongDanNfd));

        List<String> tu1 = boTachTu.tachTuTuTep(duongDanNfc);
        List<String> tu2 = boTachTu.tachTuTuTep(duongDanNfd);

        assertFalse(tu1.isEmpty());
        assertFalse(tu2.isEmpty());

        for (String tu : tu1) {
            assertTrue(Normalizer.isNormalized(tu, Normalizer.Form.NFC));
        }
        for (String tu : tu2) {
            assertTrue(Normalizer.isNormalized(tu, Normalizer.Form.NFC));
        }

        String vanBanNfc = "Đại học Kiến trúc Đà Nẵng đào tạo kỹ sư công nghệ thông tin chất lượng cao.";
        String vanBanNfd = Normalizer.normalize(vanBanNfc, Normalizer.Form.NFD);
        assertNotEquals(vanBanNfc, vanBanNfd);

        Path tepNfc = thuMucTam.resolve("mau_nfc.txt");
        Path tepNfd = thuMucTam.resolve("mau_nfd.txt");
        Files.writeString(tepNfc, vanBanNfc, StandardCharsets.UTF_8);
        Files.writeString(tepNfd, vanBanNfd, StandardCharsets.UTF_8);

        assertEquals(boTachTu.tachTuTuTep(tepNfc), boTachTu.tachTuTuTep(tepNfd));

        Set<String> tap1 = Set.copyOf(tu1);
        Set<String> tap2 = Set.copyOf(tu2);
        assertTrue(tap1.contains("tiếng") && tap2.contains("tiếng"));
        assertTrue(tap1.contains("việt") && tap2.contains("việt"));
        assertTrue(tap1.contains("đại") && tap2.contains("đại"));
        assertTrue(tap1.contains("học") && tap2.contains("học"));
    }

    @Test
    @DisplayName("F03-04: Từ chứa chữ số và dấu gạch nối (COVID-19, 4.0, AI-driven) được giữ nguyên vẹn")
    void kiemTraGiuNguyenTuCoSoVaGachNoi(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepMau = thuMucTam.resolve("tu_dac_biet.txt");
        String noiDung = "Trong thời kỳ COVID-19 và cách mạng 4.0, các ứng dụng AI-driven và AJP201 phát triển rất nhanh.";
        Files.writeString(tepMau, noiDung, StandardCharsets.UTF_8);

        List<String> danhSachTu = boTachTu.tachTuTuTep(tepMau);

        assertTrue(danhSachTu.contains("covid-19"));
        assertTrue(danhSachTu.contains("4.0"));
        assertTrue(danhSachTu.contains("ai-driven"));
        assertTrue(danhSachTu.contains("ajp201"));
    }

    @Test
    @DisplayName("F03-05: Dòng cuối cùng của tệp không có ký tự xuống dòng vẫn đọc đủ từ")
    void kiemTraDongCuoiKhongXuongDong(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tep = thuMucTam.resolve("khong_xuong_dong.txt");
        String noiDung = "Dòng thứ nhất có xuống dòng\nDòng cuối cùng không có xuống dòng";
        Files.writeString(tep, noiDung, StandardCharsets.UTF_8);

        List<String> danhSachTu = boTachTu.tachTuTuTep(tep);

        List<String> tuDongCuoi = List.of("dòng", "cuối", "cùng", "không", "có", "xuống", "dòng");
        for (String tu : tuDongCuoi) {
            assertTrue(danhSachTu.contains(tu));
        }
        assertEquals(13, danhSachTu.size());
    }

    @Test
    @DisplayName("F03-06: chuanHoaUnicode chuẩn hóa đúng ký tự rỗng, null và NFD sang NFC")
    void kiemTraChuanHoaUnicode() {
        assertEquals("", boTachTu.chuanHoaUnicode(null));
        assertEquals("", boTachTu.chuanHoaUnicode(""));
        assertEquals("", boTachTu.chuanHoaUnicode("   "));

        String nfc = "Tiếng Việt";
        String nfd = Normalizer.normalize(nfc, Normalizer.Form.NFD);
        assertEquals(nfc, boTachTu.chuanHoaUnicode(nfd));
        assertTrue(Normalizer.isNormalized(boTachTu.chuanHoaUnicode(nfd), Normalizer.Form.NFC));
    }

    @Test
    @DisplayName("F03-07: tachTu tách dòng đơn thành luồng các từ chữ thường")
    void kiemTraTachTuDongDon() {
        List<String> danhSachTu = boTachTu.tachTu("Đại dịch COVID-19! Kỷ nguyên số 4.0.").toList();
        assertEquals(List.of("đại", "dịch", "covid-19", "kỷ", "nguyên", "số", "4.0"), danhSachTu);
    }
}
