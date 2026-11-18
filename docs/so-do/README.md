# Danh mục các sơ đồ thiết kế — Đề tài Đ07 (AJP201)

> **Học phần:** AJP201 · Lập trình Java nâng cao  
> **Đề tài:** Đ07 — Thống kê một hoặc nhiều tệp văn bản tiếng Việt qua mạng TCP đa luồng  
> **Định dạng:** Các sơ đồ được lưu dưới dạng ảnh kép **`.drawio.png`** (vừa hiển thị ảnh PNG chất lượng cao, vừa có thể kéo thả vào [draw.io](https://app.diagrams.net) để chỉnh sửa mã nguồn XML) kèm file nguồn **`.drawio`**.

---

## 1. Sơ đồ phân rã chức năng (Functional Decomposition Diagram)
* **File ảnh & nguồn:** [01-phan-ra-chuc-nang.drawio.png](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/01-phan-ra-chuc-nang.drawio.png) · [01-phan-ra-chuc-nang.drawio](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/01-phan-ra-chuc-nang.drawio)
* **Mô tả:** Phân rã 16 chức năng (F01–F16) theo 5 cụm:
  1. Tầng Nghiệp Vụ Cốt Lõi (F03, F04, F05, F06)
  2. Tầng Mạng & Giao Thức (F01, F02, F07, F14)
  3. Tầng Xử Lý Đồng Thời & Benchmark (F08, F09)
  4. So Sánh & Báo Cáo Dữ Liệu (F10, F11, F12, F13)
  5. Chức Năng Mở Rộng (F15*, F16*)

---

## 2. Sơ đồ kiến trúc các tầng (Layered Architecture Diagram)
* **File ảnh & nguồn:** [02-kien-truc-cac-tang.drawio.png](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/02-kien-truc-cac-tang.drawio.png) · [02-kien-truc-cac-tang.drawio](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/02-kien-truc-cac-tang.drawio)
* **Mô tả:** Mô hình 5 tầng phân tầng chặt chẽ:
  * **Tầng 1 (Presentation):** `AnalysisClient`, Console UI
  * **Tầng 2 (Network):** `AnalysisServer`, `ServerSocket`, `ThreadPool`, `ClientHandler`, `ProtocolParser`
  * **Tầng 3 (Business Service):** `TextTokenizer` (NFC), `WordFrequencyService`, `SentenceAnalyzerService`, `FileComparisonService`, `StopWordFilter`, `BigramService`
  * **Tầng 4 (Concurrency):** `ParallelBatchProcessor`, `ConcurrentHashMap`, `BenchmarkRunner`
  * **Tầng 5 (Storage/IO):** Text files UTF-8, `CsvExportService`, `StatePersistenceService`

---

## 3. Sơ đồ lớp UML (UML Class Diagram)
* **File ảnh & nguồn:** [03-so-do-lop-uml.drawio.png](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/03-so-do-lop-uml.drawio.png) · [03-so-do-lop-uml.drawio](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/03-so-do-lop-uml.drawio)
* **Mô tả:** Cấu trúc lớp và quan hệ:
  * Lớp điều khiển mạng & phân luồng: `AnalysisServer`, `ClientHandler`
  * Lớp nghiệp vụ cốt lõi & mở rộng: `TextAnalyzer`, `WordFrequencyService`, `SentenceAnalyzerService`, `FileComparisonService`, `ParallelBatchAnalyzer`, `StopWordFilter` (F15), `BigramService` (F16)
  * Lớp lưu trữ & xuất báo cáo: `CsvExportService`, `StatePersistenceService` (F13)
  * **Records (Ch6):** `WordStat`, `SentenceStat`, `FileStat`, `ComparisonResult`, `BenchmarkResult`, `BigramStat`
  * **Enum (Ch6):** `ClientCommand` (PHAN_TICH, SO_SANH, BENCHMARK, THOAT)
  * **Custom Exceptions (Ch6):** `InvalidCommandException`, `FileProcessingException`

---

## 4. Sơ đồ tuần tự (UML Sequence Diagram)
* **File ảnh & nguồn:** [04-so-do-tuan-tu.drawio.png](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/04-so-do-tuan-tu.drawio.png) · [04-so-do-tuan-tu.drawio](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/04-so-do-tuan-tu.drawio)
* **Mô tả:** Luồng tương tác hoàn chỉnh từ khi Client gửi lệnh `PHAN_TICH data.txt 10`, `ClientHandler` phân tích lệnh, gọi `TextAnalyzer` đọc tệp bằng `Files.lines` (try-with-resources), chuẩn hóa NFC, đếm tần suất bằng `HashMap.merge`, trích xuất top-N và trả về bảng kết quả qua `PrintWriter` (UTF-8).

---

## 5. Lưu đồ thuật toán phần lõi (Flowchart)
* **File ảnh & nguồn:** [05-luu-do-phan-loi.drawio.png](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/05-luu-do-phan-loi.drawio.png) · [05-luu-do-phan-loi.drawio](file:///d:/PC/Downloads/Phân%20tích%20văn%20bản%20tiếng%20Việt/docs/so-do/05-luu-do-phan-loi.drawio)
* **Mô tả:** Chi tiết luồng thực thi trong `analyze(Path filePath, int topN)`:
  * Kiểm tra tệp hợp lệ
  * Mở tệp an toàn bằng `Files.lines`
  * Chuẩn hóa Unicode `Normalizer.normalize(line, Form.NFC)`
  * Nhánh câu: regex ngắt câu `[.?!]+`, tính trung bình `mapToInt().average() -> OptionalDouble`
  * Nhánh từ: regex giữ gạch nối, `toLowerCase()`, rẽ nhánh kiểm tra lọc từ dừng -> khối hành động `Stream.filter(Predicate)` (`!stopWords.contains(w)`), gom `HashMap.merge`, trích xuất Top-N bằng `stream().sorted(reverse).limit(N)`, sắp xếp A-Z bằng `TreeMap`
  * Đóng gói vào `record FileStat` và đóng tài nguyên tự động.
