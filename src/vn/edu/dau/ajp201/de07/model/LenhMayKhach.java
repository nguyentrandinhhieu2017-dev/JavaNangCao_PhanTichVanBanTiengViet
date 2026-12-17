package vn.edu.dau.ajp201.de07.model;

import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeLenhKhongHopLe;

public enum LenhMayKhach {
    PHAN_TICH,
    SO_SANH,
    BENCHMARK,
    THOAT;

    public static LenhMayKhach tuChuoi(String chuoiLenh) throws NgoaiLeLenhKhongHopLe {
        if (chuoiLenh == null || chuoiLenh.trim().isEmpty()) {
            throw new NgoaiLeLenhKhongHopLe("Tên lệnh không được để trống hoặc rỗng", chuoiLenh);
        }
        String lenhChuanHoa = chuoiLenh.trim().toUpperCase();
        try {
            return LenhMayKhach.valueOf(lenhChuanHoa);
        } catch (IllegalArgumentException e) {
            throw new NgoaiLeLenhKhongHopLe("Lệnh không hợp lệ hoặc không được hỗ trợ: " + chuoiLenh.trim(), chuoiLenh);
        }
    }
}
