package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.dongthoi.BoPhanTichSongSong;
import vn.edu.dau.ajp201.de07.model.KetQuaDoHieuNang;
import vn.edu.dau.ajp201.de07.model.KetQuaSoSanh;
import vn.edu.dau.ajp201.de07.model.LenhMayKhach;
import vn.edu.dau.ajp201.de07.model.ThongKeTep;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeLenhKhongHopLe;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BoPhanTichGiaoThuc {

    public static final String TIN_HIEU_NGAT_KET_NOI = "TAM_BIET";
    private static final Pattern BIEU_THUC_TACH_THAM_SO = Pattern.compile("\"([^\"]*)\"|'([^']*)'|(\\S+)");

    public BoPhanTichGiaoThuc() {
    }

    public String xuLyLenh(String lenhTho, BoPhanTichVanBan boPhanTich, BoPhanTichSongSong boPhanTichSongSong)
            throws NgoaiLeLenhKhongHopLe {
        if (lenhTho == null || lenhTho.trim().isEmpty()) {
            throw new NgoaiLeLenhKhongHopLe("Chuỗi lệnh không được để trống hoặc null", lenhTho);
        }

        List<String> thamSo = tachThamSo(lenhTho.trim());
        if (thamSo.isEmpty()) {
            throw new NgoaiLeLenhKhongHopLe("Chuỗi lệnh không được để trống", lenhTho);
        }

        String tenLenh = thamSo.get(0);
        LenhMayKhach lenh = LenhMayKhach.tuChuoi(tenLenh);

        return switch (lenh) {
            case PHAN_TICH -> xuLyPhanTich(thamSo, lenhTho, boPhanTich);
            case SO_SANH -> xuLySoSanh(thamSo, lenhTho, boPhanTich);
            case BENCHMARK -> xuLyDoHieuNang(thamSo, lenhTho, boPhanTich, boPhanTichSongSong);
            case THOAT -> TIN_HIEU_NGAT_KET_NOI + ": Đã ngắt kết nối.";
        };
    }

    public String xuLyLenh(String lenhTho, BoPhanTichVanBan boPhanTich) throws NgoaiLeLenhKhongHopLe {
        return xuLyLenh(lenhTho, boPhanTich, null);
    }

    private List<String> tachThamSo(String chuoiTho) {
        List<String> danhSach = new ArrayList<>();
        Matcher boKhop = BIEU_THUC_TACH_THAM_SO.matcher(chuoiTho);
        while (boKhop.find()) {
            if (boKhop.group(1) != null) {
                danhSach.add(boKhop.group(1));
            } else if (boKhop.group(2) != null) {
                danhSach.add(boKhop.group(2));
            } else {
                danhSach.add(boKhop.group(3));
            }
        }
        return danhSach;
    }

    private String xuLyPhanTich(List<String> thamSo, String lenhTho, BoPhanTichVanBan boPhanTich)
            throws NgoaiLeLenhKhongHopLe {
        if (boPhanTich == null) {
            throw new IllegalArgumentException("Bộ phân tích văn bản không được null");
        }
        if (thamSo.size() < 2) {
            throw new NgoaiLeLenhKhongHopLe(
                    "Lệnh PHAN_TICH yêu cầu đường dẫn tệp: PHAN_TICH <đường_dẫn> [topN]", lenhTho);
        }

        String chuoiDuongDan;
        int topN = 10;

        if (thamSo.size() == 2) {
            chuoiDuongDan = thamSo.get(1);
        } else if (thamSo.size() == 3) {
            chuoiDuongDan = thamSo.get(1);
            try {
                topN = Integer.parseInt(thamSo.get(2));
            } catch (NumberFormatException e) {
                throw new NgoaiLeLenhKhongHopLe(
                        "Tham số topN phải là số nguyên dương: " + thamSo.get(2), lenhTho);
            }
            if (topN <= 0) {
                throw new NgoaiLeLenhKhongHopLe(
                        "Tham số topN phải là số nguyên dương (> 0): " + topN, lenhTho);
            }
        } else {
            String thamSoCuoi = thamSo.get(thamSo.size() - 1);
            boolean laSoNguyen = false;
            int giaTriTopN = 10;
            try {
                giaTriTopN = Integer.parseInt(thamSoCuoi);
                laSoNguyen = true;
            } catch (NumberFormatException ignored) {
            }

            if (laSoNguyen && giaTriTopN > 0) {
                topN = giaTriTopN;
                chuoiDuongDan = String.join(" ", thamSo.subList(1, thamSo.size() - 1));
            } else {
                chuoiDuongDan = String.join(" ", thamSo.subList(1, thamSo.size()));
            }
        }

        if (chuoiDuongDan.trim().isEmpty()) {
            throw new NgoaiLeLenhKhongHopLe("Đường dẫn tệp không được để trống", lenhTho);
        }

        try {
            ThongKeTep thongKe = boPhanTich.phanTich(Path.of(chuoiDuongDan.trim()), topN);
            return dinhDangThongKeTep(thongKe);
        } catch (NgoaiLeXuLyTep e) {
            return "[LỖI] " + e.getMessage();
        }
    }

    private String dinhDangThongKeTep(ThongKeTep thongKe) {
        StringBuilder boDem = new StringBuilder();
        boDem.append(String.format("""
                ======================================================================
                BẢNG THỐNG KÊ PHÂN TÍCH VĂN BẢN
                ======================================================================
                Tệp phân tích       : %s
                Tổng số từ          : %d
                Tổng số câu         : %d
                Độ dài câu TB       : %.2f từ/câu
                ----------------------------------------------------------------------
                TOP %d TỪ XUẤT HIỆN NHIỀU NHẤT:
                %-6s | %-30s | %-10s
                ----------------------------------------------------------------------
                """,
                thongKe.tenTep(),
                thongKe.tongSoTu(),
                thongKe.thongKeCau().soCau(),
                thongKe.thongKeCau().doDaiTrungBinh(),
                thongKe.tuPhoBienNhat().size(),
                "STT", "Từ", "Số lần"));

        if (thongKe.tuPhoBienNhat().isEmpty()) {
            boDem.append("(Không có từ nào)\n");
        } else {
            int thuTu = 1;
            for (ThongKeTu muc : thongKe.tuPhoBienNhat()) {
                boDem.append(String.format("%-6d | %-30s | %-10d\n", thuTu++, muc.tu(), muc.soLan()));
            }
        }
        boDem.append("======================================================================\n");
        return boDem.toString();
    }

    private String xuLySoSanh(List<String> thamSo, String lenhTho, BoPhanTichVanBan boPhanTich)
            throws NgoaiLeLenhKhongHopLe {
        if (thamSo.size() < 3) {
            throw new NgoaiLeLenhKhongHopLe(
                    "Lệnh SO_SANH yêu cầu hai đường dẫn tệp: SO_SANH <tệp_1> <tệp_2>", lenhTho);
        }

        String duongDan1 = thamSo.get(1).trim();
        String duongDan2 = thamSo.get(2).trim();

        if (duongDan1.isEmpty() || duongDan2.isEmpty()) {
            throw new NgoaiLeLenhKhongHopLe("Đường dẫn tệp không được để trống", lenhTho);
        }

        BoPhanTichVanBan boPhanTichDung = (boPhanTich != null) ? boPhanTich : new BoPhanTichVanBan();
        try {
            KetQuaSoSanh ketQua = boPhanTichDung.soSanhTep(Path.of(duongDan1), Path.of(duongDan2));
            return dinhDangKetQuaSoSanh(ketQua, duongDan1, duongDan2);
        } catch (NgoaiLeXuLyTep e) {
            return "[LỖI] " + e.getMessage();
        }
    }

    private String dinhDangKetQuaSoSanh(KetQuaSoSanh ketQua, String tep1, String tep2) {
        String tenTep1 = Path.of(tep1).getFileName() != null ? Path.of(tep1).getFileName().toString() : tep1;
        String tenTep2 = Path.of(tep2).getFileName() != null ? Path.of(tep2).getFileName().toString() : tep2;

        StringBuilder boDem = new StringBuilder();
        boDem.append(String.format("""
                ======================================================================
                BẢNG SO SÁNH TỪ VỰNG HAI TỆP VĂN BẢN
                ======================================================================
                Tệp 1               : %s
                Tệp 2               : %s
                Số từ chung         : %d từ
                Số từ riêng tệp 1   : %d từ
                Số từ riêng tệp 2   : %d từ
                Tỉ lệ tương đồng    : %.2f%% (chỉ số Jaccard)
                ----------------------------------------------------------------------
                """,
                tenTep1,
                tenTep2,
                ketQua.tuChung().size(),
                ketQua.tuRiengTep1().size(),
                ketQua.tuRiengTep2().size(),
                ketQua.tiLeTuongDong() * 100.0
        ));

        boDem.append(String.format("TỪ CHUNG XUẤT HIỆN Ở CẢ HAI TỆP (%d từ):\n", ketQua.tuChung().size()));
        if (ketQua.tuChung().isEmpty()) {
            boDem.append("  (Không có từ chung nào)\n");
        } else {
            boDem.append("  ").append(String.join(", ", ketQua.tuChung())).append("\n");
        }

        boDem.append("----------------------------------------------------------------------\n");
        boDem.append(String.format("TỪ RIÊNG CHỈ CÓ Ở TỆP 1: %s (%d từ):\n", tenTep1, ketQua.tuRiengTep1().size()));
        if (ketQua.tuRiengTep1().isEmpty()) {
            boDem.append("  (Không có từ riêng nào)\n");
        } else {
            boDem.append("  ").append(String.join(", ", ketQua.tuRiengTep1())).append("\n");
        }

        boDem.append("----------------------------------------------------------------------\n");
        boDem.append(String.format("TỪ RIÊNG CHỈ CÓ Ở TỆP 2: %s (%d từ):\n", tenTep2, ketQua.tuRiengTep2().size()));
        if (ketQua.tuRiengTep2().isEmpty()) {
            boDem.append("  (Không có từ riêng nào)\n");
        } else {
            boDem.append("  ").append(String.join(", ", ketQua.tuRiengTep2())).append("\n");
        }

        boDem.append("======================================================================\n");
        return boDem.toString();
    }

    private String xuLyDoHieuNang(List<String> thamSo, String lenhTho,
                                  BoPhanTichVanBan boPhanTich, BoPhanTichSongSong boPhanTichSongSong)
            throws NgoaiLeLenhKhongHopLe {
        if (thamSo.size() < 2) {
            throw new NgoaiLeLenhKhongHopLe(
                    "Lệnh BENCHMARK yêu cầu ít nhất một đường dẫn tệp: BENCHMARK <tệp_1> [tệp_2] ...", lenhTho);
        }

        List<Path> danhSachDuongDan = new ArrayList<>();
        for (int i = 1; i < thamSo.size(); i++) {
            String muc = thamSo.get(i).trim();
            if (!muc.isEmpty()) {
                danhSachDuongDan.add(Path.of(muc));
            }
        }

        if (danhSachDuongDan.isEmpty()) {
            throw new NgoaiLeLenhKhongHopLe("Lệnh BENCHMARK yêu cầu ít nhất một đường dẫn tệp", lenhTho);
        }

        boolean dongSauKhiDung = false;
        BoPhanTichSongSong boPhanTichDung = boPhanTichSongSong;
        if (boPhanTichDung == null) {
            BoPhanTichVanBan boVanBan = (boPhanTich != null) ? boPhanTich : new BoPhanTichVanBan();
            boPhanTichDung = new BoPhanTichSongSong(
                    Executors.newFixedThreadPool(Math.max(1, Runtime.getRuntime().availableProcessors())),
                    boVanBan);
            dongSauKhiDung = true;
        }

        try {
            KetQuaDoHieuNang ketQua = boPhanTichDung.chayDoHieuNang(danhSachDuongDan);
            return dinhDangKetQuaDoHieuNang(ketQua, danhSachDuongDan.size());
        } catch (NgoaiLeXuLyTep e) {
            return "[LỖI] " + e.getMessage();
        } finally {
            if (dongSauKhiDung) {
                boPhanTichDung.tatBeLuong();
            }
        }
    }

    private String dinhDangKetQuaDoHieuNang(KetQuaDoHieuNang ketQua, int soLuongTep) {
        StringBuilder boDem = new StringBuilder();
        boDem.append(String.format("""
                ======================================================================
                BẢNG SO SÁNH HIỆU NĂNG (BENCHMARK)
                ======================================================================
                Số lượng tệp xử lý  : %d
                Thời gian tuần tự   : %d ms
                Thời gian song song : %d ms
                Hệ số tăng tốc      : %.2fx
                Đánh giá            : %s
                ======================================================================
                """,
                soLuongTep,
                ketQua.thoiGianTuanTuMs(),
                ketQua.thoiGianSongSongMs(),
                ketQua.heSoTangToc(),
                ketQua.laSongSongNhanhHon()
                        ? "Xử lý song song nhanh hơn tuần tự"
                        : "Xử lý tuần tự nhanh hơn hoặc tương đương (tệp nhỏ)")
        );
        return boDem.toString();
    }
}
