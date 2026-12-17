package vn.edu.dau.ajp201.de07.luutru;

import vn.edu.dau.ajp201.de07.model.ThongKeTep;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class BoXuatCsv {
    private static final String DAU_PHAN_CACH_CSV = ",";
    private static final String KY_TU_BOM_UTF8 = "\uFEFF";
    private static final String TIEU_DE_TU_PHO_BIEN = "STT,Từ,Số lần";

    public BoXuatCsv() {
    }

    public void xuatThongKeTu(List<ThongKeTu> danhSachThongKe, Path duongDanXuat) throws NgoaiLeXuLyTep {
        kiemTraDuongDan(duongDanXuat);
        if (danhSachThongKe == null) {
            throw new NgoaiLeXuLyTep("Danh sách dữ liệu từ thống kê không được null", duongDanXuat);
        }

        chuanBiThuMucCha(duongDanXuat);

        try (BufferedWriter boGhi = Files.newBufferedWriter(duongDanXuat, StandardCharsets.UTF_8)) {
            boGhi.write(KY_TU_BOM_UTF8);
            boGhi.write(TIEU_DE_TU_PHO_BIEN);
            boGhi.newLine();

            int thuTu = 1;
            for (ThongKeTu thongKe : danhSachThongKe) {
                if (thongKe != null) {
                    boGhi.write(thuTu++ + DAU_PHAN_CACH_CSV + thoatKyTuCsv(thongKe.tu()) + DAU_PHAN_CACH_CSV + thongKe.soLan());
                    boGhi.newLine();
                }
            }
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Lỗi vào ra khi xuất dữ liệu ra tệp CSV: " + duongDanXuat, duongDanXuat, e);
        }
    }

    public void xuatThongKeTu(List<ThongKeTu> danhSachThongKe, String duongDanXuat) throws NgoaiLeXuLyTep {
        if (duongDanXuat == null || duongDanXuat.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp CSV không được rỗng hoặc null");
        }
        xuatThongKeTu(danhSachThongKe, Path.of(duongDanXuat.trim()));
    }

    public void xuatRaTep(ThongKeTep thongKe, Path duongDanXuat) throws NgoaiLeXuLyTep {
        xuatThongKeTep(thongKe, duongDanXuat);
    }

    public void xuatRaTep(ThongKeTep thongKe, String duongDanXuat) throws NgoaiLeXuLyTep {
        if (duongDanXuat == null || duongDanXuat.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp CSV không được rỗng hoặc null");
        }
        xuatRaTep(thongKe, Path.of(duongDanXuat.trim()));
    }

    public void xuatThongKeTep(ThongKeTep thongKe, Path duongDanXuat) throws NgoaiLeXuLyTep {
        kiemTraDuongDan(duongDanXuat);
        if (thongKe == null) {
            throw new NgoaiLeXuLyTep("Đối tượng thống kê tệp không được null", duongDanXuat);
        }

        List<ThongKeTu> danhSachTuXuat = (thongKe.tuPhoBienNhat() != null) ? thongKe.tuPhoBienNhat() : List.of();
        xuatThongKeTu(danhSachTuXuat, duongDanXuat);
    }

    public void xuatThongKeTep(ThongKeTep thongKe, String duongDanXuat) throws NgoaiLeXuLyTep {
        if (duongDanXuat == null || duongDanXuat.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp CSV không được rỗng hoặc null");
        }
        xuatThongKeTep(thongKe, Path.of(duongDanXuat.trim()));
    }

    private void kiemTraDuongDan(Path duongDanXuat) throws NgoaiLeXuLyTep {
        if (duongDanXuat == null || duongDanXuat.toString().trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp CSV không được rỗng hoặc null", duongDanXuat);
        }
    }

    private void chuanBiThuMucCha(Path duongDanXuat) throws NgoaiLeXuLyTep {
        try {
            Path thuMucCha = duongDanXuat.toAbsolutePath().getParent();
            if (thuMucCha != null && !Files.exists(thuMucCha)) {
                Files.createDirectories(thuMucCha);
            }
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Không thể tạo thư mục cha cho tệp CSV: " + duongDanXuat, duongDanXuat, e);
        }
    }

    private String thoatKyTuCsv(String giaTri) {
        if (giaTri == null) {
            return "";
        }
        if (giaTri.contains(DAU_PHAN_CACH_CSV) || giaTri.contains("\"") || giaTri.contains("\n") || giaTri.contains("\r")) {
            return "\"" + giaTri.replace("\"", "\"\"") + "\"";
        }
        return giaTri;
    }
}
