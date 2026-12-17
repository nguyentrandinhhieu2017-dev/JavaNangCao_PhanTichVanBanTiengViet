# Danh sách chức năng — Đ07 Phân tích văn bản tiếng Việt

> **Học phần:** AJP201 · Lập trình Java nâng cao  
> **Đề tài:** Đ07 — Thống kê một hoặc nhiều tệp văn bản tiếng Việt qua mạng TCP  
> **Nhóm:** _(điền tên nhóm)_  
> **Ngày cập nhật:** 2026-11-18

---

## Tổng quan đề tài

| Mục | Nội dung |
|-----|----------|
| **Mô tả** | Máy chủ TCP nhận văn bản từ khách và trả bảng thống kê; nhiều khách gửi cùng lúc |
| **Đồng thời** | Đếm nhiều tệp song song bằng bể luồng và gộp kết quả; so thời gian với chạy tuần tự |
| **Dữ liệu & Streams** | Tần suất từ, N từ nhiều nhất, số câu, độ dài câu trung bình; so sánh hai tệp: từ chung, từ riêng; xuất CSV |
| **Kỹ thuật bắt buộc** | `HashMap` đếm, `Set` giao/hiệu, `flatMap`, `TreeMap`, `Files.lines` trong try-with-resources, `ExecutorService`, `ConcurrentHashMap.merge`, socket đa luồng |
| **Mở rộng** | Từ dừng đọc từ tệp; thống kê cặp từ liền nhau (bigram) |

---

## Bảng chức năng

> **Thứ tự làm:** Tầng nghiệp vụ (độc lập, không cần Socket) → Tầng mạng → Phải làm (theo phụ thuộc) → Mở rộng  
> **Người phụ trách:** _(A = thành viên 1, B = thành viên 2 — điền tên thật)_

| Mã | Chức năng | Nguồn | Trường hợp biên | Kỹ thuật Java (chương) | Phụ thuộc | Người phụ trách |
|----|-----------|-------|-----------------|------------------------|-----------|-----------------|
| **F03** | **Đọc tệp văn bản và tách từ** | Phần lõi — tầng nghiệp vụ | Tệp rỗng; tệp chỉ có dấu câu; dòng cuối không có xuống dòng; chuẩn hóa Unicode tiếng Việt (NFC/NFD) khiến cùng một từ có biểu diễn byte khác nhau; từ chứa chữ số hoặc gạch nối (ví dụ "COVID-19") | `Files.lines` trong try-with-resources (Ch6), `flatMap` / `Stream` (Ch2), `String.split` với regex, `Normalizer.normalize(s, NFC)` (java.text) | — | A |
| **F04** | **Đếm tần suất từ bằng HashMap** | Phần lõi — tầng nghiệp vụ | Từ trùng chữ hoa/thường (chuẩn hoá lowercase); từ chỉ có 1 lần; từ sau khi chuẩn hóa NFC khác từ gốc NFD phải cùng bucket; từ gạch nối cần quyết định tách hay giữ nguyên | `HashMap<String, Integer>` + `merge` (Ch3), Streams `collect(groupingBy)` (Ch2) | F03 | A |
| **F05** | **Lấy N từ xuất hiện nhiều nhất (top-N)** | Phần lõi — tầng nghiệp vụ | N = 0; N lớn hơn số từ duy nhất; nhiều từ cùng tần suất (thứ tự tie-break phải ổn định) | `entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).limit(N)` (Ch2, Ch3); `TreeMap` chỉ dùng khi **xuất danh sách theo thứ tự bảng chữ cái** (Ch3); `Stream.limit` (Ch2) | F04 | A |
| **F06** | **Đếm số câu và tính độ dài câu trung bình** | Phần lõi — tầng nghiệp vụ | Văn bản không có dấu chấm câu; câu rỗng sau split; câu cuối không có dấu kết thúc | `Stream` / `filter` / `mapToInt` / `average` → `OptionalDouble` (Ch2), `Optional` (Ch6) | F03 | B |
| **F01** | **Khởi động máy chủ TCP đa luồng** | Phần lõi — tầng mạng | Cổng đã bị chiếm → BindException; số luồng bể = 0 | `ServerSocket` (Ch5), `ExecutorService` / `Executors.newFixedThreadPool` (Ch4), try-with-resources (Ch6) | F03, F04, F05, F06 | A |
| **F02** | **Khách kết nối và gửi đường dẫn tệp / văn bản** | Phần lõi — tầng mạng | Tệp không tồn tại; đường dẫn rỗng; mã hoá không phải UTF-8 | `Socket`, `BufferedReader`, `PrintWriter` (Ch5), custom exception (Ch6) | F01 | B |
| **F07** | **Phục vụ nhiều khách đồng thời (thread-per-connection)** | Phần lõi — tầng mạng | 0 khách; 1 khách chậm không ảnh hưởng khách khác; khách ngắt kết nối đột ngột | `ExecutorService` + `submit(Runnable)` (Ch4), `ServerSocket.accept` loop (Ch5), `synchronized` hoặc concurrent structures (Ch4) | F01, F02 | A |
| **F14** | **Giao thức lệnh văn bản (PHAN_TICH, SO_SANH, BENCHMARK, THOAT)** | Phần lõi — tầng mạng | Lệnh không hợp lệ; thiếu tham số; lệnh viết hoa/thường lẫn lộn | `switch` expression (Ch6), ngoại lệ `NgoaiLeLenhKhongHopLe` (Ch6), `enum LenhMayKhach` (Ch6) | F02, F07 | A |
| **F08** | **Đếm song song nhiều tệp bằng bể luồng và gộp kết quả** | Phải làm | 1 tệp; tệp rỗng lẫn tệp lớn trong cùng batch; kết quả gộp phải chính xác khi nhiều luồng merge đồng thời | `ExecutorService` + `invokeAll` / `Future<Map>` (Ch4), `ConcurrentHashMap.merge` (Ch3, Ch4), `Callable<Map<String,Integer>>` (Ch4) | F03, F04 | A |
| **F09** | **Đo và so sánh thời gian: song song và tuần tự** | Phải làm | Tệp quá nhỏ → thời gian song song có thể lớn hơn; đơn vị ms | `System.nanoTime`, `ExecutorService` (Ch4), record `KetQuaDoHieuNang(long thoiGianTuanTuMs, long thoiGianSongSongMs, double heSoTangToc)` (Ch6) | F08 | B |
| **F10** | **Trả bảng thống kê cho máy khách qua socket** | Phải làm | Kết nối mất giữa chừng; bảng lớn vượt buffer | `PrintWriter` auto-flush (Ch5), `Serializable` hoặc text protocol (Ch5), try-with-resources (Ch6) | F05, F06, F07 | B |
| **F11** | **So sánh hai tệp: từ chung và từ riêng** | Phải làm | Hai tệp giống hệt nhau (giao = cả hai, hiệu = rỗng); một tệp rỗng; tệp có từ dừng làm nhiễu | `HashSet` + `retainAll` (giao) + `removeAll` (hiệu) (Ch3), `Set<String>` (Ch3), Streams `filter` (Ch2) | F04 | B |
| **F12** | **Xuất kết quả thống kê ra tệp CSV** | Phải làm | Thư mục đích không tồn tại; ký tự phẩy trong từ → cần thoát; tệp đã tồn tại thì ghi đè hay nối thêm | `Files.write` / `BufferedWriter` trong try-with-resources (Ch6), `String.join` hoặc `Collectors.joining` (Ch2) | F05, F06 | B |
| **F13** | **Lưu và nạp lại dữ liệu thống kê (persistence)** | Phải làm | Tệp lưu bị hỏng (truncated); schema thay đổi giữa hai phiên | `Serializable` / ObjectStream (Ch5) hoặc CSV, try-with-resources (Ch6) | F12 | A |
| **F15** | **Từ dừng (stop-words): đọc từ tệp và lọc trước khi đếm** | Mở rộng | Tệp từ dừng không tồn tại → fallback rỗng; từ dừng chứa ký tự đặc biệt | `Files.lines` → `Set<String>` (Ch3, Ch6), `Stream.filter` + `Predicate` (Ch2), `Optional` (Ch6) | F03, F04 | B |
| **F16** | **Thống kê cặp từ liền nhau (bigram)** | Mở rộng | Câu chỉ có 1 từ → không có bigram; bigram qua ranh giới câu có được tính không | `HashMap<String, Integer>` bigram (Ch3), `IntStream.range` / `flatMap` (Ch2), `ConcurrentHashMap.merge` nếu song song (Ch3, Ch4) | F03, F04, F15 | A |

---

## Giải thích cột Kỹ thuật Java

| Kỹ thuật | Slide gốc | Mục đích trong đề |
|----------|-----------|-------------------|
| `HashMap<String,Integer>` + `merge` | Ch3 (Map: đếm tần suất) | Đếm tần suất từ |
| `ConcurrentHashMap.merge` | Ch3 (Map), Ch4 (concurrent) | Gộp kết quả từ nhiều luồng an toàn |
| `TreeMap` | Ch3 (Map: khoá được sắp) | Xuất danh sách từ theo thứ tự bảng chữ cái (không dùng để lấy top-N) |
| `entrySet().stream().sorted(Map.Entry.comparingByValue(...)).limit(N)` | Ch2 (Streams), Ch3 (Map.Entry) | Lấy top-N từ theo tần suất giảm dần |
| `HashSet` / `LinkedHashSet` | Ch3 (Set) | Tập từ duy nhất; phép giao/hiệu |
| `ExecutorService` + `newFixedThreadPool` | Ch4 (java.util.concurrent) | Bể luồng phục vụ nhiều khách; đếm song song |
| `Callable<V>` + `Future<V>` | Ch4 (Callable/Future) | Mỗi luồng đếm một tệp, trả `Map<String,Integer>` |
| `synchronized` / `ReentrantLock` | Ch4 (đồng bộ hóa) | Bảo vệ trạng thái dùng chung nếu không dùng ConcurrentHashMap |
| `ServerSocket` / `Socket` | Ch5 (socket TCP) | Máy chủ lắng nghe, nhận khách |
| `BufferedReader` / `PrintWriter` | Ch5 (IO qua socket) | Giao thức văn bản giữa máy chủ và máy khách |
| `Serializable` / ObjectStream | Ch5 (tuần tự hóa) | Lưu trữ trạng thái thống kê |
| `Files.lines` trong try-with-resources | Ch5 (IO), Ch6 (try-with-resources) | Đọc tệp lớn theo dòng, tự đóng |
| `Normalizer.normalize(s, NFC)` | java.text (đề cập gián tiếp Ch1 — chuẩn hoá chuỗi) | Thống nhất biểu diễn Unicode tiếng Việt trước khi đếm |
| `flatMap` | Ch2 (Streams) | Phát tất cả từ từ nhiều dòng thành một luồng phẳng |
| `Collectors.groupingBy` + `counting` | Ch2 (Collectors) | Nhóm và đếm thay thế HashMap thủ công |
| `Comparator.reverseOrder` / `comparingByValue` | Ch3 (Comparator) | Sắp xếp Map.Entry theo tần suất giảm dần |
| `Optional` | Ch6 (Optional) | Xử lý kết quả tìm kiếm hoặc tính toán có thể rỗng |
| `record` | Ch6 (record) | Mô hình dữ liệu `ThongKeTu`, `ThongKeCau`, `ThongKeTep`, `KetQuaSoSanh`, `KetQuaDoHieuNang`, `ThongKeCapTu` |
| `enum LenhMayKhach` | Ch6 (enum) | Các lệnh giao thức (`PHAN_TICH`, `SO_SANH`, `BENCHMARK`, `THOAT`) |
| Ngoại lệ tự định nghĩa | Ch6 (ngoại lệ riêng) | `NgoaiLeXuLyTep`, `NgoaiLeLenhKhongHopLe` |
| `switch` expression | Ch6 (switch expression) | Phân tích lệnh của máy khách |
| `var` | Ch6 (var) | Viết ngắn gọn biến cục bộ kiểu dài |
| Lambda / method reference | Ch2 (Lambda) | Rút gọn Comparator, Predicate, Function |
| `Predicate` / `Function` | Ch2 (giao tiếp hàm) | Lọc từ dừng, biến đổi dòng văn bản |
| `Stream.filter` / `map` / `limit` | Ch2 (Streams) | Pipeline xử lý từ |

---

## Sơ đồ phụ thuộc

```
══ Tầng nghiệp vụ (không cần Socket, làm trước) ══════════════════════════╗
                                                                           ║
F03 (Đọc & tách từ — chuẩn hóa NFC, xử lý gạch nối)                      ║
 ├─► F04 (Đếm tần suất HashMap + NFC bucket)                              ║
 │    ├─► F05 (Top-N: entrySet.stream.sorted.limit)                       ║
 │    ├─► F11 (So sánh 2 tệp: giao/hiệu Set) ──────────────────────────► ║
 │    └─► F16* (Bigram)                                                    ║
 └─► F06 (Số câu & độ dài TB)                                             ║
                                                                           ║
══ Tầng mạng (sau khi F03–F06 xong) ══════════════════════════════════════╣
                                                                           ║
F01 (Server khởi động) ◄── phụ thuộc F03,F04,F05,F06                     ║
 └─► F02 (Nhận kết nối + đường dẫn tệp)                                  ║
      ├─► F07 (Đa luồng phục vụ nhiều khách)                              ║
      └─► F14 (Giao thức lệnh enum + switch)                              ║
                                                                           ║
══ Phải làm ════════════════════════════════════════════════════════════════╣
                                                                           ║
F08 (Song song nhiều tệp: Callable+Future+ConcurrentHashMap) ◄─ F03,F04  ║
 └─► F09 (Đo thời gian benchmark: record KetQuaDoHieuNang)                ║
F10 (Trả kết quả qua socket) ◄─────────────────── F05, F06, F07          ║
F12 (Xuất CSV) ◄────────────────────────────────── F05, F06              ║
 └─► F13 (Lưu/nạp dữ liệu Serializable/CSV)                              ║
                                                                           ║
══ Mở rộng ═════════════════════════════════════════════════════════════════╣
                                                                           ║
F15* (Từ dừng: Files.lines → Set, Predicate) ◄─── F03, F04              ║
F16* (Bigram: HashMap + IntStream.range) ◄──────── F03, F04, F15*        ║
                                                                           ║
* = Mở rộng, chỉ tính khi F01–F14 đã xong                                ╝
```

---

## Ghi chú

> [!IMPORTANT]
> Ba mục **bắt buộc** phải xong trước tuần 8 (demo tiến độ):
> 1. **Ứng dụng mạng** — F01, F02, F07, F14
> 2. **Đồng thời** — F08, F09
> 3. **Dữ liệu & Streams** — F03, F04, F05, F06, F10, F11, F12
>
> Mở rộng (F15, F16) chỉ tính điểm khi ba mục trên đã xong.

> [!NOTE]
> Ràng buộc kỹ thuật chung cho **mọi đề** (áp dụng cho Đ07):
> - JDK 17 trở lên, **chỉ thư viện chuẩn** (java.util, java.util.concurrent, java.net, java.io, java.nio, java.time)
> - Tổ chức theo **gói**, có README, đóng gói được thành **jar**
> - Dữ liệu lưu bằng **tệp văn bản, CSV hoặc tuần tự hóa**
> - Ít nhất một **record**, một **enum**, một **ngoại lệ tự định nghĩa** và **try-with-resources** khi mở tệp hoặc socket

> [!TIP]
> Thứ tự triển khai đề xuất theo tuần:
> - **Tuần 3–4:** F03, F04, F05, F06 (logic đếm chạy được trên một máy, không cần Socket)
> - **Tuần 5:** F01, F02, F07, F14 (mạng + giao thức, nộp thiết kế)
> - **Tuần 6–7:** F08, F09, F10, F11, F12
> - **Tuần 8:** Demo tiến độ (F01–F14 chạy được)
> - **Tuần 9–11:** F13, hoàn thiện, F15, F16 (mở rộng nếu còn thời gian)
> - **Tuần 12:** Nộp và bảo vệ
