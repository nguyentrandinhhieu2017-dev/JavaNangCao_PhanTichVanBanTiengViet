package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.dongthoi.ParallelBatchAnalyzer;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.InvalidCommandException;

/**
 * Bộ định tuyến và phân tích lệnh giao thức văn bản phía máy chủ.
 * Áp dụng switch expression và enum ClientCommand.
 * Phục vụ chức năng: F14 (Giao thức lệnh văn bản: PHAN_TICH, SO_SANH, BENCHMARK, THOAT).
 */
public class ProtocolParser {

    public ProtocolParser() {
    }

    /**
     * Xử lý câu lệnh của khách và sinh phản hồi dạng văn bản.
     */
    public String processCommand(String rawCommand, TextAnalyzer analyzer, ParallelBatchAnalyzer batchAnalyzer)
            throws InvalidCommandException {
        throw new UnsupportedOperationException("Chưa triển khai");
    }
}
