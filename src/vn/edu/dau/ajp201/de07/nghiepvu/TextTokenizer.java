package vn.edu.dau.ajp201.de07.nghiepvu;

import java.util.stream.Stream;

/**
 * Tiện ích tách từ và chuẩn hóa chuỗi văn bản tiếng Việt.
 * Chuẩn hóa Unicode dựng sẵn NFC và giữ lại các từ có gạch nối hoặc số (COVID-19).
 * Phục vụ chức năng: F03 (Đọc tệp văn bản và tách từ).
 */
public class TextTokenizer {

    public TextTokenizer() {
    }

    /**
     * Chuẩn hóa chuỗi ký tự sang chuẩn Unicode NFC.
     */
    public String normalizeUnicode(String text) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }

    /**
     * Tách một dòng văn bản thành luồng các từ tiếng Việt đã chuẩn hóa chữ thường.
     */
    public Stream<String> tokenizeWords(String line) {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
