package vn.edu.dau.ajp201.de07.model;

import vn.edu.dau.ajp201.de07.ngoaile.InvalidCommandException;

/**
 * Enum định nghĩa các lệnh giao thức máy khách gửi tới máy chủ.
 * Phục vụ chức năng: F14 (Giao thức lệnh văn bản: PHAN_TICH, SO_SANH, BENCHMARK, THOAT).
 */
public enum ClientCommand {
    PHAN_TICH,
    SO_SANH,
    BENCHMARK,
    THOAT;

    /**
     * Phân tích chuỗi lệnh thô từ client thành enum ClientCommand tương ứng.
     * Hỗ trợ không phân biệt chữ hoa/chữ thường và loại bỏ khoảng trắng thừa.
     *
     * @param raw Tên lệnh dạng chuỗi
     * @return ClientCommand tương ứng
     * @throws InvalidCommandException Nếu lệnh null, rỗng hoặc không hợp lệ
     */
    public static ClientCommand fromString(String raw) throws InvalidCommandException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidCommandException("Tên lệnh không được để trống hoặc null", raw);
        }
        String normalized = raw.trim().toUpperCase();
        try {
            return ClientCommand.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Lệnh không hợp lệ hoặc không được hỗ trợ: " + raw.trim(), raw);
        }
    }
}
