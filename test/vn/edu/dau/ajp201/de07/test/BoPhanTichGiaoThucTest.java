package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.mang.BoPhanTichGiaoThuc;
import vn.edu.dau.ajp201.de07.model.LenhMayKhach;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeLenhKhongHopLe;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class BoPhanTichGiaoThucTest {

    private BoPhanTichGiaoThuc boPhanTichGiaoThuc;
    private BoPhanTichVanBan boPhanTichVanBan;

    @BeforeEach
    void khoiTao() {
        boPhanTichGiaoThuc = new BoPhanTichGiaoThuc();
        boPhanTichVanBan = new BoPhanTichVanBan();
    }

    @Test
    @DisplayName("F14-01: tuChuoi với chuỗi null, rỗng hoặc chỉ khoảng trắng phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraTuChuoiNullHoacRong() {
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> LenhMayKhach.tuChuoi(null));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> LenhMayKhach.tuChuoi(""));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> LenhMayKhach.tuChuoi("   "));
    }

    @Test
    @DisplayName("F14-02: tuChuoi với tên lệnh không hợp lệ phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraTuChuoiLenhLa() {
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> LenhMayKhach.tuChuoi("XOA_FILE"));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> LenhMayKhach.tuChuoi("HELLO"));
    }

    @Test
    @DisplayName("F14-03: tuChuoi nhận diện đúng enum chuẩn xác và không phân biệt chữ hoa/thường")
    void kiemTraTuChuoiHopLe() throws NgoaiLeLenhKhongHopLe {
        assertEquals(LenhMayKhach.PHAN_TICH, LenhMayKhach.tuChuoi("PHAN_TICH"));
        assertEquals(LenhMayKhach.PHAN_TICH, LenhMayKhach.tuChuoi("phan_tich"));
        assertEquals(LenhMayKhach.PHAN_TICH, LenhMayKhach.tuChuoi("  Phan_Tich  "));

        assertEquals(LenhMayKhach.SO_SANH, LenhMayKhach.tuChuoi("SO_SANH"));
        assertEquals(LenhMayKhach.SO_SANH, LenhMayKhach.tuChuoi("so_sanh"));
        assertEquals(LenhMayKhach.SO_SANH, LenhMayKhach.tuChuoi("So_Sanh"));

        assertEquals(LenhMayKhach.BENCHMARK, LenhMayKhach.tuChuoi("BENCHMARK"));
        assertEquals(LenhMayKhach.BENCHMARK, LenhMayKhach.tuChuoi("benchmark"));
        assertEquals(LenhMayKhach.BENCHMARK, LenhMayKhach.tuChuoi("BenchMark"));

        assertEquals(LenhMayKhach.THOAT, LenhMayKhach.tuChuoi("THOAT"));
        assertEquals(LenhMayKhach.THOAT, LenhMayKhach.tuChuoi("thoat"));
        assertEquals(LenhMayKhach.THOAT, LenhMayKhach.tuChuoi("Thoat"));
    }

    @Test
    @DisplayName("F14-04: xuLyLenh với lệnh null, rỗng hoặc khoảng trắng phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraXuLyLenhNullHoacRong() {
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh(null, boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("", boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("   ", boPhanTichVanBan, null));
    }

    @Test
    @DisplayName("F14-05: xuLyLenh với lệnh không xác định phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraXuLyLenhKhongXacDinh() {
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("XOA_FILE abc", boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("DOWLOAD file.txt", boPhanTichVanBan, null));
    }

    @Test
    @DisplayName("F14-06: xuLyLenh PHAN_TICH thiếu đường dẫn tệp phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraPhanTichThieuDuongDan() {
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("PHAN_TICH", boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("  phan_tich   ", boPhanTichVanBan, null));
    }

    @Test
    @DisplayName("F14-07: xuLyLenh PHAN_TICH có topN không phải số nguyên dương (> 0) phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraPhanTichTopNKhongHopLe() {
        assertThrows(NgoaiLeLenhKhongHopLe.class,
                () -> boPhanTichGiaoThuc.xuLyLenh("PHAN_TICH data/vanban1_nfc.txt abc", boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class,
                () -> boPhanTichGiaoThuc.xuLyLenh("PHAN_TICH data/vanban1_nfc.txt 0", boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class,
                () -> boPhanTichGiaoThuc.xuLyLenh("PHAN_TICH data/vanban1_nfc.txt -5", boPhanTichVanBan, null));
    }

    @Test
    @DisplayName("F14-08: xuLyLenh PHAN_TICH đầy đủ tham số gọi BoPhanTichVanBan và định dạng bảng kết quả rõ ràng")
    void kiemTraPhanTichCoTopN() throws NgoaiLeLenhKhongHopLe {
        String lenh = "PHAN_TICH data/vanban1_nfc.txt 5";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, null);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("vanban1_nfc.txt"));
        assertTrue(phanHoi.contains("145"));
        assertTrue(phanHoi.contains("BẢNG THỐNG KÊ") || phanHoi.contains("THỐNG KÊ"));
    }

    @Test
    @DisplayName("F14-09: xuLyLenh PHAN_TICH không truyền topN thì mặc định topN = 10")
    void kiemTraPhanTichTopNMacDinh() throws NgoaiLeLenhKhongHopLe {
        String lenh = "PHAN_TICH data/vanban1_nfc.txt";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, null);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("vanban1_nfc.txt"));
        assertTrue(phanHoi.contains("145"));
    }

    @Test
    @DisplayName("F14-10: xuLyLenh PHAN_TICH hỗ trợ đường dẫn có khoảng trắng được bọc dấu ngoặc kép")
    void kiemTraPhanTichDuongDanNgoacKep(@TempDir Path thuMucTam) throws IOException, NgoaiLeLenhKhongHopLe {
        Path tepCoKhoangTrang = thuMucTam.resolve("tep mau van ban.txt");
        Files.writeString(tepCoKhoangTrang, "Đây là văn bản thử nghiệm có khoảng trắng trong tên tệp.", StandardCharsets.UTF_8);

        String lenh = "PHAN_TICH \"" + tepCoKhoangTrang.toAbsolutePath() + "\" 5";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, null);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("tep mau van ban.txt"));
        assertTrue(phanHoi.contains("BẢNG THỐNG KÊ") || phanHoi.contains("THỐNG KÊ"));
    }

    @Test
    @DisplayName("F14-11: xuLyLenh PHAN_TICH hỗ trợ đường dẫn có khoảng trắng không bọc ngoặc kép")
    void kiemTraPhanTichDuongDanKhongNgoacKep(@TempDir Path thuMucTam) throws IOException, NgoaiLeLenhKhongHopLe {
        Path tepCoKhoangTrang = thuMucTam.resolve("tep thu hai.txt");
        Files.writeString(tepCoKhoangTrang, "Một hai ba bốn năm sáu.", StandardCharsets.UTF_8);

        String lenhCoTopN = "PHAN_TICH " + tepCoKhoangTrang.toAbsolutePath() + " 3";
        String phanHoi1 = boPhanTichGiaoThuc.xuLyLenh(lenhCoTopN, boPhanTichVanBan, null);
        assertNotNull(phanHoi1);
        assertTrue(phanHoi1.contains("tep thu hai.txt"));

        String lenhKhongTopN = "PHAN_TICH " + tepCoKhoangTrang.toAbsolutePath();
        String phanHoi2 = boPhanTichGiaoThuc.xuLyLenh(lenhKhongTopN, boPhanTichVanBan, null);
        assertNotNull(phanHoi2);
        assertTrue(phanHoi2.contains("tep thu hai.txt"));
    }

    @Test
    @DisplayName("F14-12: xuLyLenh PHAN_TICH với tệp không tồn tại trả về thông báo lỗi rõ ràng")
    void kiemTraPhanTichTepKhongTonTai() throws NgoaiLeLenhKhongHopLe {
        String lenh = "PHAN_TICH khong_ton_tai_9999.txt 5";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, null);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("LỖI") || phanHoi.contains("không tồn tại"));
    }

    @Test
    @DisplayName("F14-13: xuLyLenh THOAT trả về tín hiệu ngắt kết nối chuẩn xác")
    void kiemTraLenhThoat() throws NgoaiLeLenhKhongHopLe {
        String phanHoiHoa = boPhanTichGiaoThuc.xuLyLenh("THOAT", boPhanTichVanBan, null);
        assertNotNull(phanHoiHoa);
        assertTrue(phanHoiHoa.contains(BoPhanTichGiaoThuc.TIN_HIEU_NGAT_KET_NOI) || phanHoiHoa.contains("TAM_BIET"));

        String phanHoiThuong = boPhanTichGiaoThuc.xuLyLenh("thoat", boPhanTichVanBan, null);
        assertNotNull(phanHoiThuong);
        assertTrue(phanHoiThuong.contains(BoPhanTichGiaoThuc.TIN_HIEU_NGAT_KET_NOI) || phanHoiThuong.contains("TAM_BIET"));
    }

    @Test
    @DisplayName("F14-14a: xuLyLenh SO_SANH thiếu tham số (0 hoặc 1 đường dẫn) phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraSoSanhThieuThamSo() {
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("SO_SANH", boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("  so_sanh  ", boPhanTichVanBan, null));
        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("SO_SANH file1.txt", boPhanTichVanBan, null));
    }

    @Test
    @DisplayName("F14-14b: xuLyLenh SO_SANH với tệp không tồn tại trả về thông báo lỗi rõ ràng")
    void kiemTraSoSanhTepKhongTonTai() throws NgoaiLeLenhKhongHopLe {
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh("SO_SANH file_khong_ton_tai_1.txt file_khong_ton_tai_2.txt", boPhanTichVanBan, null);
        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("[LỖI]") || phanHoi.contains("không tồn tại"));
    }

    @Test
    @DisplayName("F14-14c: xuLyLenh SO_SANH với hai tệp hợp lệ trả về bảng so sánh chi tiết")
    void kiemTraSoSanhHopLe() throws NgoaiLeLenhKhongHopLe {
        String lenh = "SO_SANH data/vanban1_nfc.txt data/vanban2_nfd.txt";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, null);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("SO SÁNH") || phanHoi.contains("BẢNG SO SÁNH"));
        assertTrue(phanHoi.contains("vanban1_nfc.txt"));
        assertTrue(phanHoi.contains("vanban2_nfd.txt"));
        assertTrue(phanHoi.contains("chung") || phanHoi.contains("Chung"));
        assertTrue(phanHoi.contains("riêng") || phanHoi.contains("Riêng"));
        assertTrue(phanHoi.contains("tương đồng") || phanHoi.contains("Tương đồng") || phanHoi.contains("Jaccard"));
    }

    @Test
    @DisplayName("F14-14d: xuLyLenh SO_SANH hỗ trợ đường dẫn có khoảng trắng được bọc trong dấu ngoặc kép")
    void kiemTraSoSanhDuongDanCoKhoangTrang(@TempDir Path thuMucTam) throws IOException, NgoaiLeLenhKhongHopLe {
        Path tep1 = thuMucTam.resolve("tep mau mot.txt");
        Path tep2 = thuMucTam.resolve("tep mau hai.txt");

        Files.writeString(tep1, "Lập trình Java nâng cao kiến trúc hệ thống.", StandardCharsets.UTF_8);
        Files.writeString(tep2, "Lập trình hệ thống đa luồng mạng TCP.", StandardCharsets.UTF_8);

        String lenh = String.format("SO_SANH \"%s\" \"%s\"", tep1.toAbsolutePath(), tep2.toAbsolutePath());
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, null);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("tep mau mot.txt"));
        assertTrue(phanHoi.contains("tep mau hai.txt"));
        assertTrue(phanHoi.contains("SO SÁNH") || phanHoi.contains("BẢNG SO SÁNH"));
    }

    @Test
    @DisplayName("F14-15: xuLyLenh BENCHMARK nhận diện đúng LenhMayKhach.BENCHMARK và trả về kết quả đo hiệu năng")
    void kiemTraLenhBenchmark() throws NgoaiLeLenhKhongHopLe {
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh("BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt", boPhanTichVanBan, null);
        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("BENCHMARK") || phanHoi.contains("HIỆU NĂNG"));

        assertThrows(NgoaiLeLenhKhongHopLe.class, () -> boPhanTichGiaoThuc.xuLyLenh("benchmark", boPhanTichVanBan, null));
    }
}
