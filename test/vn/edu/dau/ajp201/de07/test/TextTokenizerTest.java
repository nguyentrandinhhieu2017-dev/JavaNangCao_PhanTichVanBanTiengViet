package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.nghiepvu.TextTokenizer;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cho chức năng F03 (TextTokenizer: Đọc tệp UTF-8 và tách từ).
 * Tuân thủ quy trình TDD trong .agent/workflows/tdd.md và quy tắc ajp201-rules.md.
 */
public class TextTokenizerTest {

    private TextTokenizer tokenizer;

    @BeforeEach
    void setUp() {
        tokenizer = new TextTokenizer();
    }

    @Test
    @DisplayName("F03-01: Đường dẫn rỗng hoặc tệp không tồn tại phải ném FileProcessingException")
    void testTokenizeFile_invalidPath_throwsFileProcessingException() {
        // Đường dẫn null
        assertThrows(FileProcessingException.class, () -> tokenizer.tokenizeFile((Path) null),
                "Đường dẫn Path null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> tokenizer.tokenizeFile((String) null),
                "Đường dẫn String null phải ném FileProcessingException");

        // Đường dẫn rỗng hoặc toàn khoảng trắng
        assertThrows(FileProcessingException.class, () -> tokenizer.tokenizeFile(""),
                "Đường dẫn rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> tokenizer.tokenizeFile("   "),
                "Đường dẫn khoảng trắng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> tokenizer.tokenizeFile(Path.of("")),
                "Path rỗng phải ném FileProcessingException");

        // Tệp không tồn tại
        Path nonExistent = Path.of("data/file_khong_ton_tai_123456.txt");
        assertThrows(FileProcessingException.class, () -> tokenizer.tokenizeFile(nonExistent),
                "Tệp không tồn tại phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F03-02: Tệp rỗng hoặc chỉ chứa khoảng trắng/dấu câu trả về danh sách rỗng")
    void testTokenizeFile_emptyOrOnlyPunctuation_returnsEmptyList(@TempDir Path tempDir) throws IOException, FileProcessingException {
        // Tệp rỗng 0 byte
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.createFile(emptyFile);
        List<String> emptyWords = tokenizer.tokenizeFile(emptyFile);
        assertNotNull(emptyWords);
        assertTrue(emptyWords.isEmpty(), "Tệp rỗng 0 byte phải trả về danh sách rỗng");

        // Tệp chỉ chứa khoảng trắng và xuống dòng
        Path whitespaceFile = tempDir.resolve("whitespace.txt");
        Files.writeString(whitespaceFile, "   \n\t  \r\n   ", StandardCharsets.UTF_8);
        List<String> wsWords = tokenizer.tokenizeFile(whitespaceFile);
        assertNotNull(wsWords);
        assertTrue(wsWords.isEmpty(), "Tệp chỉ chứa khoảng trắng phải trả về danh sách rỗng");

        // Tệp chỉ chứa dấu câu và ký tự phân cách
        Path punctFile = tempDir.resolve("punctuation.txt");
        Files.writeString(punctFile, "!@#$,.? -- ;: () ... «» [] {}", StandardCharsets.UTF_8);
        List<String> punctWords = tokenizer.tokenizeFile(punctFile);
        assertNotNull(punctWords);
        assertTrue(punctWords.isEmpty(), "Tệp chỉ chứa dấu câu phải trả về danh sách rỗng");
    }

    @Test
    @DisplayName("F03-03: Chuẩn hóa Unicode tiếng Việt NFC và NFD cho ra các từ giống hệt nhau")
    void testTokenizeFile_unicodeNormalization_nfcAndNfd(@TempDir Path tempDir) throws IOException, FileProcessingException {
        // Kiểm tra với 2 tệp mẫu trong thư mục data/: vanban1_nfc.txt và vanban2_nfd.txt
        Path pathNfc = Path.of("data/vanban1_nfc.txt");
        Path pathNfd = Path.of("data/vanban2_nfd.txt");

        assertTrue(Files.exists(pathNfc), "Tệp data/vanban1_nfc.txt phải tồn tại");
        assertTrue(Files.exists(pathNfd), "Tệp data/vanban2_nfd.txt phải tồn tại");

        List<String> words1 = tokenizer.tokenizeFile(pathNfc);
        List<String> words2 = tokenizer.tokenizeFile(pathNfd);

        assertFalse(words1.isEmpty(), "vanban1_nfc.txt không được trả về rỗng");
        assertFalse(words2.isEmpty(), "vanban2_nfd.txt không được trả về rỗng");

        // Mọi từ trong cả 2 danh sách bắt buộc phải ở chuẩn NFC
        for (String w : words1) {
            assertTrue(Normalizer.isNormalized(w, Normalizer.Form.NFC),
                    "Từ trong văn bản 1 phải ở dạng chuẩn NFC: " + w);
        }
        for (String w : words2) {
            assertTrue(Normalizer.isNormalized(w, Normalizer.Form.NFC),
                    "Từ trong văn bản 2 phải ở dạng chuẩn NFC: " + w);
        }

        // Kiểm tra với cùng một câu văn bản được lưu ở 2 định dạng NFC và NFD
        String textNfc = "Đại học Kiến trúc Đà Nẵng đào tạo kỹ sư công nghệ thông tin chất lượng cao.";
        String textNfd = Normalizer.normalize(textNfc, Normalizer.Form.NFD);

        assertNotEquals(textNfc, textNfd, "Chuỗi NFC và NFD ban đầu phải có chuỗi byte khác nhau");

        Path synNfc = tempDir.resolve("syn_nfc.txt");
        Path synNfd = tempDir.resolve("syn_nfd.txt");
        Files.writeString(synNfc, textNfc, StandardCharsets.UTF_8);
        Files.writeString(synNfd, textNfd, StandardCharsets.UTF_8);

        List<String> synWordsNfc = tokenizer.tokenizeFile(synNfc);
        List<String> synWordsNfd = tokenizer.tokenizeFile(synNfd);

        assertEquals(synWordsNfc, synWordsNfd,
                "Cùng nội dung ở dạng NFC và NFD sau khi tách từ phải cho ra danh sách từ giống hệt nhau");

        // Các từ chung giữa 2 tệp mẫu phải hoàn toàn trùng khớp ký tự Unicode
        Set<String> set1 = Set.copyOf(words1);
        Set<String> set2 = Set.copyOf(words2);
        assertTrue(set1.contains("tiếng") && set2.contains("tiếng"), "Cả 2 tệp đều phải chứa từ 'tiếng' chuẩn NFC");
        assertTrue(set1.contains("việt") && set2.contains("việt"), "Cả 2 tệp đều phải chứa từ 'việt' chuẩn NFC");
        assertTrue(set1.contains("đại") && set2.contains("đại"), "Cả 2 tệp đều phải chứa từ 'đại' chuẩn NFC");
        assertTrue(set1.contains("học") && set2.contains("học"), "Cả 2 tệp đều phải chứa từ 'học' chuẩn NFC");
    }

    @Test
    @DisplayName("F03-04: Từ chứa chữ số và dấu gạch nối (COVID-19, 4.0, AI-driven) được giữ nguyên vẹn")
    void testTokenizeFile_wordsWithDigitsAndHyphenPreserved(@TempDir Path tempDir) throws IOException, FileProcessingException {
        Path sampleFile = tempDir.resolve("special_words.txt");
        String content = "Trong thời kỳ COVID-19 và cách mạng 4.0, các ứng dụng AI-driven và AJP201 phát triển rất nhanh.";
        Files.writeString(sampleFile, content, StandardCharsets.UTF_8);

        List<String> words = tokenizer.tokenizeFile(sampleFile);

        assertTrue(words.contains("covid-19"), "Từ 'COVID-19' phải được giữ nguyên thành 'covid-19'");
        assertTrue(words.contains("4.0"), "Từ số '4.0' phải được giữ nguyên");
        assertTrue(words.contains("ai-driven"), "Từ 'AI-driven' phải được giữ nguyên thành 'ai-driven'");
        assertTrue(words.contains("ajp201"), "Từ 'AJP201' phải được chuyển thành 'ajp201'");
    }

    @Test
    @DisplayName("F03-05: Dòng cuối cùng của tệp không có ký tự xuống dòng vẫn đọc đủ từ")
    void testTokenizeFile_lastLineWithoutNewline_readsAllWords(@TempDir Path tempDir) throws IOException, FileProcessingException {
        Path noEndingNewlineFile = tempDir.resolve("no_newline.txt");
        // Ghi văn bản gồm 2 dòng, trong đó dòng 2 kết thúc không có \n
        String content = "Dòng thứ nhất có xuống dòng\nDòng cuối cùng không có xuống dòng";
        Files.writeString(noEndingNewlineFile, content, StandardCharsets.UTF_8);

        List<String> words = tokenizer.tokenizeFile(noEndingNewlineFile);

        // Kiểm tra tất cả các từ của dòng cuối cùng đều được đọc đủ
        List<String> expectedLastLineWords = List.of("dòng", "cuối", "cùng", "không", "có", "xuống", "dòng");
        for (String w : expectedLastLineWords) {
            assertTrue(words.contains(w), "Danh sách từ phải chứa từ ở dòng cuối: " + w);
        }
        assertEquals(13, words.size(), "Tổng số từ đọc được phải đúng 13 từ");
    }

    @Test
    @DisplayName("F03-06: normalizeUnicode chuẩn hóa đúng ký tự rỗng, null và NFD sang NFC")
    void testNormalizeUnicode() {
        assertEquals("", tokenizer.normalizeUnicode(null));
        assertEquals("", tokenizer.normalizeUnicode(""));
        assertEquals("", tokenizer.normalizeUnicode("   "));

        String nfc = "Tiếng Việt";
        String nfd = Normalizer.normalize(nfc, Normalizer.Form.NFD);
        assertEquals(nfc, tokenizer.normalizeUnicode(nfd));
        assertTrue(Normalizer.isNormalized(tokenizer.normalizeUnicode(nfd), Normalizer.Form.NFC));
    }

    @Test
    @DisplayName("F03-07: tokenizeWords tách dòng đơn thành luồng các từ chữ thường")
    void testTokenizeWords() {
        List<String> words = tokenizer.tokenizeWords("Đại dịch COVID-19! Kỷ nguyên số 4.0.")
                .toList();

        assertEquals(List.of("đại", "dịch", "covid-19", "kỷ", "nguyên", "số", "4.0"), words);
    }
}