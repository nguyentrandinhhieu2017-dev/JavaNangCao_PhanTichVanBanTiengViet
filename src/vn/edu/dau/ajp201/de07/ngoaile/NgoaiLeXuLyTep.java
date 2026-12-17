package vn.edu.dau.ajp201.de07.ngoaile;

import java.nio.file.Path;

public class NgoaiLeXuLyTep extends Exception {
    private final Path duongDanTep;

    public NgoaiLeXuLyTep(String thongBao) {
        super(thongBao);
        this.duongDanTep = null;
    }

    public NgoaiLeXuLyTep(String thongBao, Path duongDanTep) {
        super(thongBao);
        this.duongDanTep = duongDanTep;
    }

    public NgoaiLeXuLyTep(String thongBao, Throwable nguyenNhan) {
        super(thongBao, nguyenNhan);
        this.duongDanTep = null;
    }

    public NgoaiLeXuLyTep(String thongBao, Path duongDanTep, Throwable nguyenNhan) {
        super(thongBao, nguyenNhan);
        this.duongDanTep = duongDanTep;
    }

    public Path layDuongDanTep() {
        return duongDanTep;
    }
}
