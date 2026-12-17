package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;

public record KetQuaDoHieuNang(
        long thoiGianTuanTuMs,
        long thoiGianSongSongMs,
        double heSoTangToc
) implements Serializable {

    public boolean laSongSongNhanhHon() {
        return thoiGianSongSongMs < thoiGianTuanTuMs;
    }
}
