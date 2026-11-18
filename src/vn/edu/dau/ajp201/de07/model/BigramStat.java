package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;

/**
 * Record lưu trữ tần suất của một cặp từ liền kề (bigram).
 * Phục vụ chức năng mở rộng: F16* (Thống kê cặp từ liền nhau).
 *
 * @param bigram Cặp 2 từ liền kề (ví dụ: "công nghệ")
 * @param count Số lần xuất hiện
 */
public record BigramStat(String bigram, int count) implements Serializable {
}
