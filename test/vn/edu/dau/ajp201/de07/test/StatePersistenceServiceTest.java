package vn.edu.dau.ajp201.de07.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.dau.ajp201.de07.luutru.StatePersistenceService;
import vn.edu.dau.ajp201.de07.model.FileStat;
import vn.edu.dau.ajp201.de07.model.SentenceStat;
import vn.edu.dau.ajp201.de07.model.WordStat;
import vn.edu.dau.ajp201.de07.ngoaile.FileProcessingException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị theo quy trình TDD cho chức năng F13 (StatePersistenceService:
 * Lưu và khôi phục trạng thái đối tượng nhị phân).
 * Kiểm tra:
 * - Lưu FileStat xuống tệp bằng ObjectOutputStream và đọc lại bằng ObjectInputStream khớp 100%
 * - Đọc tệp không tồn tại ném FileProcessingException
 * - Đọc tệp bị hỏng (corrupted / truncated) ném FileProcessingException
 * - Đường dẫn null/rỗng hoặc dữ liệu null ném FileProcessingException
 * - Tự động tạo thư mục cha khi lưu tệp vào thư mục con chưa tồn tại
 */
public class StatePersistenceServiceTest {

    private StatePersistenceService persistenceService;

    @BeforeEach
    void setUp() {
        persistenceService = new StatePersistenceService();
    }

    @Test
    @DisplayName("F13-01: Lưu FileStat xuống tệp và đọc lại cho ra dữ liệu khớp 100%")
    void testSaveAndLoadFileStat_matchesExactData(@TempDir Path tempDir) throws FileProcessingException {
        Path stateFile = tempDir.resolve("filestat.bin");
        List<WordStat> topWords = List.of(
                new WordStat("công nghệ", 25),
                new WordStat("thông tin", 20),
                new WordStat("đại học", 15)
        );
        SentenceStat sentenceStat = new SentenceStat(5, 14.5);
        FileStat originalStat = new FileStat("data/sample.txt", 72, topWords, sentenceStat);

        // Lưu trạng thái xuống tệp
        persistenceService.saveState(originalStat, stateFile);
        assertTrue(Files.exists(stateFile), "Tệp nhị phân phải tồn tại sau khi lưu");
        assertTrue(Files.isRegularFile(stateFile), "Tệp phải là file thông thường");

        // Đọc lại trạng thái từ tệp
        Object restoredObject = persistenceService.loadState(stateFile);
        assertNotNull(restoredObject, "Đối tượng khôi phục không được null");
        assertInstanceOf(FileStat.class, restoredObject, "Đối tượng khôi phục phải thuộc kiểu FileStat");

        FileStat restoredStat = (FileStat) restoredObject;
        assertEquals(originalStat, restoredStat, "Dữ liệu FileStat khôi phục phải khớp 100% với đối tượng gốc");
        assertEquals(originalStat.fileName(), restoredStat.fileName());
        assertEquals(originalStat.totalWords(), restoredStat.totalWords());
        assertEquals(originalStat.sentenceStat(), restoredStat.sentenceStat());
        assertEquals(originalStat.topWords(), restoredStat.topWords());
    }

    @Test
    @DisplayName("F13-02: Đọc tệp không tồn tại phải ném FileProcessingException")
    void testLoadState_nonExistentFile_throwsFileProcessingException(@TempDir Path tempDir) {
        Path nonExistent = tempDir.resolve("khong_ton_tai_9999.bin");
        assertThrows(FileProcessingException.class, () -> persistenceService.loadState(nonExistent),
                "Đọc tệp không tồn tại phải ném FileProcessingException");

        assertThrows(FileProcessingException.class, () -> persistenceService.loadState(nonExistent.toString()),
                "Đọc tệp String không tồn tại phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F13-03: Đọc tệp bị hỏng (corrupted / truncated) phải ném FileProcessingException")
    void testLoadState_corruptedFile_throwsFileProcessingException(@TempDir Path tempDir) throws IOException {
        // Tệp chứa byte rác không phải định dạng ObjectStream
        Path corruptedFile = tempDir.resolve("corrupted.bin");
        Files.write(corruptedFile, new byte[]{ 0x12, 0x34, 0x56, 0x78, (byte) 0x90, 0x22 });

        assertThrows(FileProcessingException.class, () -> persistenceService.loadState(corruptedFile),
                "Đọc tệp chứa byte rác phải ném FileProcessingException");

        // Tệp rỗng 0 byte
        Path emptyFile = tempDir.resolve("empty.bin");
        Files.createFile(emptyFile);
        assertThrows(FileProcessingException.class, () -> persistenceService.loadState(emptyFile),
                "Đọc tệp nhị phân rỗng 0 byte phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F13-04: saveState với đường dẫn null/rỗng hoặc dữ liệu null phải ném FileProcessingException")
    void testSaveState_nullOrEmpty_throwsFileProcessingException(@TempDir Path tempDir) {
        FileStat dummyStat = new FileStat("doc.txt", 10, List.of(), new SentenceStat(1, 10.0));
        Path validPath = tempDir.resolve("valid.bin");

        // Đường dẫn null
        assertThrows(FileProcessingException.class, () -> persistenceService.saveState(dummyStat, (Path) null),
                "saveState với Path null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> persistenceService.saveState(dummyStat, (String) null),
                "saveState với String null phải ném FileProcessingException");

        // Đường dẫn rỗng
        assertThrows(FileProcessingException.class, () -> persistenceService.saveState(dummyStat, Path.of("")),
                "saveState với Path rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> persistenceService.saveState(dummyStat, ""),
                "saveState với String rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> persistenceService.saveState(dummyStat, "   "),
                "saveState với String khoảng trắng phải ném FileProcessingException");

        // Dữ liệu null
        assertThrows(FileProcessingException.class, () -> persistenceService.saveState(null, validPath),
                "saveState với data null phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F13-05: loadState với đường dẫn null hoặc rỗng phải ném FileProcessingException")
    void testLoadState_nullOrEmpty_throwsFileProcessingException() {
        assertThrows(FileProcessingException.class, () -> persistenceService.loadState((Path) null),
                "loadState với Path null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> persistenceService.loadState((String) null),
                "loadState với String null phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> persistenceService.loadState(Path.of("")),
                "loadState với Path rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> persistenceService.loadState(""),
                "loadState với String rỗng phải ném FileProcessingException");
        assertThrows(FileProcessingException.class, () -> persistenceService.loadState("   "),
                "loadState với String khoảng trắng phải ném FileProcessingException");
    }

    @Test
    @DisplayName("F13-06: Tự động tạo thư mục cha khi đường dẫn lưu nằm trong các thư mục lồng nhau")
    void testSaveState_nestedDirectory_createsParentDirectories(@TempDir Path tempDir) throws FileProcessingException {
        Path nestedPath = tempDir.resolve("dir1").resolve("dir2").resolve("state.bin");
        WordStat wordStat = new WordStat("test", 100);

        persistenceService.saveState(wordStat, nestedPath);
        assertTrue(Files.exists(nestedPath), "Tệp trong thư mục lồng nhau phải được tạo thành công");

        Object loaded = persistenceService.loadState(nestedPath);
        assertEquals(wordStat, loaded, "Dữ liệu khôi phục từ thư mục lồng nhau phải khớp");
    }
}
