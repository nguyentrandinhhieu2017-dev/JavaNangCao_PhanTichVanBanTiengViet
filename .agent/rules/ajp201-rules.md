# Quy tắc phát triển dự án AJP201 — Đề tài 07

Tệp quy tắc này định hướng hành vi phát triển mã nguồn của Antigravity, kết hợp giữa triết lý kỹ thuật chuẩn mực (Andrej Karpathy) và các ràng buộc đặc thù của học phần AJP201.

---

## 1. Think Before Coding

**Don't assume. Don't hide confusion. Surface tradeoffs.**

Before implementing:
- State your assumptions explicitly. If uncertain, ask.
- If multiple interpretations exist, present them - don't pick silently.
- If a simpler approach exists, say so. Push back when warranted.
- If something is unclear, stop. Name what's confusing. Ask.

## 2. Simplicity First

**Minimum code that solves the problem. Nothing speculative.**

- No features beyond what was asked.
- No abstractions for single-use code.
- No "flexibility" or "configurability" that wasn't requested.
- No error handling for impossible scenarios.
- If you write 200 lines and it could be 50, rewrite it.

Ask yourself: "Would a senior engineer say this is overcomplicated?" If yes, simplify.

## 3. Surgical Changes

**Touch only what you must. Clean up only your own mess.**

When editing existing code:
- Don't "improve" adjacent code, comments, or formatting.
- Don't refactor things that aren't broken.
- Match existing style, even if you'd do it differently.
- If you notice unrelated dead code, mention it - don't delete it.

When your changes create orphans:
- Remove imports/variables/functions that YOUR changes made unused.
- Don't remove pre-existing dead code unless asked.

The test: Every changed line should trace directly to the user's request.

## 4. Goal-Driven Execution

**Define success criteria. Loop until verified.**

Transform tasks into verifiable goals:
- "Add validation" → "Write tests for invalid inputs, then make them pass"
- "Fix the bug" → "Write a test that reproduces it, then make it pass"
- "Refactor X" → "Ensure tests pass before and after"

For multi-step tasks, state a brief plan:
```
1. [Step] → verify: [check]
2. [Step] → verify: [check]
3. [Step] → verify: [check]
```

Strong success criteria let you loop independently. Weak criteria ("make it work") require constant clarification.

---

## 5. Quy định dự án AJP201 — Đề tài Đ07

### 5.1. Thông tin đề tài & Tài liệu chuẩn
- **Tên đề tài:** Đ07 — *"Thống kê một hoặc nhiều tệp văn bản tiếng Việt qua mạng TCP"* (Học phần AJP201 · Lập trình Java nâng cao).
- **Bảng chức năng chuẩn duy nhất:** [docs/danh-sach-chuc-nang.md](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/danh-sach-chuc-nang.md) (16 chức năng F01..F16).
- **Kiến trúc và thiết kế:** Tuân thủ tuyệt đối 5 sơ đồ thiết kế trong thư mục [docs/so-do/](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/) (Phân rã chức năng, Kiến trúc các tầng, Sơ đồ lớp UML, Sơ đồ tuần tự, Lưu đồ phần lõi).

### 5.2. Ranh giới kiến trúc phân tầng (7 Packages)
Mã nguồn nằm trong package gốc `vn.edu.dau.ajp201.de07` và được chia thành 7 gói:
1. `model`: Chứa Record DTO (`WordStat`, `SentenceStat`, `FileStat`, `ComparisonResult`, `BenchmarkResult`, `BigramStat`) và Enum (`ClientCommand`).
2. `nghiepvu`: Tầng xử lý nghiệp vụ cốt lõi (`TextTokenizer`, `WordFrequencyService`, `SentenceAnalyzerService`, `FileComparisonService`, `StopWordFilter`, `BigramService`, `TextAnalyzer` Facade).
3. `dongthoi`: Tầng xử lý đồng thời đa tệp và benchmark (`ParallelBatchAnalyzer`).
4. `luutru`: Tầng lưu trữ file (`CsvExporter`, `StatePersistenceService`).
5. `mang`: Tầng truyền thông TCP Server (`AnalysisServer`, `ClientHandler`, `ProtocolParser`).
6. `giaodien`: Tầng Client Console UI (`AnalysisClient`, `ClientNetworkHandler`).
7. `ngoaile`: Tầng ngoại lệ tự định nghĩa (`InvalidCommandException`, `FileProcessingException`).

> [!IMPORTANT]
> **Quy tắc phân tầng nghiêm ngặt:** Tầng nghiệp vụ (`nghiepvu`) tuyệt đối **KHÔNG ĐƯỢC PHỤ THUỘC** vào tầng mạng (`mang`) hay tầng giao diện (`giaodien`). Không được `import` bất kỳ lớp Socket, Server hay UI nào vào tầng nghiệp vụ. Tầng nghiệp vụ phải chạy độc lập hoàn toàn trên một máy tính đơn lẻ.

### 5.3. Xử lý kết quả và ngoại lệ
- **Kết quả:** Trả về dữ liệu đóng gói trong các `record` bất biến. Khi giá trị có thể rỗng (ví dụ: văn bản không có câu nào, kết quả tìm kiếm), bắt buộc sử dụng `Optional<T>` hoặc `OptionalDouble`.
- **Tuần tự hóa:** Tất cả các record trong package `model` bắt buộc `implements java.io.Serializable` để phục vụ chức năng lưu/nạp trạng thái (F13).
- **Ngoại lệ:** 
  - Ném `FileProcessingException` khi có lỗi đọc/ghi/truy xuất tệp hoặc dữ liệu I/O.
  - Ném `InvalidCommandException` khi cú pháp lệnh không hợp lệ hoặc thiếu tham số.
  - Tuyệt đối không nuốt ngoại lệ (silent swallow) và không in `printStackTrace()` tùy tiện ở tầng nghiệp vụ.

### 5.4. Môi trường biên dịch & Ràng buộc thư viện
- **JDK mục tiêu:** Bắt buộc sử dụng trình biên dịch và thực thi của **JDK 21 LTS** tại đường dẫn tuyệt đối:  
  `C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\javac.exe`  
  `C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe`
- **Ràng buộc thư viện:** Chỉ sử dụng **thư viện chuẩn Java** (`java.util`, `java.util.concurrent`, `java.net`, `java.io`, `java.nio`, `java.text`, `java.time`). **Không dùng bất kỳ thư viện ngoài (third-party) nào khác**, ngoại trừ thư viện kiểm thử JUnit 5.

### 5.5. Phạm vi kỹ thuật cho phép (Chương 01 – Chương 06)
Chỉ sử dụng các kỹ thuật Java đã học trong slide các chương:
- **Chương 1 (Nền tảng OOP & Chuỗi):** Lập trình hướng đối tượng, `String`, `StringBuilder`, chuẩn hóa chuỗi `Normalizer.normalize(text, Form.NFC)`.
- **Chương 2 (Functional Programming & Streams):** Lambda expressions, Method references, Functional Interfaces (`Predicate`, `Function`, `Consumer`), Streams API (`filter`, `map`, `flatMap`, `sorted`, `limit`, `distinct`), `Collectors.groupingBy`, `Optional` / `OptionalDouble`.
- **Chương 3 (Java Collections):** `HashMap` (kèm phương thức `merge`), `TreeMap` (sắp xếp bảng chữ cái), `HashSet` / `LinkedHashSet` (`retainAll` lấy từ chung, `removeAll` lấy từ riêng), `Comparable`, `Comparator`.
- **Chương 4 (Java Concurrency):** `ExecutorService`, `Executors.newFixedThreadPool`, `Callable<V>`, `Future<V>`, `invokeAll`, `ConcurrentHashMap.merge`.
- **Chương 5 (Java I/O & Networking):** `ServerSocket`, `Socket`, `BufferedReader`, `PrintWriter` (autoFlush, UTF-8), `ObjectOutputStream` / `ObjectInputStream` (`Serializable`), `Files.lines`, `Files.newBufferedWriter`.
- **Chương 6 (Modern Java Features & Exception Handling):** `record`, `enum`, `switch` expression, Pattern matching, `var`, Custom Exception (`extends Exception`), `try-with-resources`.

### 5.6. Quản lý tài nguyên & Trạng thái
- Mọi tài nguyên I/O (Tệp tin `Files.lines`, `BufferedWriter`, luồng kết nối `Socket`, `ServerSocket`) bắt buộc phải được đóng tự động bằng cấu trúc **`try-with-resources`**.
- Không sử dụng các biến toàn cục tĩnh có trạng thái thay đổi (`static mutable fields`) để tránh xung đột dữ liệu đa luồng (race condition) và memory leak.

### 5.7. Quy trình phát triển & Kiểm thử (TDD)
- **Mỗi lần chỉ làm một việc:** Mỗi lượt thực hiện chỉ tập trung triển khai duy nhất **MỘT chức năng** trong bảng chức năng `docs/danh-sach-chuc-nang.md` theo đúng thứ tự phụ thuộc.
- **Kiểm thử trước, viết mã sau (TDD):** Viết unit test (JUnit 5) bao phủ các trường hợp biên trước khi cài đặt thân hàm.
- **Không gian lận kiểm thử:** Tuyệt đối không sửa đổi mã kiểm thử hay hạ thấp assertion để ép test chạy xanh; bắt buộc sửa mã nguồn thực thi cho tới khi đáp ứng đúng yêu cầu của test.

### 5.8. Ngôn ngữ giao tiếp
- Luôn luôn giải thích, trao đổi và trả lời người dùng bằng **tiếng Việt**.
