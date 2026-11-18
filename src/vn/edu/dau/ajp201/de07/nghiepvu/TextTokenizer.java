package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Tiện ích tách từ và chuẩn hóa chuỗi văn bản tiếng Việt.
 * Chuẩn hóa Unicode dựng sẵn NFC và giữ lại các từ có gạch nối hoặc số (COVID-19, 4.0).
 * Phục vụ chức năng: F03 (Đọc tệp văn bản và tách từ).
 */
public class TextTokenizer {

    /**
     * Biểu thức chính quy nhận diện từ tiếng Việt:
     * - Bao gồm chữ cái Unicode (\p{L}) và chữ số (\p{N})
     * - Cho phép dấu gạch nối (-) hoặc dấu chấm (.) nằm bên trong từ (ví dụ: COVID-19, 4.0, AI-driven)
     */
    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}\\p{N}]+(?:[-.][\\p{L}\\p{N}]+)*");

    public TextTokenizer() {
    }

    /**
     * Chuẩn hóa chuỗi ký tự sang chuẩn Unicode NFC.
     * Trả về chuỗi rỗng nếu đầu vào là null hoặc rỗng.
     *
     * @param text Chuỗi văn bản cần chuẩn hóa
     * @return Chuỗi đã chuẩn hóa theo NFC
     */
    public String normalizeUnicode(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFC);
    }

    /**
     * Tách một dòng văn bản thành luồng các từ tiếng Việt đã chuẩn hóa chữ thường.
     *
     * @param line Dòng văn bản
     * @return Luồng các từ viết thường
     */
    public Stream<String> tokenizeWords(String line) {
        if (line == null || line.trim().isEmpty()) {
            return Stream.empty();
        }
        String normalized = normalizeUnicode(line);
        return WORD_PATTERN.matcher(normalized)
                .results()
                .map(MatchResult::group)
                .map(String::toLowerCase);
    }

    /**
     * Đọc tệp văn bản UTF-8 và tách thành danh sách các từ đã chuẩn hóa NFC và chữ thường.
     * Sử dụng Files.lines trong khối try-with-resources kết hợp với Stream và flatMap.
     *
     * @param filePath Đường dẫn tệp văn bản
     * @return Danh sách các từ tiếng Việt đã chuẩn hóa
     * @throws FileProcessingException nếu tệp không tồn tại, đường dẫn rỗng hoặc có lỗi I/O
     */
    public List<String> tokenizeFile(Path filePath) throws FileProcessingException {
        if (filePath == null || filePath.toString().trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp không được rỗng hoặc null", filePath);
        }
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new FileProcessingException("Tệp không tồn tại hoặc không phải là tệp thông thường: " + filePath, filePath);
        }

        try (Stream<String> lines = Files.lines(filePath, StandardCharsets.UTF_8)) {
            return lines
                    .map(this::normalizeUnicode)
                    .flatMap(this::tokenizeWords)
                    .toList();
        } catch (IOException e) {
            throw new FileProcessingException("Lỗi khi đọc tệp văn bản: " + filePath, filePath, e);
        }
    }

    /**
     * Đọc tệp văn bản UTF-8 từ đường dẫn chuỗi và tách từ.
     *
     * @param filePath Đường dẫn tệp dưới dạng chuỗi
     * @return Danh sách các từ tiếng Việt đã chuẩn hóa
     * @throws FileProcessingException nếu đường dẫn rỗng, tệp không tồn tại hoặc có lỗi I/O
     */
    public List<String> tokenizeFile(String filePath) throws FileProcessingException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp không được rỗng hoặc null");
        }
        return tokenizeFile(Path.of(filePath));
    }
}