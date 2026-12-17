package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.luutru.DichVuLuuTruTrangThai;
import vn.edu.dau.ajp201.de07.model.ThongKeCau;
import vn.edu.dau.ajp201.de07.model.ThongKeTep;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DichVuLuuTruTrangThaiTest {

    private DichVuLuuTruTrangThai dichVuLuuTru;

    @BeforeEach
    void khoiTao() {
        dichVuLuuTru = new DichVuLuuTruTrangThai();
    }

    @Test
    @DisplayName("F13-01: Lưu ThongKeTep xuống tệp và đọc lại cho ra dữ liệu khớp 100%")
    void kiemTraLuuVaNapThongKeTep(@TempDir Path thuMucTam) throws NgoaiLeXuLyTep {
        Path tepTrangThai = thuMucTam.resolve("thongketep.bin");
        List<ThongKeTu> danhSachTu = List.of(
                new ThongKeTu("công nghệ", 25),
                new ThongKeTu("thông tin", 20),
                new ThongKeTu("đại học", 15)
        );
        ThongKeCau thongKeCau = new ThongKeCau(5, 14.5);
        ThongKeTep banGoc = new ThongKeTep("data/sample.txt", 72, danhSachTu, thongKeCau);

        dichVuLuuTru.luuTrangThai(banGoc, tepTrangThai);
        assertTrue(Files.exists(tepTrangThai));
        assertTrue(Files.isRegularFile(tepTrangThai));

        Object doiTuongKhoiPhuc = dichVuLuuTru.napTrangThai(tepTrangThai);
        assertNotNull(doiTuongKhoiPhuc);
        assertInstanceOf(ThongKeTep.class, doiTuongKhoiPhuc);

        ThongKeTep banKhoiPhuc = (ThongKeTep) doiTuongKhoiPhuc;
        assertEquals(banGoc, banKhoiPhuc);
        assertEquals(banGoc.tenTep(), banKhoiPhuc.tenTep());
        assertEquals(banGoc.tongSoTu(), banKhoiPhuc.tongSoTu());
        assertEquals(banGoc.thongKeCau(), banKhoiPhuc.thongKeCau());
        assertEquals(banGoc.tuPhoBienNhat(), banKhoiPhuc.tuPhoBienNhat());
    }

    @Test
    @DisplayName("F13-02: Đọc tệp không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraNapTepKhongTonTai(@TempDir Path thuMucTam) {
        Path tepKhongTonTai = thuMucTam.resolve("khong_ton_tai_9999.bin");
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai(tepKhongTonTai));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai(tepKhongTonTai.toString()));
    }

    @Test
    @DisplayName("F13-03: Đọc tệp bị hỏng hoặc rỗng phải ném NgoaiLeXuLyTep")
    void kiemTraNapTepBiHong(@TempDir Path thuMucTam) throws IOException {
        Path tepHong = thuMucTam.resolve("bi_hong.bin");
        Files.write(tepHong, new byte[]{0x12, 0x34, 0x56, 0x78, (byte) 0x90, 0x22});

        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai(tepHong));

        Path tepRong = thuMucTam.resolve("rong.bin");
        Files.createFile(tepRong);
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai(tepRong));
    }

    @Test
    @DisplayName("F13-04: luuTrangThai với đường dẫn null/rỗng hoặc dữ liệu null phải ném NgoaiLeXuLyTep")
    void kiemTraLuuTrangThaiKhongHopLe(@TempDir Path thuMucTam) {
        ThongKeTep thongKeMau = new ThongKeTep("doc.txt", 10, List.of(), new ThongKeCau(1, 10.0));
        Path duongDanHopLe = thuMucTam.resolve("hople.bin");

        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.luuTrangThai(thongKeMau, (Path) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.luuTrangThai(thongKeMau, (String) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.luuTrangThai(thongKeMau, Path.of("")));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.luuTrangThai(thongKeMau, ""));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.luuTrangThai(thongKeMau, "   "));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.luuTrangThai(null, duongDanHopLe));
    }

    @Test
    @DisplayName("F13-05: napTrangThai với đường dẫn null hoặc rỗng phải ném NgoaiLeXuLyTep")
    void kiemTraNapTrangThaiKhongHopLe() {
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai((Path) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai((String) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai(Path.of("")));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai(""));
        assertThrows(NgoaiLeXuLyTep.class, () -> dichVuLuuTru.napTrangThai("   "));
    }

    @Test
    @DisplayName("F13-06: Tự động tạo thư mục cha khi đường dẫn lưu nằm trong các thư mục lồng nhau")
    void kiemTraLuuTrongThuMucLongNhau(@TempDir Path thuMucTam) throws NgoaiLeXuLyTep {
        Path duongDanSau = thuMucTam.resolve("thu_muc_1").resolve("thu_muc_2").resolve("trangthai.bin");
        ThongKeTu thongKeTu = new ThongKeTu("test", 100);

        dichVuLuuTru.luuTrangThai(thongKeTu, duongDanSau);
        assertTrue(Files.exists(duongDanSau));

        Object daNap = dichVuLuuTru.napTrangThai(duongDanSau);
        assertEquals(thongKeTu, daNap);
    }
}
