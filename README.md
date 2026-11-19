# Đề tài Đ07: Thống kê một hoặc nhiều tệp văn bản tiếng Việt qua mạng TCP

> **Học phần:** AJP201 — Lập trình Java nâng cao  
> **Nền tảng mục tiêu:** Java SE 21 (Temurin-21.0.13+9 LTS)  
> **Ràng buộc:** Chỉ sử dụng thư viện chuẩn JDK (`java.util`, `java.util.concurrent`, `java.net`, `java.io`, `java.nio`, `java.text`). Thư viện ngoài duy nhất được dùng là `junit-platform-console-standalone.jar` trong thư mục `lib/` phục vụ kiểm thử đơn vị.

---

## 1. Bảng đối chiếu hoàn thành 100% chức năng (F01 – F16)

Hệ thống đã triển khai và vượt qua kiểm thử đơn vị tự động **100% (16/16 chức năng)** theo đúng đặc tả tại [docs/danh-sach-chuc-nang.md](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/danh-sach-chuc-nang.md):

| Mã | Tên chức năng | Phân loại | Lớp / Thành phần đảm nhiệm | Trạng thái |
|:--:|---|---|---|:--:|
| **F01** | Khởi động máy chủ TCP đa luồng | Phần lõi | `AnalysisServer` (`ServerSocket`, `ExecutorService`) | **100% Xong** |
| **F02** | Khách kết nối và gửi lệnh văn bản | Phần lõi | `ClientNetworkHandler`, `AnalysisClient` (Console UI) | **100% Xong** |
| **F03** | Đọc tệp văn bản và tách từ | Phần lõi | `TextTokenizer` (`Files.lines`, `Normalizer` NFC/NFD) | **100% Xong** |
| **F04** | Đếm tần suất từ bằng HashMap | Phần lõi | `WordFrequencyService.countWords` (`HashMap.merge`) | **100% Xong** |
| **F05** | Lấy N từ xuất hiện nhiều nhất (top-N) | Phần lõi | `WordFrequencyService.getTopN`, `sortAlphabetical` (`TreeMap`) | **100% Xong** |
| **F06** | Đếm số câu và độ dài câu trung bình | Phần lõi | `SentenceAnalyzerService.analyzeSentences` | **100% Xong** |
| **F07** | Phục vụ nhiều khách đồng thời | Phần lõi | `ClientHandler` (`Runnable`, thread-per-connection) | **100% Xong** |
| **F08** | Đếm song song nhiều tệp bằng bể luồng | Phải làm | `ParallelBatchAnalyzer.countMultipleFiles` (`ConcurrentHashMap.merge`) | **100% Xong** |
| **F09** | Đo & so sánh thời gian (song song vs tuần tự) | Phải làm | `ParallelBatchAnalyzer.runBenchmark`, `BenchmarkResult` | **100% Xong** |
| **F10** | Trả bảng thống kê cho khách qua socket | Phải làm | `ClientHandler.sendResponse` (`PrintWriter`, `<<<END>>>`) | **100% Xong** |
| **F11** | So sánh hai tệp (từ chung & từ riêng) | Phải làm | `FileComparisonService` (`Set.retainAll`, `Set.removeAll`) | **100% Xong** |
| **F12** | Xuất kết quả thống kê ra tệp CSV | Phải làm | `CsvExporter` (`BufferedWriter`, UTF-8, thoát ký tự đặc biệt) | **100% Xong** |
| **F13** | Lưu và nạp lại dữ liệu (Persistence) | Phải làm | `StatePersistenceService` (`ObjectOutputStream`/`InputStream`) | **100% Xong** |
| **F14** | Giao thức lệnh văn bản qua mạng | Phần lõi | `ProtocolParser` (`switch` expression, `ClientCommand`) | **100% Xong** |
| **F15\***| Lọc từ dừng (stop-words) từ tệp cấu hình | Mở rộng | `StopWordFilter` (`stopwords_vi.txt`, `Stream.filter`) | **100% Xong** |
| **F16\***| Thống kê cặp từ liền nhau (bigram) | Mở rộng | `BigramService` (`extractBigrams`, `getTopBigrams`) | **100% Xong** |

---

## 2. Cấu trúc thư mục dự án

```text
Phân tích văn bản tiếng Việt/
├── .agent/                            # Quy tắc & workflows phát triển TDD
├── .gitignore                         # Bỏ qua bytecode bin/ và thư mục tạm
├── README.md                          # Tài liệu hướng dẫn sử dụng & kiến trúc
├── lib/
│   └── junit-platform-console-standalone.jar  # JUnit 5 Console Runner v1.12.2
├── data/                              # Dữ liệu kiểm thử mẫu tiếng Việt
│   ├── vanban1_nfc.txt                # Văn bản Unicode dựng sẵn NFC
│   ├── vanban2_nfd.txt                # Văn bản Unicode tổ hợp NFD
│   ├── vanban_so_sanh.txt             # Văn bản đối sánh từ vựng F11
│   └── stopwords_vi.txt               # Danh mục từ dừng tiếng Việt (F15*)
├── docs/                              # Tài liệu phân tích và thiết kế
│   ├── danh-sach-chuc-nang.md         # Bảng đặc tả 16 chức năng F01..F16
│   └── so-do/                         # 5 sơ đồ thiết kế hệ thống (.drawio & .png)
│       ├── 01-phan-ra-chuc-nang.drawio (.png)
│       ├── 02-kien-truc-cac-tang.drawio (.png)
│       ├── 03-so-do-lop-uml.drawio (.png)
│       ├── 04-so-do-tuan-tu.drawio (.png)
│       └── 05-luu-do-phan-loi.drawio (.png)
├── src/                               # Mã nguồn chính theo kiến trúc phân tầng
│   └── vn/edu/dau/ajp201/de07/
│       ├── model/                     # Record DTO (WordStat, FileStat, BigramStat...) & ClientCommand
│       ├── nghiepvu/                  # Lõi nghiệp vụ (Tokenizer, Freq, Sentences, Compare, Bigram, Facade)
│       ├── dongthoi/                  # Xử lý song song (ParallelBatchAnalyzer, ConcurrentHashMap.merge)
│       ├── luutru/                    # Xuất CSV (CsvExporter) & Tuần tự hóa (StatePersistenceService)
│       ├── mang/                      # TCP Server (AnalysisServer, ClientHandler, ProtocolParser)
│       ├── giaodien/                  # TCP Client Console (AnalysisClient, ClientNetworkHandler)
│       └── ngoaile/                   # Ngoại lệ chuẩn hóa (InvalidCommandException, FileProcessingException)
└── test/                              # 123 ca kiểm thử tự động JUnit 5
    └── vn/edu/dau/ajp201/de07/test/
        ├── TextTokenizerTest.java          # F03 (7 tests)
        ├── WordFrequencyServiceTest.java    # F04, F05 (13 tests)
        ├── SentenceAnalyzerServiceTest.java # F06 (7 tests)
        ├── TextAnalyzerTest.java            # Facade (10 tests)
        ├── TcpServerTest.java               # F01, F07, F10 (5 tests)
        ├── ClientNetworkHandlerTest.java    # F02 (8 tests)
        ├── ParallelBatchAnalyzerTest.java   # F08, F09 (16 tests)
        ├── FileComparisonServiceTest.java   # F11 (8 tests)
        ├── ProtocolParserTest.java          # F14 (18 tests)
        ├── StopWordFilterTest.java          # F15* (6 tests)
        ├── BigramServiceTest.java           # F16* (8 tests)
        ├── CsvExporterTest.java             # F12 (6 tests)
        ├── StatePersistenceServiceTest.java # F13 (6 tests)
        ├── SampleJUnit5Test.java            # Kiểm thử bản ghi (3 tests)
        └── ParallelBenchmarkTest.java       # Runner độc lập
```

---

## 3. Hướng dẫn biên dịch và thực thi bằng JDK 21

> **Lưu ý quan trọng trên Windows:**  
> Để hiển thị tiếng Việt có dấu chuẩn xác (không bị lỗi font `?`), cần kèm theo các cờ JVM:  
> `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8`

Đường dẫn trình thực thi JDK 21 mặc định trên máy phát triển:
- `javac`: `C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\javac.exe`
- `java`: `C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe`

---

### 3.1. Biên dịch toàn bộ dự án

Mở PowerShell tại thư mục gốc dự án:

```powershell
# 1. Tạo thư mục bin chứa bytecode
if (Test-Path bin) { Remove-Item -Recurse -Force bin }
New-Item -ItemType Directory -Force -Path bin | Out-Null

# 2. Lập danh sách các tệp Java (không BOM) và biên dịch
$javac = 'C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\javac.exe'
$files = (Get-ChildItem -Path src,test -Recurse -Filter *.java | ForEach-Object { (Resolve-Path -Relative $_.FullName).Replace('.\', '') })
$utf8NoBom = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllLines("sources.txt", $files, $utf8NoBom)

& $javac -encoding UTF-8 -d bin -cp "lib/junit-platform-console-standalone.jar" "@sources.txt"
Remove-Item sources.txt
Write-Host "Biên dịch thành công!" -ForegroundColor Green
```

---

### 3.2. Chạy toàn bộ 123 kiểm thử JUnit 5

```powershell
$java = 'C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe'
& $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
    -jar lib/junit-platform-console-standalone.jar execute --class-path bin --scan-class-path
```

*Kết quả mong đợi:*
```text
Test run finished after ~2s
[        17 containers found      ]
[        17 containers successful ]
[       123 tests found           ]
[       123 tests successful      ]
[         0 tests failed          ]
```

---

### 3.3. Khởi động Máy chủ TCP (Server)

Mở một cửa sổ Terminal/PowerShell thứ nhất:

```powershell
$java = 'C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe'
& $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
    -cp bin vn.edu.dau.ajp201.de07.mang.AnalysisServer
```

- Mặc định máy chủ lắng nghe tại cổng `8888` với bể luồng 10 clients đồng thời.
- Để chỉ định cổng và số luồng khác:
  ```powershell
  & $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
      -cp bin vn.edu.dau.ajp201.de07.mang.AnalysisServer 9999 20
  ```

---

### 3.4. Khởi động Máy khách dòng lệnh (Client)

Mở một cửa sổ Terminal/PowerShell thứ hai:

```powershell
$java = 'C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe'
& $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
    -cp bin vn.edu.dau.ajp201.de07.giaodien.AnalysisClient
```

- Mặc định Client kết nối tới `127.0.0.1:8888`.
- Để kết nối tới máy chủ khác:
  ```powershell
  & $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
      -cp bin vn.edu.dau.ajp201.de07.giaodien.AnalysisClient 127.0.0.1 9999
  ```

---

### 3.5. Hướng dẫn sử dụng các câu lệnh Client

Sau khi kết nối thành công, Client hiển thị dấu nhắc `[Client] Nhập lệnh:`. Các lệnh hỗ trợ:

#### 1. Phân tích thống kê tệp văn bản (`PHAN_TICH`)
Cú pháp: `PHAN_TICH <đường_dẫn_tệp> [topN]` (mặc định topN = 10 nếu không truyền)
```text
[Client] Nhập lệnh: PHAN_TICH data/vanban1_nfc.txt 5
```
*Kết quả:* Máy chủ đọc tệp, chuẩn hóa Unicode NFC, đếm tần suất bằng `HashMap.merge`, đếm số câu và độ dài trung bình, trả về bảng thống kê chi tiết định dạng text UTF-8.

#### 2. So sánh từ vựng giữa hai tệp (`SO_SANH`)
Cú pháp: `SO_SANH <tệp_1> <tệp_2>`
```text
[Client] Nhập lệnh: SO_SANH data/vanban1_nfc.txt data/vanban_so_sanh.txt
```
*Kết quả:* Máy chủ tính toán tập từ chung (`retainAll`), tập từ riêng từng tệp (`removeAll`) và tỉ lệ tương đồng từ vựng Jaccard Similarity (%).

#### 3. Đo tốc độ xử lý song song vs tuần tự (`BENCHMARK`)
Cú pháp: `BENCHMARK <tệp_1> <tệp_2> [tệp_3 ...]`
```text
[Client] Nhập lệnh: BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt data/vanban_so_sanh.txt
```
*Kết quả:* Đếm song song nhiều tệp bằng bể luồng `ExecutorService` và gộp bằng `ConcurrentHashMap.merge`, so sánh thời gian thực thi (ms) với đếm tuần tự và tính hệ số tăng tốc `Speedup`.

#### 4. Ngắt kết nối (`THOAT`)
```text
[Client] Nhập lệnh: THOAT
```
*Kết quả:* Máy chủ phản hồi lời chào tạm biệt và đóng socket phía client an toàn mà không làm gián đoạn các client khác.

---

## 4. Kiểm thử độc lập từng tầng nghiệp vụ

Ngoài việc chạy toàn bộ qua Console Launcher, có thể chạy trực tiếp các kịch bản kiểm thử độc lập:

```powershell
$java = 'C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe'

# Chạy kiểm thử đo hiệu năng benchmark độc lập
& $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp bin vn.edu.dau.ajp201.de07.test.ParallelBenchmarkTest
```
