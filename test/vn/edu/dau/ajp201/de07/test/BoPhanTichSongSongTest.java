package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.dongthoi.BoPhanTichSongSong;
import vn.edu.dau.ajp201.de07.mang.BoPhanTichGiaoThuc;
import vn.edu.dau.ajp201.de07.model.KetQuaDoHieuNang;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeLenhKhongHopLe;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BoPhanTichSongSongTest {

    private ExecutorService beLuong;
    private BoPhanTichVanBan boPhanTichVanBan;
    private BoPhanTichSongSong boPhanTichSongSong;
    private BoPhanTichGiaoThuc boPhanTichGiaoThuc;

    @BeforeEach
    void khoiTao() {
        beLuong = Executors.newFixedThreadPool(4);
        boPhanTichVanBan = new BoPhanTichVanBan();
        boPhanTichSongSong = new BoPhanTichSongSong(beLuong, boPhanTichVanBan);
        boPhanTichGiaoThuc = new BoPhanTichGiaoThuc();
    }

    @AfterEach
    void donDep() {
        if (boPhanTichSongSong != null) {
            try {
                boPhanTichSongSong.tatBeLuong();
            } catch (UnsupportedOperationException ignored) {
            }
        }
        if (beLuong != null && !beLuong.isShutdown()) {
            beLuong.shutdownNow();
        }
    }

    @Test
    @DisplayName("F08-01: demNhieuTep với danh sách null phải trả về Map rỗng")
    void kiemTraDemNhieuTepDanhSachNull() throws NgoaiLeXuLyTep {
        Map<String, Integer> ketQua = boPhanTichSongSong.demNhieuTep(null);
        assertNotNull(ketQua, "Kết quả trả về không được null");
        assertTrue(ketQua.isEmpty(), "Kết quả trả về phải là Map rỗng");
    }

    @Test
    @DisplayName("F08-02: demNhieuTep với danh sách rỗng phải trả về Map rỗng")
    void kiemTraDemNhieuTepDanhSachRong() throws NgoaiLeXuLyTep {
        Map<String, Integer> ketQua = boPhanTichSongSong.demNhieuTep(Collections.emptyList());
        assertNotNull(ketQua, "Kết quả trả về không được null");
        assertTrue(ketQua.isEmpty(), "Kết quả trả về phải là Map rỗng");
    }

    @Test
    @DisplayName("F08-03: demNhieuTep với danh sách chứa tệp không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraDemNhieuTepKhongTonTai() {
        List<Path> danhSachTep = List.of(Path.of("khong_ton_tai_123456.txt"));
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTichSongSong.demNhieuTep(danhSachTep),
                "Phải ném NgoaiLeXuLyTep khi tệp không tồn tại");
    }

    @Test
    @DisplayName("F08-04: demNhieuTep với một tệp hợp lệ và một tệp không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraDemNhieuTepHonHop() {
        List<Path> danhSachTep = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("tep_ao_khong_ton_tai.txt")
        );
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTichSongSong.demNhieuTep(danhSachTep),
                "Phải ném NgoaiLeXuLyTep khi có ít nhất một tệp không tồn tại");
    }

    @Test
    @DisplayName("F08-05: demNhieuTep với các tệp rỗng trả về Map rỗng")
    void kiemTraDemNhieuTepRong(@TempDir Path thuMucTam) throws IOException, NgoaiLeXuLyTep {
        Path tepRong1 = thuMucTam.resolve("rong1.txt");
        Path tepRong2 = thuMucTam.resolve("rong2.txt");
        Files.createFile(tepRong1);
        Files.writeString(tepRong2, "   \n\t  ", StandardCharsets.UTF_8);

        Map<String, Integer> ketQua = boPhanTichSongSong.demNhieuTep(List.of(tepRong1, tepRong2));
        assertNotNull(ketQua);
        assertTrue(ketQua.isEmpty(), "Đếm các tệp rỗng phải cho kết quả Map rỗng");
    }

    @Test
    @DisplayName("F08-06: Đếm song song nhiều tệp mẫu cho tổng tần suất từng từ khớp tuyệt đối với cộng dồn tuần tự")
    void kiemTraDemNhieuTepKhopTuanTu() throws Exception {
        List<Path> danhSachTep = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("data/vanban2_nfd.txt"),
                Path.of("data/vanban_so_sanh.txt")
        );

        Map<String, Integer> kyVongTuanTu = new HashMap<>();
        for (Path tep : danhSachTep) {
            try (Stream<String> dong = Files.lines(tep, StandardCharsets.UTF_8)) {
                Stream<String> tu = dong.flatMap(boPhanTichVanBan.layBoTachTu()::tachTu);
                Map<String, Integer> tanSuatDon = boPhanTichVanBan.layDichVuTanSuatTu().demTanSuatTu(tu);
                tanSuatDon.forEach((k, v) -> kyVongTuanTu.merge(k, v, Integer::sum));
            }
        }

        Map<String, Integer> thucTeSongSong = boPhanTichSongSong.demNhieuTep(danhSachTep);

        assertNotNull(thucTeSongSong, "Kết quả song song không được null");
        assertEquals(kyVongTuanTu.size(), thucTeSongSong.size(), "Số lượng từ phân biệt phải khớp");
        assertEquals(kyVongTuanTu, thucTeSongSong, "Bản đồ tần suất song song phải khớp tuyệt đối với tuần tự");
    }

    @Test
    @DisplayName("F08-07: Đếm song song trên nhiều tệp tạm thời kiểm tra an toàn đa luồng của ConcurrentHashMap.merge")
    void kiemTraAnToanDaLuong(@TempDir Path thuMucTam) throws Exception {
        List<Path> danhSachTep = new ArrayList<>();
        Map<String, Integer> kyVong = new HashMap<>();

        for (int i = 0; i < 10; i++) {
            Path tep = thuMucTam.resolve("tep_lo_" + i + ".txt");
            String noiDung = "công nghệ trí tuệ nhân tạo java ajp201 đà nẵng " + i + " " +
                    "công nghệ java công nghệ " + (i % 2 == 0 ? "nâng cao" : "cơ bản");
            Files.writeString(tep, noiDung, StandardCharsets.UTF_8);
            danhSachTep.add(tep);

            try (Stream<String> dong = Files.lines(tep, StandardCharsets.UTF_8)) {
                Stream<String> tu = dong.flatMap(boPhanTichVanBan.layBoTachTu()::tachTu);
                Map<String, Integer> tanSuatDon = boPhanTichVanBan.layDichVuTanSuatTu().demTanSuatTu(tu);
                tanSuatDon.forEach((k, v) -> kyVong.merge(k, v, Integer::sum));
            }
        }

        Map<String, Integer> thucTe = boPhanTichSongSong.demNhieuTep(danhSachTep);

        assertNotNull(thucTe);
        assertEquals(kyVong.size(), thucTe.size());
        assertEquals(kyVong, thucTe, "Tổng tần suất từng từ sau khi gộp đồng thời phải chính xác tuyệt đối");
        assertEquals(30, thucTe.get("công"));
        assertEquals(30, thucTe.get("nghệ"));
    }

    @Test
    @DisplayName("F09-01: chayDoHieuNang trả về KetQuaDoHieuNang có thời gian > 0 và hệ số tăng tốc > 0")
    void kiemTraChayDoHieuNangHopLe() throws NgoaiLeXuLyTep {
        List<Path> danhSachTep = List.of(
                Path.of("data/vanban1_nfc.txt"),
                Path.of("data/vanban2_nfd.txt"),
                Path.of("data/vanban_so_sanh.txt")
        );

        KetQuaDoHieuNang ketQua = boPhanTichSongSong.chayDoHieuNang(danhSachTep);

        assertNotNull(ketQua, "Kết quả đo hiệu năng không được null");
        assertTrue(ketQua.thoiGianTuanTuMs() > 0);
        assertTrue(ketQua.thoiGianSongSongMs() > 0);
        assertTrue(ketQua.heSoTangToc() > 0);
        assertEquals((double) ketQua.thoiGianTuanTuMs() / ketQua.thoiGianSongSongMs(), ketQua.heSoTangToc(), 0.001);
    }

    @Test
    @DisplayName("F09-02: chayDoHieuNang với danh sách tệp rỗng hoặc null phải ném NgoaiLeXuLyTep")
    void kiemTraChayDoHieuNangRongHoacNull() {
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTichSongSong.chayDoHieuNang(null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTichSongSong.chayDoHieuNang(Collections.emptyList()));
    }

    @Test
    @DisplayName("F09-03: chayDoHieuNang với tệp không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraChayDoHieuNangTepKhongTonTai() {
        List<Path> danhSachTep = List.of(Path.of("file_khong_co_that.txt"));
        assertThrows(NgoaiLeXuLyTep.class, () -> boPhanTichSongSong.chayDoHieuNang(danhSachTep));
    }

    @Test
    @DisplayName("F14-BENCH-01: Lệnh BENCHMARK thiếu đường dẫn tệp phải ném NgoaiLeLenhKhongHopLe")
    void kiemTraLenhBenchmarkThieuTep() {
        assertThrows(NgoaiLeLenhKhongHopLe.class,
                () -> boPhanTichGiaoThuc.xuLyLenh("BENCHMARK", boPhanTichVanBan, boPhanTichSongSong));

        assertThrows(NgoaiLeLenhKhongHopLe.class,
                () -> boPhanTichGiaoThuc.xuLyLenh("   benchmark   ", boPhanTichVanBan, boPhanTichSongSong));
    }

    @Test
    @DisplayName("F14-BENCH-02: Lệnh BENCHMARK với các tệp hợp lệ trả về bảng so sánh thời gian chạy rõ ràng")
    void kiemTraLenhBenchmarkHopLe() throws NgoaiLeLenhKhongHopLe {
        String lenh = "BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, boPhanTichSongSong);

        assertNotNull(phanHoi, "Phản hồi không được null");
        assertTrue(phanHoi.contains("BENCHMARK") || phanHoi.contains("HIỆU NĂNG"));
        assertTrue(phanHoi.contains("tuần tự") || phanHoi.contains("seq"));
        assertTrue(phanHoi.contains("song song") || phanHoi.contains("par"));
        assertTrue(phanHoi.contains("tăng tốc") || phanHoi.contains("speedup"));
    }

    @Test
    @DisplayName("F14-BENCH-03: Lệnh BENCHMARK khi bộ phân tích song song là null vẫn tự động khởi tạo và chạy thành công")
    void kiemTraLenhBenchmarkNullFallback() throws NgoaiLeLenhKhongHopLe {
        String lenh = "BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, null);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("BENCHMARK") || phanHoi.contains("HIỆU NĂNG"));
    }

    @Test
    @DisplayName("F14-BENCH-04: Lệnh BENCHMARK với tệp không tồn tại trả về thông báo lỗi rõ ràng")
    void kiemTraLenhBenchmarkTepKhongTonTai() throws NgoaiLeLenhKhongHopLe {
        String lenh = "BENCHMARK khong_ton_tai_1.txt khong_ton_tai_2.txt";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, boPhanTichSongSong);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("LỖI") || phanHoi.contains("không tồn tại"));
    }

    @Test
    @DisplayName("F14-BENCH-05: Lệnh BENCHMARK hỗ trợ đường dẫn có khoảng trắng được bọc trong dấu ngoặc kép")
    void kiemTraLenhBenchmarkDuongDanCoKhoangTrang(@TempDir Path thuMucTam) throws IOException, NgoaiLeLenhKhongHopLe {
        Path tep1 = thuMucTam.resolve("tập tin 1.txt");
        Path tep2 = thuMucTam.resolve("tập tin 2.txt");
        Files.writeString(tep1, "Nội dung tập tin 1 tiếng Việt.", StandardCharsets.UTF_8);
        Files.writeString(tep2, "Nội dung tập tin 2 tiếng Việt.", StandardCharsets.UTF_8);

        String lenh = "BENCHMARK \"" + tep1.toAbsolutePath() + "\" \"" + tep2.toAbsolutePath() + "\"";
        String phanHoi = boPhanTichGiaoThuc.xuLyLenh(lenh, boPhanTichVanBan, boPhanTichSongSong);

        assertNotNull(phanHoi);
        assertTrue(phanHoi.contains("BENCHMARK") || phanHoi.contains("HIỆU NĂNG"));
    }

    @Test
    @DisplayName("F08-08: Phương thức tatBeLuong đóng ExecutorService an toàn")
    void kiemTraTatBeLuong() {
        assertDoesNotThrow(() -> boPhanTichSongSong.tatBeLuong());
        assertTrue(beLuong.isShutdown(), "Bể luồng phải ở trạng thái đã tắt");
    }
}
