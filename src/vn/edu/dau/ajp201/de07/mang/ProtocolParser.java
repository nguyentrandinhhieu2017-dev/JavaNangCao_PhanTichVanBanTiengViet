package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.dongthoi.ParallelBatchAnalyzer;
import vn.edu.dau.ajp201.de07.model.BenchmarkResult;
import vn.edu.dau.ajp201.de07.model.ClientCommand;
import vn.edu.dau.ajp201.de07.model.ComparisonResult;
import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.nghiepvu.TextAnalyzer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;
import vn.edu.dau.ajp201.de07.ngoaile.InvalidCommandException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bộ định tuyến và phân tích lệnh giao thức văn bản phía máy chủ.
 * Áp dụng switch expression và enum ClientCommand.
 * Phục vụ chức năng: F14 (Giao thức lệnh văn bản: PHAN_TICH, SO_SANH, BENCHMARK, THOAT).
 */
public class ProtocolParser {

    public static final String DISCONNECT_SIGNAL = "TAM_BIET";
    private static final Pattern TOKEN_PATTERN = Pattern.compile("\"([^\"]*)\"|'([^']*)'|(\\S+)");

    public ProtocolParser() {
    }

    /**
     * Xử lý câu lệnh của khách và sinh phản hồi dạng văn bản.
     */
    public String processCommand(String rawCommand, TextAnalyzer analyzer, ParallelBatchAnalyzer batchAnalyzer)
            throws InvalidCommandException {
        if (rawCommand == null || rawCommand.trim().isEmpty()) {
            throw new InvalidCommandException("Chuỗi lệnh không được để trống hoặc null", rawCommand);
        }

        List<String> tokens = parseTokens(rawCommand.trim());
        if (tokens.isEmpty()) {
            throw new InvalidCommandException("Chuỗi lệnh không được để trống", rawCommand);
        }

        String commandName = tokens.get(0);
        ClientCommand command = ClientCommand.fromString(commandName);

        return switch (command) {
            case PHAN_TICH -> handlePhanTich(tokens, rawCommand, analyzer);
            case SO_SANH -> handleSoSanh(tokens, rawCommand, analyzer);
            case BENCHMARK -> handleBenchmark(tokens, rawCommand, analyzer, batchAnalyzer);
            case THOAT -> DISCONNECT_SIGNAL + ": Đã ngắt kết nối.";
        };
    }

    /**
     * Quá tải tiện ích xử lý câu lệnh chỉ cần TextAnalyzer.
     */
    public String processCommand(String rawCommand, TextAnalyzer analyzer) throws InvalidCommandException {
        return processCommand(rawCommand, analyzer, null);
    }

    private List<String> parseTokens(String raw) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(raw);
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                tokens.add(matcher.group(1));
            } else if (matcher.group(2) != null) {
                tokens.add(matcher.group(2));
            } else {
                tokens.add(matcher.group(3));
            }
        }
        return tokens;
    }

    private String handlePhanTich(List<String> tokens, String rawCommand, TextAnalyzer analyzer)
            throws InvalidCommandException {
        if (analyzer == null) {
            throw new IllegalArgumentException("TextAnalyzer không được null");
        }
        if (tokens.size() < 2) {
            throw new InvalidCommandException(
                    "Lệnh PHAN_TICH yêu cầu đường dẫn tệp: PHAN_TICH <đường_dẫn> [topN]", rawCommand);
        }

        String pathStr;
        int topN = 10;

        if (tokens.size() == 2) {
            pathStr = tokens.get(1);
        } else if (tokens.size() == 3) {
            pathStr = tokens.get(1);
            try {
                topN = Integer.parseInt(tokens.get(2));
            } catch (NumberFormatException e) {
                throw new InvalidCommandException(
                        "Tham số topN phải là số nguyên dương: " + tokens.get(2), rawCommand);
            }
            if (topN <= 0) {
                throw new InvalidCommandException(
                        "Tham số topN phải là số nguyên dương (> 0): " + topN, rawCommand);
            }
        } else {
            // tokens.size() > 3: Có thể đường dẫn chứa khoảng trắng không bọc ngoặc kép
            String lastToken = tokens.get(tokens.size() - 1);
            boolean isLastTokenInt = false;
            int parsedTopN = 10;
            try {
                parsedTopN = Integer.parseInt(lastToken);
                isLastTokenInt = true;
            } catch (NumberFormatException ignored) {
            }

            if (isLastTokenInt && parsedTopN > 0) {
                topN = parsedTopN;
                pathStr = String.join(" ", tokens.subList(1, tokens.size() - 1));
            } else {
                pathStr = String.join(" ", tokens.subList(1, tokens.size()));
            }
        }

        if (pathStr.trim().isEmpty()) {
            throw new InvalidCommandException("Đường dẫn tệp không được để trống", rawCommand);
        }

        try {
            FileStat stat = analyzer.analyze(Path.of(pathStr.trim()), topN);
            return formatFileStat(stat);
        } catch (FileProcessingException e) {
            return "[LỖI] " + e.getMessage();
        }
    }

    private String formatFileStat(FileStat stat) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("""
                ======================================================================
                BẢNG THỐNG KÊ PHÂN TÍCH VĂN BẢN
                ======================================================================
                Tệp phân tích       : %s
                Tổng số từ          : %d
                Tổng số câu         : %d
                Độ dài câu TB       : %.2f từ/câu
                ----------------------------------------------------------------------
                TOP %d TỪ XUẤT HIỆN NHIỀU NHẤT:
                %-6s | %-30s | %-10s
                ----------------------------------------------------------------------
                """,
                stat.fileName(),
                stat.totalWords(),
                stat.sentenceStat().sentenceCount(),
                stat.sentenceStat().averageLength(),
                stat.topWords().size(),
                "STT", "Từ", "Số lần"));

        if (stat.topWords().isEmpty()) {
            sb.append("(Không có từ nào)\n");
        } else {
            int rank = 1;
            for (WordStat ws : stat.topWords()) {
                sb.append(String.format("%-6d | %-30s | %-10d\n", rank++, ws.word(), ws.count()));
            }
        }
        sb.append("======================================================================\n");
        return sb.toString();
    }

    private String handleSoSanh(List<String> tokens, String rawCommand, TextAnalyzer analyzer)
            throws InvalidCommandException {
        if (tokens.size() < 3) {
            throw new InvalidCommandException(
                    "Lệnh SO_SANH yêu cầu hai đường dẫn tệp: SO_SANH <tệp_1> <tệp_2>", rawCommand);
        }

        String pathStr1 = tokens.get(1).trim();
        String pathStr2 = tokens.get(2).trim();

        if (pathStr1.isEmpty() || pathStr2.isEmpty()) {
            throw new InvalidCommandException("Đường dẫn tệp không được để trống", rawCommand);
        }

        TextAnalyzer analyzerToUse = (analyzer != null) ? analyzer : new TextAnalyzer();
        try {
            ComparisonResult result = analyzerToUse.compareFiles(Path.of(pathStr1), Path.of(pathStr2));
            return formatComparisonResult(result, pathStr1, pathStr2);
        } catch (FileProcessingException e) {
            return "[LỖI] " + e.getMessage();
        }
    }

    private String formatComparisonResult(ComparisonResult result, String file1, String file2) {
        String fileName1 = Path.of(file1).getFileName() != null ? Path.of(file1).getFileName().toString() : file1;
        String fileName2 = Path.of(file2).getFileName() != null ? Path.of(file2).getFileName().toString() : file2;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("""
                ======================================================================
                BẢNG SO SÁNH TỪ VỰNG HAI TỆP VĂN BẢN
                ======================================================================
                Tệp 1               : %s
                Tệp 2               : %s
                Số từ chung         : %d từ
                Số từ riêng tệp 1   : %d từ
                Số từ riêng tệp 2   : %d từ
                Tỉ lệ tương đồng    : %.2f%% (chỉ số Jaccard)
                ----------------------------------------------------------------------
                """,
                fileName1,
                fileName2,
                result.commonWords().size(),
                result.uniqueWordsFile1().size(),
                result.uniqueWordsFile2().size(),
                result.similarityRate() * 100.0
        ));

        // Mục từ chung
        sb.append(String.format("TỪ CHUNG XUẤT HIỆN Ở CẢ HAI TỆP (%d từ):\n", result.commonWords().size()));
        if (result.commonWords().isEmpty()) {
            sb.append("  (Không có từ chung nào)\n");
        } else {
            sb.append("  ").append(String.join(", ", result.commonWords())).append("\n");
        }

        // Mục từ riêng tệp 1
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("TỪ RIÊNG CHỈ CÓ Ở TỆP 1: %s (%d từ):\n", fileName1, result.uniqueWordsFile1().size()));
        if (result.uniqueWordsFile1().isEmpty()) {
            sb.append("  (Không có từ riêng nào)\n");
        } else {
            sb.append("  ").append(String.join(", ", result.uniqueWordsFile1())).append("\n");
        }

        // Mục từ riêng tệp 2
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("TỪ RIÊNG CHỈ CÓ Ở TỆP 2: %s (%d từ):\n", fileName2, result.uniqueWordsFile2().size()));
        if (result.uniqueWordsFile2().isEmpty()) {
            sb.append("  (Không có từ riêng nào)\n");
        } else {
            sb.append("  ").append(String.join(", ", result.uniqueWordsFile2())).append("\n");
        }

        sb.append("======================================================================\n");
        return sb.toString();
    }

    private String handleBenchmark(List<String> tokens, String rawCommand,
                                   TextAnalyzer analyzer, ParallelBatchAnalyzer batchAnalyzer)
            throws InvalidCommandException {
        if (tokens.size() < 2) {
            throw new InvalidCommandException(
                    "Lệnh BENCHMARK yêu cầu ít nhất một đường dẫn tệp: BENCHMARK <tệp_1> [tệp_2] ...", rawCommand);
        }

        List<Path> filePaths = new ArrayList<>();
        for (int i = 1; i < tokens.size(); i++) {
            String token = tokens.get(i).trim();
            if (!token.isEmpty()) {
                filePaths.add(Path.of(token));
            }
        }

        if (filePaths.isEmpty()) {
            throw new InvalidCommandException("Lệnh BENCHMARK yêu cầu ít nhất một đường dẫn tệp", rawCommand);
        }

        boolean closeAfterUse = false;
        ParallelBatchAnalyzer analyzerToUse = batchAnalyzer;
        if (analyzerToUse == null) {
            TextAnalyzer textAnalyzer = (analyzer != null) ? analyzer : new TextAnalyzer();
            analyzerToUse = new ParallelBatchAnalyzer(
                    Executors.newFixedThreadPool(Math.max(1, Runtime.getRuntime().availableProcessors())),
                    textAnalyzer);
            closeAfterUse = true;
        }

        try {
            BenchmarkResult result = analyzerToUse.runBenchmark(filePaths);
            return formatBenchmarkResult(result, filePaths.size());
        } catch (FileProcessingException e) {
            return "[LỖI] " + e.getMessage();
        } finally {
            if (closeAfterUse) {
                analyzerToUse.shutdown();
            }
        }
    }

    private String formatBenchmarkResult(BenchmarkResult result, int fileCount) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("""
                ======================================================================
                BẢNG SO SÁNH HIỆU NĂNG (BENCHMARK)
                ======================================================================
                Số lượng tệp xử lý  : %d
                Thời gian tuần tự   : %d ms
                Thời gian song song : %d ms
                Hệ số tăng tốc      : %.2fx
                Đánh giá            : %s
                ======================================================================
                """,
                fileCount,
                result.seqTimeMs(),
                result.parTimeMs(),
                result.speedup(),
                result.isParallelFaster()
                        ? "Xử lý song song nhanh hơn tuần tự"
                        : "Xử lý tuần tự nhanh hơn hoặc tương đương (tệp nhỏ)")
        );
        return sb.toString();
    }
}
