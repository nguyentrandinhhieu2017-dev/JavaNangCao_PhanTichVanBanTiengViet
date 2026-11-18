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
     *
     * @param raw Tên lệnh dạng chuỗi
     * @return ClientCommand tương ứng
     * @throws InvalidCommandException Nếu lệnh không hợp lệ
     */
    public static ClientCommand fromString(String raw) throws InvalidCommandException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
