package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.dau.ajp201.de07.model.ThongKeCau;
import vn.edu.dau.ajp201.de07.nghiepvu.DichVuPhanTichCau;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DichVuPhanTichCauTest {

    private DichVuPhanTichCau dichVu;

    @BeforeEach
    void khoiTao() {
        dichVu = new DichVuPhanTichCau();
    }

    @Test
    @DisplayName("F06-01: Danh sách dòng null hoặc rỗng trả về soCau = 0 và doDaiTrungBinh = 0.0")
    void kiemTraDongNullHoacRong() {
        ThongKeCau ketQuaNull = dichVu.phanTichCau(null);
        assertNotNull(ketQuaNull);
        assertEquals(0, ketQuaNull.soCau());
        assertEquals(0.0, ketQuaNull.doDaiTrungBinh(), 0.001);
        assertFalse(Double.isNaN(ketQuaNull.doDaiTrungBinh()));

        ThongKeCau ketQuaRong = dichVu.phanTichCau(Collections.emptyList());
        assertNotNull(ketQuaRong);
        assertEquals(0, ketQuaRong.soCau());
        assertEquals(0.0, ketQuaRong.doDaiTrungBinh(), 0.001);
        assertFalse(Double.isNaN(ketQuaRong.doDaiTrungBinh()));

        ThongKeCau ketQuaToanNull = dichVu.phanTichCau(Arrays.asList(null, null));
        assertNotNull(ketQuaToanNull);
        assertEquals(0, ketQuaToanNull.soCau());
        assertEquals(0.0, ketQuaToanNull.doDaiTrungBinh(), 0.001);

        ThongKeCau ketQuaKhoangTrang = dichVu.phanTichCau(List.of("", "   ", "\t\t", " \n "));
        assertNotNull(ketQuaKhoangTrang);
        assertEquals(0, ketQuaKhoangTrang.soCau());
        assertEquals(0.0, ketQuaKhoangTrang.doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("F06-02: Dòng chỉ có dấu câu (..., !!!) trả về soCau = 0 và doDaiTrungBinh = 0.0 (không NaN)")
    void kiemTraChiCoDauCau() {
        ThongKeCau ketQuaBaCham = dichVu.phanTichCau(List.of("..."));
        assertEquals(0, ketQuaBaCham.soCau());
        assertEquals(0.0, ketQuaBaCham.doDaiTrungBinh(), 0.001);
        assertFalse(Double.isNaN(ketQuaBaCham.doDaiTrungBinh()));

        ThongKeCau ketQuaNhieuDau = dichVu.phanTichCau(List.of("...", "!!!", "???", "   .. !?   "));
        assertEquals(0, ketQuaNhieuDau.soCau());
        assertEquals(0.0, ketQuaNhieuDau.doDaiTrungBinh(), 0.001);
        assertFalse(Double.isNaN(ketQuaNhieuDau.doDaiTrungBinh()));

        ThongKeCau ketQuaHonHop = dichVu.phanTichCau(Arrays.asList("   ", "....", null, "!?!!"));
        assertEquals(0, ketQuaHonHop.soCau());
        assertEquals(0.0, ketQuaHonHop.doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("F06-03: Câu đơn kết thúc bằng dấu chấm (.), chấm hỏi (?), chấm than (!), ba chấm (...)")
    void kiemTraCauDonCacLoaiDau() {
        ThongKeCau cauCham = dichVu.phanTichCau(List.of("Học phần Lập trình Java nâng cao rất thú vị."));
        assertEquals(1, cauCham.soCau());
        assertEquals(10.0, cauCham.doDaiTrungBinh(), 0.001);

        ThongKeCau cauHoi = dichVu.phanTichCau(List.of("Bạn đã làm chủ kỹ thuật lập trình đa luồng chưa?"));
        assertEquals(1, cauHoi.soCau());
        assertEquals(11.0, cauHoi.doDaiTrungBinh(), 0.001);

        ThongKeCau cauCamThan = dichVu.phanTichCau(List.of("Đại học Kiến trúc Đà Nẵng tuyệt vời!"));
        assertEquals(1, cauCamThan.soCau());
        assertEquals(8.0, cauCamThan.doDaiTrungBinh(), 0.001);

        ThongKeCau cauBaCham = dichVu.phanTichCau(List.of("Thời gian trôi qua thật nhanh..."));
        assertEquals(1, cauBaCham.soCau());
        assertEquals(6.0, cauBaCham.doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("F06-04: Văn bản nhiều câu với các dấu kết thúc hỗn hợp và nhiều dấu liên tiếp")
    void kiemTraNhieuCauHonHop() {
        List<String> dong = List.of("Hôm nay trời đẹp. Ngày mai trời mưa? Hy vọng ngày kia trời nắng!");
        ThongKeCau thongKe = dichVu.phanTichCau(dong);

        assertEquals(3, thongKe.soCau());
        assertEquals(14.0 / 3.0, thongKe.doDaiTrungBinh(), 0.001);

        List<String> nhieuDau = List.of("Chào bạn... Bạn khỏe không??? Tôi rất khỏe!!!");
        ThongKeCau thongKeNhieuDau = dichVu.phanTichCau(nhieuDau);

        assertEquals(3, thongKeNhieuDau.soCau());
        assertEquals(8.0 / 3.0, thongKeNhieuDau.doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("F06-05: Văn bản không có dấu chấm câu hoặc câu cuối không có dấu kết thúc")
    void kiemTraKhongCoDauKetThuc() {
        List<String> khongDau = List.of("Đây là văn bản hoàn toàn không có dấu câu nào");
        ThongKeCau thongKe1 = dichVu.phanTichCau(khongDau);

        assertEquals(1, thongKe1.soCau());
        assertEquals(11.0, thongKe1.doDaiTrungBinh(), 0.001);

        List<String> cauCuoiKhongDau = List.of(
                "Đây là câu thứ nhất.",
                "Và đây là câu thứ hai không có dấu"
        );
        ThongKeCau thongKe2 = dichVu.phanTichCau(cauCuoiKhongDau);

        assertEquals(2, thongKe2.soCau());
        assertEquals(7.0, thongKe2.doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("F06-06: Câu trải dài trên nhiều dòng được gộp chính xác trước khi ngắt câu")
    void kiemTraCauTraiDaiNhieuDong() {
        List<String> nhieuDong = List.of(
                "Học phần AJP201",
                "giúp sinh viên nâng cao kỹ năng lập trình.",
                "Môn học này rất hay!"
        );
        ThongKeCau thongKe = dichVu.phanTichCau(nhieuDong);

        assertEquals(2, thongKe.soCau());
        assertEquals(8.5, thongKe.doDaiTrungBinh(), 0.001);
    }

    @Test
    @DisplayName("F06-07: Phân tích số câu và độ dài trung bình trên tệp mẫu data/vanban1_nfc.txt")
    void kiemTraTepMauThucTe() throws IOException {
        Path duongDan = Path.of("data/vanban1_nfc.txt");
        assertTrue(Files.exists(duongDan), "Tệp mẫu data/vanban1_nfc.txt phải tồn tại");

        List<String> danhSachDong = Files.readAllLines(duongDan, StandardCharsets.UTF_8);
        ThongKeCau thongKe = dichVu.phanTichCau(danhSachDong);

        assertEquals(7, thongKe.soCau());
        assertTrue(thongKe.doDaiTrungBinh() > 0.0);
        assertEquals(146.0 / 7.0, thongKe.doDaiTrungBinh(), 0.01);
    }
}
