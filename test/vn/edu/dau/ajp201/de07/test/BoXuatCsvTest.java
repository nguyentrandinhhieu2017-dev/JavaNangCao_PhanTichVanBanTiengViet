package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.luutru.BoXuatCsv;
import vn.edu.dau.ajp201.de07.model.ThongKeCau;
import vn.edu.dau.ajp201.de07.model.ThongKeTep;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BoXuatCsvTest {

    private BoXuatCsv boXuatCsv;

    @BeforeEach
    void khoiTao() {
        boXuatCsv = new BoXuatCsv();
    }

    @Test
    @DisplayName("F12-01: Đường dẫn null hoặc rỗng phải ném NgoaiLeXuLyTep")
    void kiemTraXuatDuongDanKhongHopLe(@TempDir Path thuMucTam) {
        ThongKeTep thongKeMau = new ThongKeTep("test.txt", 10,
                List.of(new ThongKeTu("tiếng", 6), new ThongKeTu("việt", 4)),
                new ThongKeCau(2, 5.0));

        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTep(thongKeMau, (Path) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTep(thongKeMau, (String) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatRaTep(thongKeMau, (Path) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatRaTep(thongKeMau, (String) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTu(thongKeMau.tuPhoBienNhat(), (Path) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTu(thongKeMau.tuPhoBienNhat(), (String) null));

        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTep(thongKeMau, Path.of("")));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatRaTep(thongKeMau, Path.of("")));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTu(thongKeMau.tuPhoBienNhat(), Path.of("")));

        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTep(thongKeMau, ""));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatRaTep(thongKeMau, "   "));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTu(thongKeMau.tuPhoBienNhat(), ""));

        Path duongDanHopLe = thuMucTam.resolve("out.csv");
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTep(null, duongDanHopLe));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatRaTep(null, duongDanHopLe));
        assertThrows(NgoaiLeXuLyTep.class, () -> boXuatCsv.xuatThongKeTu(null, duongDanHopLe));
    }

    @Test
    @DisplayName("F12-02: Xuất ThongKeTep ra CSV có UTF-8 BOM, đầy đủ tiêu đề và dữ liệu từ phổ biến")
    void kiemTraXuatThongKeTepHopLe(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepCsv = thuMucTam.resolve("baocao.csv");
        List<ThongKeTu> danhSachTu = List.of(
                new ThongKeTu("tiếng việt", 15),
                new ThongKeTu("lập trình", 12),
                new ThongKeTu("mạng máy tính", 9)
        );
        ThongKeTep thongKe = new ThongKeTep("vanban1_nfc.txt", 36, danhSachTu, new ThongKeCau(3, 12.0));

        boXuatCsv.xuatThongKeTep(thongKe, tepCsv);

        assertTrue(Files.exists(tepCsv), "Tệp CSV phải được tạo ra sau khi xuất");
        assertTrue(Files.size(tepCsv) > 0, "Tệp CSV không được có dung lượng 0 byte");

        byte[] mangByte = Files.readAllBytes(tepCsv);
        assertTrue(mangByte.length >= 3, "Tệp phải có ít nhất 3 byte");
        assertEquals((byte) 0xEF, mangByte[0]);
        assertEquals((byte) 0xBB, mangByte[1]);
        assertEquals((byte) 0xBF, mangByte[2]);

        String noiDung = Files.readString(tepCsv, StandardCharsets.UTF_8);
        if (noiDung.startsWith("\uFEFF")) {
            noiDung = noiDung.substring(1);
        }

        List<String> danhSachDong = noiDung.lines().filter(dong -> !dong.trim().isEmpty()).toList();
        assertFalse(danhSachDong.isEmpty(), "Tệp CSV phải có nội dung dòng");

        String tieuDe = danhSachDong.getFirst();
        assertTrue(tieuDe.contains("STT") && tieuDe.contains("Từ") && (tieuDe.contains("Số lần") || tieuDe.contains("Tần suất")));

        assertEquals(4, danhSachDong.size());
        assertTrue(danhSachDong.get(1).contains("1") && danhSachDong.get(1).contains("tiếng việt") && danhSachDong.get(1).contains("15"));
        assertTrue(danhSachDong.get(2).contains("2") && danhSachDong.get(2).contains("lập trình") && danhSachDong.get(2).contains("12"));
        assertTrue(danhSachDong.get(3).contains("3") && danhSachDong.get(3).contains("mạng máy tính") && danhSachDong.get(3).contains("9"));
    }

    @Test
    @DisplayName("F12-03: xuatRaTep hoạt động tương đương xuatThongKeTep")
    void kiemTraXuatRaTep(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepCsv = thuMucTam.resolve("xuat_ra_tep.csv");
        List<ThongKeTu> danhSachTu = List.of(
                new ThongKeTu("máy chủ", 5),
                new ThongKeTu("máy khách", 3)
        );
        ThongKeTep thongKe = new ThongKeTep("server_log.txt", 8, danhSachTu, new ThongKeCau(1, 8.0));

        boXuatCsv.xuatRaTep(thongKe, tepCsv);

        assertTrue(Files.exists(tepCsv));
        byte[] mangByte = Files.readAllBytes(tepCsv);
        assertEquals((byte) 0xEF, mangByte[0]);
        assertEquals((byte) 0xBB, mangByte[1]);
        assertEquals((byte) 0xBF, mangByte[2]);

        String noiDung = Files.readString(tepCsv, StandardCharsets.UTF_8);
        assertTrue(noiDung.contains("máy chủ"));
        assertTrue(noiDung.contains("máy khách"));
    }

    @Test
    @DisplayName("F12-04: Tự động tạo thư mục cha khi đường dẫn tệp nằm trong thư mục con chưa tồn tại")
    void kiemTraTuDongTaoThuMucCha(@TempDir Path thuMucTam) throws NgoaiLeXuLyTep {
        Path tepTrongThuMucSau = thuMucTam.resolve("thu_muc_1").resolve("thu_muc_2").resolve("baocao.csv");
        ThongKeTep thongKe = new ThongKeTep("doc.txt", 5, List.of(new ThongKeTu("học", 5)), new ThongKeCau(1, 5.0));

        boXuatCsv.xuatThongKeTep(thongKe, tepTrongThuMucSau);

        assertTrue(Files.exists(tepTrongThuMucSau), "Tệp CSV trong thư mục sâu phải được tạo thành công");
    }

    @Test
    @DisplayName("F12-05: Ký tự đặc biệt (dấu phẩy, dấu ngoặc kép) trong từ được bao bọc và thoát chuẩn CSV")
    void kiemTraThoatKyTuDacBiet(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepCsv = thuMucTam.resolve("ky_tu_dac_biet.csv");
        List<ThongKeTu> danhSachTu = List.of(
                new ThongKeTu("chữ, có phẩy", 10),
                new ThongKeTu("từ có \"ngoặc kép\"", 7)
        );
        ThongKeTep thongKe = new ThongKeTep("special.txt", 17, danhSachTu, new ThongKeCau(2, 8.5));

        boXuatCsv.xuatThongKeTep(thongKe, tepCsv);

        String noiDung = Files.readString(tepCsv, StandardCharsets.UTF_8);
        assertTrue(noiDung.contains("\"chữ, có phẩy\""), "Từ chứa dấu phẩy phải được bao bọc trong ngoặc kép");
        assertTrue(noiDung.contains("\"từ có \"\"ngoặc kép\"\"\""), "Dấu ngoặc kép trong từ phải được nhân đôi và bọc ngoài");
    }

    @Test
    @DisplayName("F12-06: xuatThongKeTu xuất danh sách List<ThongKeTu> với tiêu đề và BOM UTF-8")
    void kiemTraXuatThongKeTu(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepCsv = thuMucTam.resolve("thong_ke_tu.csv");
        List<ThongKeTu> danhSachTu = List.of(
                new ThongKeTu("khoa học", 20),
                new ThongKeTu("công nghệ", 18)
        );

        boXuatCsv.xuatThongKeTu(danhSachTu, tepCsv);

        assertTrue(Files.exists(tepCsv));
        byte[] mangByte = Files.readAllBytes(tepCsv);
        assertEquals((byte) 0xEF, mangByte[0]);
        assertEquals((byte) 0xBB, mangByte[1]);
        assertEquals((byte) 0xBF, mangByte[2]);

        String noiDung = Files.readString(tepCsv, StandardCharsets.UTF_8);
        assertTrue(noiDung.contains("khoa học"));
        assertTrue(noiDung.contains("công nghệ"));
    }
}
