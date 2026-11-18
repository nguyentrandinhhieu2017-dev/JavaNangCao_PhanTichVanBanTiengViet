# Đề tài Đ07: Thống kê một hoặc nhiều tệp văn bản tiếng Việt qua mạng TCP

> **Học phần:** AJP201 — Lập trình Java nâng cao  
> **Nền tảng mục tiêu:** Java SE 21 (Temurin-21.0.13+9 LTS)  
> **Ràng buộc:** Chỉ dùng thư viện chuẩn JDK (`java.util`, `java.util.concurrent`, `java.net`, `java.io`, `java.nio`, `java.text`).

---

## 1. Cấu trúc thư mục dự án

```text
Phân tích văn bản tiếng Việt/
├── .agent/                            # Cấu hình & quy tắc cho AI Agent
│   ├── rules/
│   │   └── ajp201-rules.md            # Quy tắc phát triển AJP201 & Karpathy guidelines
│   └── workflows/
│       ├── tdd.md                     # Quy trình TDD (Red - Green - Refactor)
│       ├── systematic-debugging.md    # Quy trình gỡ lỗi hệ thống
│       ├── planning.md                # Quy trình lập kế hoạch nhiệm vụ
│       └── executing-plans.md         # Quy trình thực thi kế hoạch
├── .gitignore
├── README.md                          # Tài liệu hướng dẫn, kiến trúc và lệnh chạy
├── lib/                               # Thư viện ngoài cho kiểm thử
│   └── junit-platform-console-standalone.jar (v1.12.2)
├── data/                              # Dữ liệu thử nghiệm
│   ├── vanban1_nfc.txt                # Văn bản mẫu 1 (Unicode dựng sẵn NFC, số, từ gạch nối)
│   ├── vanban2_nfd.txt                # Văn bản mẫu 2 (Unicode tổ hợp NFD)
│   ├── vanban_so_sanh.txt             # Văn bản mẫu 3 phục vụ kiểm thử so sánh F11
│   └── stopwords.txt                  # Danh mục từ dừng tiếng Việt (F15*)
├── docs/                              # Tài liệu phân tích và thiết kế
│   ├── danh-sach-chuc-nang.md         # Bảng 16 chức năng chi tiết F01..F16
│   └── so-do/                         # 5 sơ đồ thiết kế hệ thống (.drawio & .drawio.png)
│       ├── 01-phan-ra-chuc-nang.drawio (.png)
│       ├── 02-kien-truc-cac-tang.drawio (.png)
│       ├── 03-so-do-lop-uml.drawio (.png)
│       ├── 04-so-do-tuan-tu.drawio (.png)
│       └── 05-luu-do-phan-loi.drawio (.png)
├── test/                              # Các kịch bản kiểm thử độc lập
│   └── vn/edu/dau/ajp201/de07/test/
│       ├── SampleJUnit5Test.java      # Kiểm thử mẫu JUnit 5
│       ├── TextAnalyzerTest.java
│       └── ParallelBenchmarkTest.java
└── src/                               # Mã nguồn Java theo kiến trúc phân tầng
    └── vn/edu/dau/ajp201/de07/
        ├── model/                     # Record DTO (WordStat, SentenceStat, FileStat,...) & Enum lệnh
        ├── nghiepvu/                  # Tầng nghiệp vụ độc lập Socket (Tokenizer, Freq, Sentences, Facade)
        ├── dongthoi/                  # Tầng xử lý đồng thời (ParallelBatchAnalyzer, ConcurrentHashMap)
        ├── luutru/                    # Tầng lưu trữ (CsvExporter, StatePersistenceService)
        ├── mang/                      # Tầng mạng TCP Server (AnalysisServer, ClientHandler, ProtocolParser)
        ├── giaodien/                  # Tầng giao diện khách Console UI (AnalysisClient, ClientNetworkHandler)
        └── ngoaile/                   # Tầng ngoại lệ tự định nghĩa (InvalidCommandException, FileProcessingException)
```

---

## 2. Hướng dẫn biên dịch và chạy bằng JDK 21

Do hệ thống có thể cài đặt nhiều phiên bản Java, các lệnh dưới đây sử dụng đường dẫn tuyệt đối trực tiếp tới **JDK 21 LTS** đã cài sẵn tại:
`C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin`

### 2.1. Biên dịch toàn bộ dự án (PowerShell)

Mở PowerShell tại thư mục gốc của dự án (`d:\PC\Downloads\Phân tích văn bản tiếng Việt`) và thực hiện:

```powershell
# Tạo thư mục chứa bytecode
New-Item -ItemType Directory -Force -Path bin

# Lấy đường dẫn trình biên dịch JDK 21
$JAVAC = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\javac.exe"

# Biên dịch toàn bộ mã nguồn src và test với mã hóa UTF-8 (kèm thư viện JUnit 5)
$files = Get-ChildItem -Recurse src/*.java, test/*.java | Resolve-Path -Relative
& $JAVAC -encoding UTF-8 -cp "lib/junit-platform-console-standalone.jar;bin" -d bin $files
```

*Trên CMD (Command Prompt Windows):*
```cmd
if not exist bin mkdir bin
"C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\javac.exe" -encoding UTF-8 -cp "lib\junit-platform-console-standalone.jar;bin" -d bin src\vn\edu\dau\ajp201\de07\model\*.java src\vn\edu\dau\ajp201\de07\ngoaile\*.java src\vn\edu\dau\ajp201\de07\nghiepvu\*.java src\vn\edu\dau\ajp201\de07\dongthoi\*.java src\vn\edu\dau\ajp201\de07\luutru\*.java src\vn\edu\dau\ajp201\de07\mang\*.java src\vn\edu\dau\ajp201\de07\giaodien\*.java test\vn\edu\dau\ajp201\de07\test\*.java
```

---

### 2.2. Chạy Kiểm thử Đơn vị (JUnit 5 Unit Tests)

Chạy bộ kiểm thử tự động với JUnit 5 Standalone Console Runner:

```powershell
$JAVA = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"
& $JAVA "-Dfile.encoding=UTF-8" -jar lib/junit-platform-console-standalone.jar execute --class-path bin --scan-class-path
```

---

### 2.3. Khởi động Máy chủ TCP (Server)

```powershell
$JAVA = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"
& $JAVA "-Dfile.encoding=UTF-8" -cp bin vn.edu.dau.ajp201.de07.mang.AnalysisServer
```

### 2.4. Khởi động Máy khách (Client)

Mở một cửa sổ dòng lệnh thứ hai:

```powershell
$JAVA = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"
& $JAVA "-Dfile.encoding=UTF-8" -cp bin vn.edu.dau.ajp201.de07.giaodien.AnalysisClient
```

### 2.5. Chạy các kịch bản kiểm thử độc lập (Test Scripts)

```powershell
$JAVA = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"

# Chạy test tầng nghiệp vụ
& $JAVA "-Dfile.encoding=UTF-8" -cp bin vn.edu.dau.ajp201.de07.test.TextAnalyzerTest

# Chạy test đồng thời & benchmark
& $JAVA "-Dfile.encoding=UTF-8" -cp bin vn.edu.dau.ajp201.de07.test.ParallelBenchmarkTest
```

---

## 3. Kiến trúc kỹ thuật và phân bổ chức năng (F01..F16)

| Gói (Package) | Lớp / Record / Enum | Mã chức năng | Vai trò kỹ thuật chính |
|---|---|---|---|
| `model` | `WordStat`, `SentenceStat`, `FileStat` | F04, F05, F06, F10 | Record bất biến đóng gói dữ liệu, implements `Serializable` (F13) |
| `model` | `ComparisonResult`, `BenchmarkResult` | F11, F09 | Record lưu kết quả so sánh và đo tốc độ tuần tự vs song song |
| `model` | `BigramStat` | F16* | Record lưu thống kê cặp từ liền kề |
| `model` | `ClientCommand` | F14 | Enum các lệnh giao thức: `PHAN_TICH`, `SO_SANH`, `BENCHMARK`, `THOAT` |
| `nghiepvu` | `TextTokenizer` | F03 | Chuẩn hóa NFC (`java.text.Normalizer`), regex giữ từ gạch nối |
| `nghiepvu` | `WordFrequencyService` | F04, F05 | `HashMap.merge`, Stream `sorted` lấy top-N, `TreeMap` sắp xếp A-Z |
| `nghiepvu` | `SentenceAnalyzerService` | F06 | Regex câu `[.?!]+`, Stream `average() -> OptionalDouble` |
| `nghiepvu` | `FileComparisonService` | F11 | Phép toán tập hợp `Set.retainAll` (giao) và `Set.removeAll` (hiệu) |
| `nghiepvu` | `StopWordFilter` | F15* | Nạp `stopwords.txt` vào `Set`, lọc qua `Stream.filter(Predicate)` |
| `nghiepvu` | `BigramService` | F16* | Trích xuất cặp từ liền kề qua `IntStream.range` và `HashMap` |
| `nghiepvu` | `TextAnalyzer` | F03..F06 | Lớp Facade tập hợp nghiệp vụ, độc lập hoàn toàn với Socket |
| `dongthoi` | `ParallelBatchAnalyzer` | F08, F09 | `ExecutorService`, `Callable`, `Future`, `ConcurrentHashMap.merge` |
| `luutru` | `CsvExporter` | F12 | Xuất kết quả CSV qua `Files.newBufferedWriter` try-with-resources |
| `luutru` | `StatePersistenceService` | F13 | Lưu/nạp trạng thái qua `ObjectOutputStream` / `ObjectInputStream` |
| `mang` | `AnalysisServer` | F01, F07 | `ServerSocket(port)`, bể luồng `FixedThreadPool` phục vụ đa kết nối |
| `mang` | `ClientHandler` | F02, F07, F10 | `Runnable`, giao tiếp qua `BufferedReader` / `PrintWriter` (UTF-8) |
| `mang` | `ProtocolParser` | F14 | `switch` expression xử lý lệnh và định tuyến dịch vụ |
| `giaodien` | `AnalysisClient`, `ClientNetworkHandler` | F02 | Giao diện điều khiển Console UI và quản lý kết nối socket phía khách |
| `ngoaile` | `InvalidCommandException`, `FileProcessingException` | F02, F14 | Ngoại lệ tự định nghĩa theo yêu cầu Chương 6 |
