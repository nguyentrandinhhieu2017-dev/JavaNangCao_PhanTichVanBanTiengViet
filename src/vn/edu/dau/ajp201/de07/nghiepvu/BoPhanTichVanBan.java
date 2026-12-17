package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.KetQuaSoSanh;
import vn.edu.dau.ajp201.de07.model.ThongKeCapTu;
import vn.edu.dau.ajp201.de07.model.ThongKeCau;
import vn.edu.dau.ajp201.de07.model.ThongKeTep;
import vn.edu.dau.ajp201.de07.model.ThongKeTu;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class BoPhanTichVanBan {
    private final BoTachTu boTachTu;
    private final DichVuTanSuatTu dichVuTanSuatTu;
    private final DichVuPhanTichCau dichVuPhanTichCau;
    private final DichVuSoSanhTep dichVuSoSanhTep;
    private final BoLocTuDung boLocTuDung;
    private final DichVuCapTu dichVuCapTu;

    public BoPhanTichVanBan() {
        this(new BoTachTu(), new DichVuTanSuatTu(), new DichVuPhanTichCau(),
                new DichVuSoSanhTep(), new BoLocTuDung(), new DichVuCapTu());
    }

    public BoPhanTichVanBan(BoTachTu boTachTu,
                            DichVuTanSuatTu dichVuTanSuatTu,
                            DichVuPhanTichCau dichVuPhanTichCau,
                            DichVuSoSanhTep dichVuSoSanhTep,
                            BoLocTuDung boLocTuDung,
                            DichVuCapTu dichVuCapTu) {
        this.boTachTu = boTachTu;
        this.dichVuTanSuatTu = dichVuTanSuatTu;
        this.dichVuPhanTichCau = dichVuPhanTichCau;
        this.dichVuSoSanhTep = dichVuSoSanhTep;
        this.boLocTuDung = boLocTuDung;
        this.dichVuCapTu = dichVuCapTu;
    }

    public ThongKeTep phanTich(Path duongDanTep, int topN, boolean dungTuDung) throws NgoaiLeXuLyTep {
        if (duongDanTep == null || duongDanTep.toString().trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null", duongDanTep);
        }
        if (!Files.exists(duongDanTep) || !Files.isRegularFile(duongDanTep)) {
            throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không phải là tệp thông thường: " + duongDanTep, duongDanTep);
        }

        List<String> danhSachDong;
        try (Stream<String> luongDong = Files.lines(duongDanTep, StandardCharsets.UTF_8)) {
            danhSachDong = luongDong.toList();
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Lỗi khi đọc tệp văn bản: " + duongDanTep, duongDanTep, e);
        }

        ThongKeCau thongKeCau = dichVuPhanTichCau.phanTichCau(danhSachDong);

        List<String> tatCaTu = danhSachDong.stream()
                .flatMap(boTachTu::tachTu)
                .toList();

        int tongSoTu = tatCaTu.size();

        Stream<String> luongTu = tatCaTu.stream();
        if (dungTuDung && boLocTuDung != null) {
            luongTu = boLocTuDung.loc(luongTu);
        }

        Map<String, Integer> bangTanSuat = dichVuTanSuatTu.demTanSuatTu(luongTu);
        List<ThongKeTu> tuPhoBienNhat = dichVuTanSuatTu.layTopN(bangTanSuat, topN);
        String tenTep = duongDanTep.getFileName() != null ? duongDanTep.getFileName().toString() : duongDanTep.toString();

        return new ThongKeTep(tenTep, tongSoTu, tuPhoBienNhat, thongKeCau);
    }

    public ThongKeTep phanTich(Path duongDanTep, int topN) throws NgoaiLeXuLyTep {
        return phanTich(duongDanTep, topN, false);
    }

    public ThongKeTep phanTich(String duongDanTep, int topN, boolean dungTuDung) throws NgoaiLeXuLyTep {
        if (duongDanTep == null || duongDanTep.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null");
        }
        return phanTich(Path.of(duongDanTep), topN, dungTuDung);
    }

    public KetQuaSoSanh soSanhTep(Path tep1, Path tep2) throws NgoaiLeXuLyTep {
        if (tep1 == null || tep1.toString().trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp 1 không được rỗng hoặc null", tep1);
        }
        if (tep2 == null || tep2.toString().trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp 2 không được rỗng hoặc null", tep2);
        }
        if (!Files.exists(tep1) || !Files.isRegularFile(tep1)) {
            throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không phải là tệp thông thường: " + tep1, tep1);
        }
        if (!Files.exists(tep2) || !Files.isRegularFile(tep2)) {
            throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không phải là tệp thông thường: " + tep2, tep2);
        }

        List<String> tuTep1 = boTachTu.tachTuTuTep(tep1);
        List<String> tuTep2 = boTachTu.tachTuTuTep(tep2);

        Map<String, Integer> tanSuat1 = dichVuTanSuatTu.demTanSuatTu(tuTep1.stream());
        Map<String, Integer> tanSuat2 = dichVuTanSuatTu.demTanSuatTu(tuTep2.stream());

        return dichVuSoSanhTep.soSanh(tanSuat1, tanSuat2);
    }

    public KetQuaSoSanh soSanh(Path tep1, Path tep2) throws NgoaiLeXuLyTep {
        return soSanhTep(tep1, tep2);
    }

    public KetQuaSoSanh soSanhTep(String tep1, String tep2) throws NgoaiLeXuLyTep {
        if (tep1 == null || tep1.trim().isEmpty() || tep2 == null || tep2.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null");
        }
        return soSanhTep(Path.of(tep1.trim()), Path.of(tep2.trim()));
    }

    public List<ThongKeCapTu> phanTichCapTu(Path duongDanTep, int topN) throws NgoaiLeXuLyTep {
        if (duongDanTep == null || duongDanTep.toString().trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null", duongDanTep);
        }
        if (!Files.exists(duongDanTep) || !Files.isRegularFile(duongDanTep)) {
            throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không phải là tệp thông thường: " + duongDanTep, duongDanTep);
        }

        List<String> danhSachTu = boTachTu.tachTuTuTep(duongDanTep);
        Map<String, Integer> bangCapTu = dichVuCapTu.trichXuatCapTu(danhSachTu);
        return dichVuCapTu.layTopCapTu(bangCapTu, topN);
    }

    public List<ThongKeCapTu> phanTichCapTu(String duongDanTep, int topN) throws NgoaiLeXuLyTep {
        if (duongDanTep == null || duongDanTep.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null");
        }
        return phanTichCapTu(Path.of(duongDanTep.trim()), topN);
    }

    public BoTachTu layBoTachTu() {
        return boTachTu;
    }

    public DichVuTanSuatTu layDichVuTanSuatTu() {
        return dichVuTanSuatTu;
    }

    public DichVuPhanTichCau layDichVuPhanTichCau() {
        return dichVuPhanTichCau;
    }

    public DichVuSoSanhTep layDichVuSoSanhTep() {
        return dichVuSoSanhTep;
    }

    public BoLocTuDung layBoLocTuDung() {
        return boLocTuDung;
    }

    public DichVuCapTu layDichVuCapTu() {
        return dichVuCapTu;
    }
}
