package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.KetQuaSoSanh;
import vn.edu.dau.ajp201.de07.nghiepvu.DichVuSoSanhTep;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class DichVuSoSanhTepTest {

    private DichVuSoSanhTep dichVuSoSanh;

    @BeforeEach
    void khoiTao() {
        dichVuSoSanh = new DichVuSoSanhTep();
    }

    @Test
    @DisplayName("F11-01: layTuChung trích xuất chính xác tập từ chung giữa 2 tập hợp")
    void kiemTraLayTuChung() {
        Set<String> tap1 = Set.of("đại", "học", "kiến", "trúc", "đà", "nẵng");
        Set<String> tap2 = Set.of("học", "viện", "công", "nghệ", "đà", "nẵng");

        Set<String> tuChung = dichVuSoSanh.layTuChung(tap1, tap2);

        assertEquals(Set.of("học", "đà", "nẵng"), tuChung);
        assertEquals(6, tap1.size());
        assertEquals(6, tap2.size());
    }

    @Test
    @DisplayName("F11-02: layPhanGiao hoạt động tương đương layTuChung")
    void kiemTraLayPhanGiao() {
        Set<String> tap1 = Set.of("java", "python", "golang");
        Set<String> tap2 = Set.of("java", "rust", "golang");

        Set<String> tuChung = dichVuSoSanh.layPhanGiao(tap1, tap2);
        assertEquals(Set.of("java", "golang"), tuChung);
    }

    @Test
    @DisplayName("F11-03: layTuRieng trích xuất chính xác các từ chỉ có ở tập 1")
    void kiemTraLayTuRieng() {
        Set<String> tap1 = Set.of("đại", "học", "kiến", "trúc");
        Set<String> tap2 = Set.of("học", "viện", "công", "nghệ");

        Set<String> tuRieng1 = dichVuSoSanh.layTuRieng(tap1, tap2);
        assertEquals(Set.of("đại", "kiến", "trúc"), tuRieng1);

        Set<String> tuRieng2 = dichVuSoSanh.layTuRieng(tap2, tap1);
        assertEquals(Set.of("viện", "công", "nghệ"), tuRieng2);

        assertEquals(4, tap1.size());
        assertEquals(4, tap2.size());
    }

    @Test
    @DisplayName("F11-04: layPhanHieu hoạt động tương đương layTuRieng")
    void kiemTraLayPhanHieu() {
        Set<String> tap1 = Set.of("a", "b", "c");
        Set<String> tap2 = Set.of("b", "c", "d");

        Set<String> tuRieng = dichVuSoSanh.layPhanHieu(tap1, tap2);
        assertEquals(Set.of("a"), tuRieng);
    }

    @Test
    @DisplayName("F11-05: soSanh nhận hai Map tần suất từ và trả về KetQuaSoSanh chính xác")
    void kiemTraSoSanhBangTanSuat() {
        Map<String, Integer> bang1 = Map.of(
                "đại", 2,
                "học", 5,
                "kiến", 1,
                "trúc", 1
        );
        Map<String, Integer> bang2 = Map.of(
                "học", 3,
                "viện", 2,
                "công", 1,
                "nghệ", 4
        );

        KetQuaSoSanh ketQua = dichVuSoSanh.soSanh(bang1, bang2);

        assertNotNull(ketQua, "Kết quả so sánh không được null");
        assertEquals(Set.of("học"), ketQua.tuChung(), "Từ chung phải là 'học'");
        assertEquals(Set.of("đại", "kiến", "trúc"), ketQua.tuRiengTep1(), "Từ riêng tệp 1");
        assertEquals(Set.of("viện", "công", "nghệ"), ketQua.tuRiengTep2(), "Từ riêng tệp 2");
    }

    @Test
    @DisplayName("F11-06: Hai tập từ giống hệt nhau -> từ riêng rỗng và tỉ lệ tương đồng = 1.0 (100%)")
    void kiemTraSoSanhHaiTapGiongHet() {
        Map<String, Integer> bang1 = Map.of("lập", 2, "trình", 3, "mạng", 1);
        Map<String, Integer> bang2 = Map.of("lập", 1, "trình", 1, "mạng", 4);

        KetQuaSoSanh ketQua = dichVuSoSanh.soSanh(bang1, bang2);

        assertEquals(Set.of("lập", "trình", "mạng"), ketQua.tuChung());
        assertTrue(ketQua.tuRiengTep1().isEmpty(), "Từ riêng tệp 1 phải rỗng");
        assertTrue(ketQua.tuRiengTep2().isEmpty(), "Từ riêng tệp 2 phải rỗng");
        assertEquals(1.0, ketQua.tiLeTuongDong(), 0.0001, "Tỉ lệ tương đồng của 2 tập giống hệt phải là 1.0");
        assertEquals(1.0, dichVuSoSanh.tinhDoTuongDong(bang1.keySet(), bang2.keySet()), 0.0001);
    }

    @Test
    @DisplayName("F11-07: Hai tập từ hoàn toàn khác nhau -> từ chung rỗng và tỉ lệ tương đồng = 0.0")
    void kiemTraSoSanhHaiTapKhacNhau() {
        Map<String, Integer> bang1 = Map.of("mèo", 2, "chuột", 1);
        Map<String, Integer> bang2 = Map.of("xe", 3, "máy", 2, "ô", 1, "tô", 1);

        KetQuaSoSanh ketQua = dichVuSoSanh.soSanh(bang1, bang2);

        assertTrue(ketQua.tuChung().isEmpty(), "Tập từ chung phải rỗng");
        assertEquals(Set.of("mèo", "chuột"), ketQua.tuRiengTep1());
        assertEquals(Set.of("xe", "máy", "ô", "tô"), ketQua.tuRiengTep2());
        assertEquals(0.0, ketQua.tiLeTuongDong(), 0.0001, "Tỉ lệ tương đồng phải là 0.0");
        assertEquals(0.0, dichVuSoSanh.tinhDoTuongDong(bang1.keySet(), bang2.keySet()), 0.0001);
    }

    @Test
    @DisplayName("F11-08: Một hoặc cả hai tập rỗng -> tỉ lệ tương đồng = 0.0, không bị NaN hoặc chia cho 0")
    void kiemTraSoSanhTapRongHoacNull() {
        Map<String, Integer> bangRong1 = Collections.emptyMap();
        Map<String, Integer> bangRong2 = Collections.emptyMap();

        KetQuaSoSanh caHaiRong = dichVuSoSanh.soSanh(bangRong1, bangRong2);
        assertTrue(caHaiRong.tuChung().isEmpty());
        assertTrue(caHaiRong.tuRiengTep1().isEmpty());
        assertTrue(caHaiRong.tuRiengTep2().isEmpty());
        assertEquals(0.0, caHaiRong.tiLeTuongDong(), 0.0001);
        assertFalse(Double.isNaN(caHaiRong.tiLeTuongDong()), "Tỉ lệ tương đồng không được là NaN");
        assertFalse(Double.isInfinite(caHaiRong.tiLeTuongDong()), "Tỉ lệ tương đồng không được là vô cực");

        Map<String, Integer> bangCoDuLieu = Map.of("kiến", 1, "trúc", 2);
        KetQuaSoSanh motRong = dichVuSoSanh.soSanh(bangRong1, bangCoDuLieu);
        assertTrue(motRong.tuChung().isEmpty());
        assertTrue(motRong.tuRiengTep1().isEmpty());
        assertEquals(Set.of("kiến", "trúc"), motRong.tuRiengTep2());
        assertEquals(0.0, motRong.tiLeTuongDong(), 0.0001);
        assertFalse(Double.isNaN(motRong.tiLeTuongDong()));

        KetQuaSoSanh anToanNull = dichVuSoSanh.soSanh(null, null);
        assertNotNull(anToanNull);
        assertEquals(0.0, anToanNull.tiLeTuongDong(), 0.0001);
    }
}
