package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;

/**
 * Record lưu trữ thông tin thống kê tần suất của một từ.
 * Phục vụ chức năng: F04 (Đếm tần suất từ), F05 (Lấy top-N từ nhiều nhất).
 *
 * @param word Từ được thống kê
 * @param count Số lần xuất hiện của từ
 */
public record WordStat(String word, int count) implements Serializable {
}
