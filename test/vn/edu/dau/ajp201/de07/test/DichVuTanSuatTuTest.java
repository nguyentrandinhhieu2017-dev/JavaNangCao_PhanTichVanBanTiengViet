package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.nghiepvu.BoTachTu;
import vn.edu.dau.ajp201.de07.nghiepvu.DichVuTanSuatTu;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.nio.file.Path;
import java.text.Collator;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class DichVuTanSuatTuTest {

    private DichVuTanSuatTu dichVu;

    @BeforeEach
    void khoiTao() {
        dichVu = new DichVuTanSuatTu();
    }

    @Test
    @DisplayName("F04-01: Luồng từ rỗng hoặc null phải trả về Map rỗng")
    void kiemTraLuongTuNullHoacRong() {
        Map<String, Integer> ketQuaNull = dichVu.demTanSuatTu(null);
        assertNotNull(ketQuaNull);
        assertTrue(ketQuaNull.isEmpty());

        Map<String, Integer> ketQuaRong = dichVu.demTanSuatTu(Stream.empty());
        assertNotNull(ketQuaRong);
        assertTrue(ketQuaRong.isEmpty());
    }

    @Test
    @DisplayName("F04-02: Các từ lặp lại nhiều lần được cộng dồn chính xác tần suất")
    void kiemTraCongDonTanSuat() {
        Stream<String> luongTu = Stream.of(
                "lập", "trình", "java",
                "lập", "trình", "mạng",
                "java", "java"
        );

        Map<String, Integer> bangTanSuat = dichVu.demTanSuatTu(luongTu);

        assertNotNull(bangTanSuat);
        assertEquals(4, bangTanSuat.size());
        assertEquals(3, bangTanSuat.get("java"));
        assertEquals(2, bangTanSuat.get("lập"));
        assertEquals(2, bangTanSuat.get("trình"));
        assertEquals(1, bangTanSuat.get("mạng"));
        assertNull(bangTanSuat.get("python"));
    }

    @Test
    @DisplayName("F04-03: Chuẩn hóa chữ thường và bỏ qua chuỗi rỗng hoặc khoảng trắng")
    void kiemTraChuanHoaChuThuongVaBoQuaRong() {
        Stream<String> luongTu = Stream.of(
                "Java", "JAVA", "java",
                "", "   ", null,
                "  lập-trình  ", "LẬP-TRÌNH"
        );

        Map<String, Integer> bangTanSuat = dichVu.demTanSuatTu(luongTu);

        assertNotNull(bangTanSuat);
        assertEquals(2, bangTanSuat.size());
        assertEquals(3, bangTanSuat.get("java"));
        assertEquals(2, bangTanSuat.get("lập-trình"));
        assertFalse(bangTanSuat.containsKey(""));
        assertFalse(bangTanSuat.containsKey(null));
    }

    @Test
    @DisplayName("F04-04: Chuẩn hóa Unicode NFC/NFD giúp từ cùng nội dung vào cùng một nhóm tần suất")
    void kiemTraChuanHoaUnicodeNfcVaNfd() {
        String tuNfc = "tiếng";
        String tuNfd = Normalizer.normalize(tuNfc, Normalizer.Form.NFD);
        assertNotEquals(tuNfc, tuNfd);

        Stream<String> luongTu = Stream.of(tuNfc, tuNfd, "TIẾNG", "Tiếng");
        Map<String, Integer> bangTanSuat = dichVu.demTanSuatTu(luongTu);

        assertNotNull(bangTanSuat);
        assertEquals(1, bangTanSuat.size());
        assertEquals(4, bangTanSuat.get(tuNfc));
    }

    @Test
    @DisplayName("F04-05: Đếm tần suất từ thực tế kết hợp với BoTachTu đọc tệp data/vanban1_nfc.txt")
    void kiemTraDemTanSuatTuTepThucTe() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        assertTrue(duongDan.toFile().exists());

        BoTachTu boTachTu = new BoTachTu();
        List<String> danhSachTu = boTachTu.tachTuTuTep(duongDan);
        assertNotNull(danhSachTu);
        assertFalse(danhSachTu.isEmpty());

        Map<String, Integer> bangTanSuat = dichVu.demTanSuatTu(danhSachTu.stream());
        assertNotNull(bangTanSuat);
        assertFalse(bangTanSuat.isEmpty());

        int tongTanSuat = bangTanSuat.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(danhSachTu.size(), tongTanSuat);

        assertEquals(3, bangTanSuat.get("công"));
        assertEquals(3, bangTanSuat.get("nghệ"));
        assertEquals(5, bangTanSuat.get("và"));
        assertEquals(2, bangTanSuat.get("sinh"));
        assertEquals(2, bangTanSuat.get("viên"));
        assertEquals(3, bangTanSuat.get("đề"));
        assertEquals(2, bangTanSuat.get("tài"));
        assertEquals(1, bangTanSuat.get("covid-19"));
        assertEquals(1, bangTanSuat.get("4.0"));
        assertEquals(1, bangTanSuat.get("ajp201"));
    }

    @Test
    @DisplayName("F05-01: layTopN với Map tần suất null hoặc rỗng phải trả về danh sách rỗng")
    void kiemTraLayTopNNullHoacRong() {
        List<ThongKeTu> ketQuaNull = dichVu.layTopN(null, 5);
        assertNotNull(ketQuaNull);
        assertTrue(ketQuaNull.isEmpty());

        List<ThongKeTu> ketQuaRong = dichVu.layTopN(Collections.emptyMap(), 5);
        assertNotNull(ketQuaRong);
        assertTrue(ketQuaRong.isEmpty());
    }

    @Test
    @DisplayName("F05-02: layTopN với N <= 0 phải trả về danh sách rỗng")
    void kiemTraLayTopNKhongDuong() {
        Map<String, Integer> bangTanSuat = Map.of("java", 5, "lập", 3, "trình", 2);

        assertTrue(dichVu.layTopN(bangTanSuat, 0).isEmpty());
        assertTrue(dichVu.layTopN(bangTanSuat, -1).isEmpty());
        assertTrue(dichVu.layTopN(bangTanSuat, -100).isEmpty());
    }

    @Test
    @DisplayName("F05-03: layTopN sắp xếp giảm dần theo tần suất và cắt đúng N phần tử")
    void kiemTraLayTopNGiamDan() {
        Map<String, Integer> bangTanSuat = Map.of(
                "mạng", 7,
                "java", 15,
                "lập-trình", 4,
                "học", 1,
                "dữ-liệu", 9
        );

        List<ThongKeTu> top3 = dichVu.layTopN(bangTanSuat, 3);
        assertNotNull(top3);
        assertEquals(3, top3.size());
        assertEquals(new ThongKeTu("java", 15), top3.get(0));
        assertEquals(new ThongKeTu("dữ-liệu", 9), top3.get(1));
        assertEquals(new ThongKeTu("mạng", 7), top3.get(2));
    }

    @Test
    @DisplayName("F05-04: layTopN với N lớn hơn tổng số từ duy nhất thì trả về toàn bộ từ theo thứ tự giảm dần")
    void kiemTraLayTopNLonHonTongSoTu() {
        Map<String, Integer> bangTanSuat = Map.of("nhất", 10, "nhì", 5, "ba", 1);

        List<ThongKeTu> ketQua = dichVu.layTopN(bangTanSuat, 100);
        assertEquals(3, ketQua.size());
        assertEquals("nhất", ketQua.get(0).tu());
        assertEquals(10, ketQua.get(0).soLan());
        assertEquals("nhì", ketQua.get(1).tu());
        assertEquals(5, ketQua.get(1).soLan());
        assertEquals("ba", ketQua.get(2).tu());
        assertEquals(1, ketQua.get(2).soLan());
    }

    @Test
    @DisplayName("F05-05: layTopN khi cùng tần suất thì sắp xếp phụ theo thứ tự bảng chữ cái tiếng Việt A-Z")
    void kiemTraLayTopNCungTanSuat() {
        Map<String, Integer> cungTanSuat = Map.of(
                "đá", 3, "da", 3, "ăn", 3, "an", 3, "cá", 3, "bàn", 3
        );

        List<ThongKeTu> ketQua = dichVu.layTopN(cungTanSuat, 6);
        List<String> kyVong = List.of("an", "ăn", "bàn", "cá", "da", "đá");
        List<String> thucTe = ketQua.stream().map(ThongKeTu::tu).toList();
        assertEquals(kyVong, thucTe);

        Map<String, Integer> honHop = Map.of(
                "học", 10, "nghệ", 5, "công", 5, "sinh", 2, "toán", 2
        );

        List<ThongKeTu> top4 = dichVu.layTopN(honHop, 4);
        assertEquals(4, top4.size());
        assertEquals(new ThongKeTu("học", 10), top4.get(0));
        assertEquals(new ThongKeTu("công", 5), top4.get(1));
        assertEquals(new ThongKeTu("nghệ", 5), top4.get(2));
        assertEquals(new ThongKeTu("sinh", 2), top4.get(3));
    }

    @Test
    @DisplayName("F05-06: sapXepTheoBangChuCai với Map null hoặc rỗng trả về TreeMap rỗng")
    void kiemTraSapXepNullHoacRong() {
        Map<String, Integer> ketQuaNull = dichVu.sapXepTheoBangChuCai(null);
        assertNotNull(ketQuaNull);
        assertTrue(ketQuaNull.isEmpty());
        assertTrue(ketQuaNull instanceof TreeMap);

        Map<String, Integer> ketQuaRong = dichVu.sapXepTheoBangChuCai(Collections.emptyMap());
        assertNotNull(ketQuaRong);
        assertTrue(ketQuaRong.isEmpty());
        assertTrue(ketQuaRong instanceof TreeMap);
    }

    @Test
    @DisplayName("F05-07: sapXepTheoBangChuCai trả về TreeMap sắp xếp khóa theo bảng chữ cái tiếng Việt A-Z chuẩn")
    void kiemTraSapXepTiengViet() {
        Map<String, Integer> bangTanSuat = Map.of(
                "đá", 2, "da", 4, "ăn", 1, "an", 5, "cá", 3, "bàn", 6
        );

        Map<String, Integer> daSapXep = dichVu.sapXepTheoBangChuCai(bangTanSuat);
        assertTrue(daSapXep instanceof TreeMap);
        assertEquals(6, daSapXep.size());

        List<String> thuTuThucTe = new ArrayList<>(daSapXep.keySet());
        List<String> thuTuKyVong = List.of("an", "ăn", "bàn", "cá", "da", "đá");
        assertEquals(thuTuKyVong, thuTuThucTe);

        assertEquals(5, daSapXep.get("an"));
        assertEquals(1, daSapXep.get("ăn"));
        assertEquals(6, daSapXep.get("bàn"));
        assertEquals(3, daSapXep.get("cá"));
        assertEquals(4, daSapXep.get("da"));
        assertEquals(2, daSapXep.get("đá"));
    }

    @Test
    @DisplayName("F05-08: Kiểm thử tích hợp F05 với dữ liệu thực tế từ tệp data/vanban1_nfc.txt")
    void kiemTraTichHopF05() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        assertTrue(duongDan.toFile().exists());

        BoTachTu boTachTu = new BoTachTu();
        List<String> danhSachTu = boTachTu.tachTuTuTep(duongDan);
        Map<String, Integer> bangTanSuat = dichVu.demTanSuatTu(danhSachTu.stream());

        List<ThongKeTu> top5 = dichVu.layTopN(bangTanSuat, 5);
        assertEquals(5, top5.size());
        assertEquals("và", top5.get(0).tu());
        assertEquals(5, top5.get(0).soLan());
        assertEquals("công", top5.get(1).tu());
        assertEquals(3, top5.get(1).soLan());
        assertEquals("đại", top5.get(2).tu());
        assertEquals(3, top5.get(2).soLan());
        assertEquals("đề", top5.get(3).tu());
        assertEquals(3, top5.get(3).soLan());
        assertEquals("học", top5.get(4).tu());
        assertEquals(3, top5.get(4).soLan());

        Map<String, Integer> daSapXep = dichVu.sapXepTheoBangChuCai(bangTanSuat);
        assertTrue(daSapXep instanceof TreeMap);
        assertEquals(bangTanSuat.size(), daSapXep.size());

        Collator boSoSanhViet = Collator.getInstance(Locale.of("vi", "VN"));
        List<String> danhSachKhoa = new ArrayList<>(daSapXep.keySet());
        for (int i = 0; i < danhSachKhoa.size() - 1; i++) {
            assertTrue(boSoSanhViet.compare(danhSachKhoa.get(i), danhSachKhoa.get(i + 1)) <= 0);
        }
    }
}
