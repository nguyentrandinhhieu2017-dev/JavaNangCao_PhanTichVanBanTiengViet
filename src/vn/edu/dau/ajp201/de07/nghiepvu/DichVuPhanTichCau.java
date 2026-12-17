package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.ThongKeCau;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class DichVuPhanTichCau {
    private static final Pattern BIEU_THUC_TACH_CAU = Pattern.compile("[.?!]+");
    private final BoTachTu boTachTu;

    public DichVuPhanTichCau() {
        this(new BoTachTu());
    }

    public DichVuPhanTichCau(BoTachTu boTachTu) {
        this.boTachTu = boTachTu != null ? boTachTu : new BoTachTu();
    }

    public ThongKeCau phanTichCau(List<String> danhSachDong) {
        if (danhSachDong == null || danhSachDong.isEmpty()) {
            return new ThongKeCau(0, 0.0);
        }

        String toanVanBan = danhSachDong.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(dong -> !dong.isEmpty())
                .collect(Collectors.joining(" "));

        if (toanVanBan.trim().isEmpty()) {
            return new ThongKeCau(0, 0.0);
        }

        String vanBanChuanHoa = boTachTu.chuanHoaUnicode(toanVanBan);

        List<String> danhSachCauHopLe = BIEU_THUC_TACH_CAU.splitAsStream(vanBanChuanHoa)
                .map(String::trim)
                .filter(cau -> !cau.isEmpty())
                .filter(cau -> boTachTu.tachTu(cau).findAny().isPresent())
                .toList();

        if (danhSachCauHopLe.isEmpty()) {
            return new ThongKeCau(0, 0.0);
        }

        double doDaiTrungBinh = tinhTrungBinh(danhSachCauHopLe.stream()
                .mapToInt(cau -> (int) boTachTu.tachTu(cau).count()));

        return new ThongKeCau(danhSachCauHopLe.size(), doDaiTrungBinh);
    }

    private double tinhTrungBinh(IntStream luongDoDai) {
        if (luongDoDai == null) {
            return 0.0;
        }
        OptionalDouble trungBinh = luongDoDai.average();
        return trungBinh.orElse(0.0);
    }

    public ThongKeCau phanTich(List<String> danhSachDong) {
        return phanTichCau(danhSachDong);
    }

    public ThongKeCau phanTich(String vanBan) {
        if (vanBan == null) {
            return new ThongKeCau(0, 0.0);
        }
        return phanTichCau(List.of(vanBan));
    }
}
