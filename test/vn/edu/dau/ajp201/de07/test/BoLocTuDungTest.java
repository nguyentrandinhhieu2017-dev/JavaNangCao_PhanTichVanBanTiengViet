package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.model.ThongKeTep;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.nghiepvu.BoLocTuDung;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BoLocTuDungTest {

    private BoLocTuDung boLoc;

    @BeforeEach
    void khoiTao() {
        boLoc = new BoLocTuDung();
    }

    @Test
    @DisplayName("F15-01: Khởi tạo mặc định có sẵn các từ dừng tiếng Việt cơ bản (và, của, là, các, những...)")
    void kiemTraKhoiTaoMacDinh() {
        List<String> tuKyVong = List.of("và", "của", "là", "các", "những", "trong", "cho", "với", "được", "có");
        for (String tu : tuKyVong) {
            assertTrue(boLoc.laTuDung(tu), "Bộ lọc mặc định phải chứa từ dừng: " + tu);
        }
    }

    @Test
    @DisplayName("F15-02: Nạp danh mục từ dừng từ tệp data/stopwords_vi.txt thành công")
    void kiemTraNapTuTepHopLe() throws NgoaiLeXuLyTep {
        Path duongDan = Path.of("data/stopwords_vi.txt");
        if (Files.exists(duongDan)) {
            boLoc.napTuTep(duongDan);
            assertTrue(boLoc.laTuDung("và"));
            assertTrue(boLoc.laTuDung("những"));
            assertTrue(boLoc.laTuDung("người"));
            assertTrue(boLoc.laTuDung("giữa"));
        }
    }

    @Test
    @DisplayName("F15-03: Nạp tệp từ dừng với đường dẫn null hoặc không tồn tại phải ném NgoaiLeXuLyTep")
    void kiemTraNapTuTepKhongHopLe(@TempDir Path thuMucTam) {
        assertThrows(NgoaiLeXuLyTep.class, () -> boLoc.napTuTep((Path) null));
        assertThrows(NgoaiLeXuLyTep.class, () -> boLoc.napTuTep(Path.of("khong_ton_tai_9999.txt")));
    }

    @Test
    @DisplayName("F15-04: laTuDung không phân biệt chữ hoa/thường và chuẩn hóa Unicode NFC/NFD")
    void kiemTraLaTuDungKhongPhanBietHoaThuongVaUnicode() {
        assertTrue(boLoc.laTuDung("VÀ"));
        assertTrue(boLoc.laTuDung("Là"));
        assertTrue(boLoc.laTuDung("CỦA"));
        assertTrue(boLoc.laTuDung("tRoNg"));
        assertTrue(boLoc.laTuDung("NHỮNG"));

        String vaNfd = Normalizer.normalize("và", Normalizer.Form.NFD);
        String cuaNfd = Normalizer.normalize("của", Normalizer.Form.NFD);
        String nhungNfd = Normalizer.normalize("những", Normalizer.Form.NFD);

        assertTrue(boLoc.laTuDung(vaNfd));
        assertTrue(boLoc.laTuDung(cuaNfd));
        assertTrue(boLoc.laTuDung(nhungNfd));

        assertFalse(boLoc.laTuDung("lập trình"));
        assertFalse(boLoc.laTuDung("java"));
        assertFalse(boLoc.laTuDung("công nghệ"));
        assertFalse(boLoc.laTuDung(null));
        assertFalse(boLoc.laTuDung(""));
        assertFalse(boLoc.laTuDung("   "));
    }

    @Test
    @DisplayName("F15-05: loc(Stream) loại bỏ chính xác các từ dừng ra khỏi luồng từ")
    void kiemTraLocLuongTu() {
        Stream<String> luongTu = Stream.of("chương", "trình", "học", "phần", "và", "các", "bài", "tập", "của", "sinh", "viên");
        List<String> daLoc = boLoc.loc(luongTu).toList();

        assertEquals(8, daLoc.size());
        assertFalse(daLoc.contains("và"));
        assertFalse(daLoc.contains("các"));
        assertFalse(daLoc.contains("của"));
        assertTrue(daLoc.contains("chương"));
        assertTrue(daLoc.contains("trình"));
        assertTrue(daLoc.contains("sinh"));
        assertTrue(daLoc.contains("viên"));
    }

    @Test
    @DisplayName("F15-06: Tích hợp BoPhanTichVanBan.phanTich(path, topN, true) loại bỏ chính xác từ dừng khỏi bảng kết quả")
    void kiemTraTichHopBoPhanTichVanBan() throws NgoaiLeXuLyTep {
        BoPhanTichVanBan boPhanTich = new BoPhanTichVanBan();
        Path tepMau = Path.of("data/vanban1_nfc.txt");

        ThongKeTep chuaLoc = boPhanTich.phanTich(tepMau, 10, false);
        boolean coTuVa = chuaLoc.tuPhoBienNhat().stream().anyMatch(muc -> muc.tu().equals("và"));
        assertTrue(coTuVa, "Khi chưa lọc từ dừng, 'và' phải xuất hiện trong bảng top từ");

        ThongKeTep daLoc = boPhanTich.phanTich(tepMau, 10, true);
        List<ThongKeTu> tuPhoBien = daLoc.tuPhoBienNhat();

        assertNotNull(tuPhoBien);
        assertFalse(tuPhoBien.isEmpty());

        Set<String> tuDungPhoBien = Set.of("và", "là", "các", "trong", "với", "những", "cho", "của", "một", "tại", "đang", "sẽ", "đã");
        for (ThongKeTu muc : tuPhoBien) {
            assertFalse(tuDungPhoBien.contains(muc.tu()),
                    "Bảng top từ sau khi lọc không được chứa từ dừng: " + muc.tu());
        }
    }
}
