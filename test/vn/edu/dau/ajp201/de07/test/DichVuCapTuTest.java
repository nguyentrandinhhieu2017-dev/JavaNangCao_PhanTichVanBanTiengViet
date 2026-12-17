package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.ThongKeCapTu;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.nghiepvu.DichVuCapTu;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DichVuCapTuTest {

    private DichVuCapTu dichVu;
    private BoPhanTichVanBan boPhanTich;

    @BeforeEach
    void khoiTao() {
        dichVu = new DichVuCapTu();
        boPhanTich = new BoPhanTichVanBan();
    }

    @Test
    @DisplayName("F16-01: Danh sách từ null hoặc rỗng trả về Map rỗng và layTopCapTu trả về List rỗng")
    void kiemTraTrichXuatCapTuNullHoacRong() {
        Map<String, Integer> ketQuaNull = dichVu.trichXuatCapTu(null);
        assertNotNull(ketQuaNull);
        assertTrue(ketQuaNull.isEmpty());
        assertTrue(dichVu.layTopCapTu(5).isEmpty());

        Map<String, Integer> ketQuaRong = dichVu.trichXuatCapTu(List.of());
        assertNotNull(ketQuaRong);
        assertTrue(ketQuaRong.isEmpty());
    }

    @Test
    @DisplayName("F16-02: Danh sách chỉ có 1 từ không đủ tạo cặp từ, trả về Map rỗng")
    void kiemTraTrichXuatCapTuMotTu() {
        Map<String, Integer> ketQua = dichVu.trichXuatCapTu(List.of("xin_chào"));
        assertNotNull(ketQua);
        assertTrue(ketQua.isEmpty());
        assertTrue(dichVu.layTopCapTu(10).isEmpty());
    }

    @Test
    @DisplayName("F16-03: Trích xuất và cộng dồn chính xác tần suất các cặp từ liền nhau")
    void kiemTraTrichXuatCapTuBinhThuong() {
        List<String> danhSachTu = List.of(
                "học", "lập", "trình", "java", "nâng", "cao",
                "học", "lập", "trình"
        );
        Map<String, Integer> tanSuat = dichVu.trichXuatCapTu(danhSachTu);

        assertEquals(2, tanSuat.get("học lập"));
        assertEquals(2, tanSuat.get("lập trình"));
        assertEquals(1, tanSuat.get("trình java"));
        assertEquals(1, tanSuat.get("java nâng"));
        assertEquals(1, tanSuat.get("nâng cao"));
        assertEquals(1, tanSuat.get("cao học"));
    }

    @Test
    @DisplayName("F16-04: Chuẩn hóa chữ thường và Unicode NFC/NFD vào cùng một nhóm cặp từ")
    void kiemTraChuanHoaUnicodeVaChuThuong() {
        String tiengNFC = "tiếng";
        String vietNFD = Normalizer.normalize("việt", Normalizer.Form.NFD);
        String tiengHoa = "TIẾNG";
        String vietHoa = "VIỆT";

        List<String> danhSachTu = List.of(tiengNFC, vietNFD, tiengHoa, vietHoa);
        Map<String, Integer> tanSuat = dichVu.trichXuatCapTu(danhSachTu);

        assertEquals(2, tanSuat.get("tiếng việt"));
    }

    @Test
    @DisplayName("F16-05: layTopCapTu với n <= 0 trả về danh sách rỗng")
    void kiemTraLayTopCapTuNKhongHopLe() {
        Map<String, Integer> tanSuat = Map.of("trí tuệ", 5, "nhân tạo", 3);
        assertTrue(dichVu.layTopCapTu(tanSuat, 0).isEmpty());
        assertTrue(dichVu.layTopCapTu(tanSuat, -1).isEmpty());
    }

    @Test
    @DisplayName("F16-06: layTopCapTu với n lớn hơn số cặp từ duy nhất trả về toàn bộ theo thứ tự giảm dần")
    void kiemTraLayTopCapTuNLonHonKichThuoc() {
        Map<String, Integer> tanSuat = Map.of(
                "ngôn ngữ", 10,
                "lập trình", 25,
                "công nghệ", 15
        );
        List<ThongKeCapTu> ketQuaTop = dichVu.layTopCapTu(tanSuat, 100);

        assertEquals(3, ketQuaTop.size());
        assertEquals("lập trình", ketQuaTop.get(0).capTu());
        assertEquals(25, ketQuaTop.get(0).soLan());
        assertEquals("công nghệ", ketQuaTop.get(1).capTu());
        assertEquals(15, ketQuaTop.get(1).soLan());
        assertEquals("ngôn ngữ", ketQuaTop.get(2).capTu());
        assertEquals(10, ketQuaTop.get(2).soLan());
    }

    @Test
    @DisplayName("F16-07: layTopCapTu sắp xếp phụ theo bảng chữ cái tiếng Việt khi cùng tần suất")
    void kiemTraLayTopCapTuCungTanSuat() {
        Map<String, Integer> tanSuat = Map.of(
                "văn bản", 5,
                "an toàn", 5,
                "dữ liệu", 5,
                "bảo mật", 5
        );
        List<ThongKeCapTu> ketQuaTop = dichVu.layTopCapTu(tanSuat, 4);

        assertEquals(4, ketQuaTop.size());
        assertEquals("an toàn", ketQuaTop.get(0).capTu());
        assertEquals("bảo mật", ketQuaTop.get(1).capTu());
        assertEquals("dữ liệu", ketQuaTop.get(2).capTu());
        assertEquals("văn bản", ketQuaTop.get(3).capTu());
    }

    @Test
    @DisplayName("F16-08: Tích hợp BoPhanTichVanBan.phanTichCapTu trích xuất top cặp từ từ tệp văn bản mẫu")
    void kiemTraTichHopPhanTichCapTu() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        List<ThongKeCapTu> top5 = boPhanTich.phanTichCapTu(duongDan, 5);

        assertNotNull(top5);
        assertFalse(top5.isEmpty());
        assertTrue(top5.size() <= 5);

        for (int i = 0; i < top5.size() - 1; i++) {
            assertTrue(top5.get(i).soLan() >= top5.get(i + 1).soLan(),
                    "Danh sách cặp từ phải được sắp xếp theo tần suất giảm dần");
        }

        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTich.phanTichCapTu(Path.of("khong_ton_tai.txt"), 5));
    }
}
