package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Bộ lọc từ dừng đọc danh mục từ tệp cấu hình hoặc danh sách mặc định.
 * Phục vụ chức năng mở rộng: F15* (Từ dừng: đọc từ tệp và lọc trước khi đếm).
 * Kỹ thuật:
 * - Chuẩn hóa NFC (java.text.Normalizer) và chữ thường (toLowerCase) để không phân biệt hoa/thường và dạng Unicode.
 * - Đọc tệp bằng Files.lines trong try-with-resources.
 * - Sử dụng Stream.filter kết hợp Predicate loại bỏ từ dừng nhanh chóng với HashSet O(1).
 */
public class StopWordFilter {

    /**
     * Danh mục từ dừng tiếng Việt thông dụng mặc định.
     */
    public static final Set<String> DEFAULT_STOP_WORDS = Set.of(
            "và", "của", "là", "các", "những", "trong", "cho", "với", "được", "có",
            "một", "này", "đó", "khi", "người", "đã", "sẽ", "thì", "về", "tại",
            "như", "nhưng", "mà", "ở", "bằng", "rất", "nhiều", "theo", "từ", "lại",
            "ra", "lên", "đến", "qua", "vào", "nếu", "thế", "vì", "do", "nữa",
            "đều", "hơn", "cũng", "bởi", "làm", "lúc", "cùng", "nên", "chỉ", "đang",
            "bị", "tự", "cả", "phải", "biết", "sự", "việc", "sau", "trước", "rồi",
            "đi", "họ", "chúng", "tôi", "bạn", "anh", "chị", "em", "ông", "bà",
            "nó", "ấy", "đây", "đâu", "sao", "ai", "gì", "nào", "mỗi", "mọi",
            "toàn", "bộ", "khác", "thêm", "nhất", "đầu", "cuối", "giữa"
    );

    private final Set<String> stopWords = new HashSet<>();

    /**
     * Khởi tạo bộ lọc từ dừng mặc định.
     * Tự động ưu tiên nạp từ data/stopwords_vi.txt hoặc data/stopwords.txt nếu tồn tại,
     * ngược lại sẽ nạp bộ từ dừng tiếng Việt mặc định.
     */
    public StopWordFilter() {
        Path pathVi = Path.of("data/stopwords_vi.txt");
        Path pathDefault = Path.of("data/stopwords.txt");

        boolean loaded = false;
        if (Files.exists(pathVi) && Files.isRegularFile(pathVi)) {
            try {
                loadFromFile(pathVi);
                loaded = true;
            } catch (FileProcessingException ignored) {
            }
        } else if (Files.exists(pathDefault) && Files.isRegularFile(pathDefault)) {
            try {
                loadFromFile(pathDefault);
                loaded = true;
            } catch (FileProcessingException ignored) {
            }
        }

        if (!loaded || stopWords.isEmpty()) {
            loadDefaultStopWords();
        }
    }

    /**
     * Khởi tạo bộ lọc với một tập từ dừng chỉ định.
     *
     * @param initialWords Tập hợp các từ dừng khởi tạo
     */
    public StopWordFilter(Set<String> initialWords) {
        if (initialWords != null) {
            initialWords.forEach(w -> {
                if (w != null && !w.trim().isEmpty()) {
                    stopWords.add(normalize(w));
                }
            });
        }
    }

    /**
     * Khởi tạo bộ lọc nạp trực tiếp từ tệp.
     *
     * @param stopWordsPath Đường dẫn tệp danh mục từ dừng
     * @throws FileProcessingException nếu tệp không tồn tại hoặc lỗi đọc tệp
     */
    public StopWordFilter(Path stopWordsPath) throws FileProcessingException {
        loadFromFile(stopWordsPath);
    }

    /**
     * Nạp lại danh mục từ dừng từ tệp văn bản UTF-8 bằng Files.lines trong try-with-resources.
     *
     * @param stopWordsPath Đường dẫn tệp danh mục từ dừng
     * @throws FileProcessingException nếu đường dẫn null, tệp không tồn tại hoặc có lỗi I/O
     */
    public void loadFromFile(Path stopWordsPath) throws FileProcessingException {
        if (stopWordsPath == null) {
            throw new FileProcessingException("Đường dẫn tệp từ dừng không được null", stopWordsPath);
        }
        if (!Files.exists(stopWordsPath) || !Files.isRegularFile(stopWordsPath)) {
            throw new FileProcessingException("Tệp từ dừng không tồn tại hoặc không phải là tệp: " + stopWordsPath, stopWordsPath);
        }

        Set<String> newWords = new HashSet<>();
        try (Stream<String> lineStream = Files.lines(stopWordsPath, StandardCharsets.UTF_8)) {
            lineStream.map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .map(this::normalize)
                    .forEach(newWords::add);
        } catch (IOException e) {
            throw new FileProcessingException("Lỗi I/O khi đọc tệp từ dừng: " + stopWordsPath, stopWordsPath, e);
        }

        this.stopWords.clear();
        this.stopWords.addAll(newWords);
    }

    /**
     * Quá tải loadFromFile từ chuỗi đường dẫn.
     */
    public void loadFromFile(String pathStr) throws FileProcessingException {
        if (pathStr == null || pathStr.trim().isEmpty()) {
            throw new FileProcessingException("Đường dẫn tệp từ dừng không được rỗng hoặc null");
        }
        loadFromFile(Path.of(pathStr.trim()));
    }

    /**
     * Nạp danh sách từ dừng mặc định.
     */
    public void loadDefaultStopWords() {
        this.stopWords.clear();
        for (String w : DEFAULT_STOP_WORDS) {
            this.stopWords.add(normalize(w));
        }
    }

    /**
     * Kiểm tra xem từ chỉ định có nằm trong danh mục từ dừng hay không.
     * Tự động chuẩn hóa chữ thường và Unicode NFC trước khi so sánh.
     *
     * @param word Từ cần kiểm tra
     * @return true nếu là từ dừng, ngược lại false
     */
    public boolean isStopWord(String word) {
        if (word == null) {
            return false;
        }
        String trimmed = word.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        return stopWords.contains(normalize(trimmed));
    }

    /**
     * Lọc luồng từ bằng Stream.filter kết hợp Predicate loại bỏ các từ dừng.
     *
     * @param words Luồng từ đầu vào
     * @return Luồng từ đã được loại bỏ toàn bộ từ dừng
     */
    public Stream<String> filter(Stream<String> words) {
        if (words == null) {
            return Stream.empty();
        }
        return words.filter(Predicate.not(this::isStopWord));
    }

    /**
     * Lấy tập hợp từ dừng hiện tại (bản sao chỉ đọc).
     */
    public Set<String> getStopWords() {
        return Collections.unmodifiableSet(stopWords);
    }

    /**
     * Trả về số lượng từ dừng đang có trong bộ lọc.
     */
    public int size() {
        return stopWords.size();
    }

    private String normalize(String word) {
        return Normalizer.normalize(word.trim(), Normalizer.Form.NFC).toLowerCase();
    }
}
