# Đề tài Đ07: Thống kê một hoặc nhiều tệp văn bản tiếng Việt qua mạng TCP đa luồng

> **Đơn vị:** Khoa Công nghệ Thông tin — Trường Đại học Kiến trúc Đà Nẵng (DAU)  
> **Học phần:** AJP201 — Lập trình Java nâng cao  
> **Giảng viên hướng dẫn:** Tiến sĩ Đỗ Phúc Hảo  
> **Sinh viên thực hiện (Lớp 24CT1):**  
> 1. Nguyễn Trần Đình Hiếu — MSSV: `2451220060`  
> 2. Võ Đăng Khoa — MSSV: `2451220081`  
>
> **Nền tảng mục tiêu:** Java SE 21 LTS (`Temurin-21.0.13+9`) | **Kiểm thử:** JUnit 5 (`1.12.2` — **123/123 tests đạt 100%**)  
> **Ràng buộc:** Chỉ sử dụng thư viện chuẩn JDK (`java.util`, `java.util.concurrent`, `java.net`, `java.io`, `java.nio`, `java.text`). Thư viện ngoài duy nhất được dùng là `junit-platform-console-standalone.jar` trong thư mục `lib/` phục vụ kiểm thử đơn vị.

---

## 1. Bảng đối chiếu hoàn thành 100% chức năng (F01 – F16)

Hệ thống đã triển khai và vượt qua kiểm thử đơn vị tự động **100% (16/16 chức năng)** theo đúng đặc tả tại [docs/danh-sach-chuc-nang.md](docs/danh-sach-chuc-nang.md):

| Mã | Tên chức năng | Phân loại | Lớp / Thành phần đảm nhiệm | Trạng thái |
|:--:|---|---|---|:--:|
| **F01** | Khởi động máy chủ TCP đa luồng | Phần lõi | `MayChuPhanTich` (`ServerSocket`, `ExecutorService`) | **100% Xong** |
| **F02** | Khách kết nối và gửi lệnh văn bản | Phần lõi | `BoKetNoiMayKhach`, `MayKhachPhanTich` (Console UI) | **100% Xong** |
| **F03** | Đọc tệp văn bản và tách từ | Phần lõi | `BoTachTu` (`Files.lines`, `Normalizer` NFC/NFD) | **100% Xong** |
| **F04** | Đếm tần suất từ bằng HashMap | Phần lõi | `DichVuTanSuatTu.demTanSuatTu` (`HashMap.merge`) | **100% Xong** |
| **F05** | Lấy N từ xuất hiện nhiều nhất (top-N) | Phần lõi | `DichVuTanSuatTu.layTopN`, `sapXepTheoBangChuCai` (`TreeMap`) | **100% Xong** |
| **F06** | Đếm số câu và độ dài câu trung bình | Phần lõi | `DichVuPhanTichCau.phanTichCau` | **100% Xong** |
| **F07** | Phục vụ nhiều khách đồng thời | Phần lõi | `BoXuLyMayKhach` (`Runnable`, thread-per-connection) | **100% Xong** |
| **F08** | Đếm song song nhiều tệp bằng bể luồng | Phải làm | `BoPhanTichSongSong.demNhieuTep` (`ConcurrentHashMap.merge`) | **100% Xong** |
| **F09** | Đo & so sánh thời gian (song song vs tuần tự) | Phải làm | `BoPhanTichSongSong.chayDoHieuNang`, `KetQuaDoHieuNang` | **100% Xong** |
| **F10** | Trả bảng thống kê cho khách qua socket | Phải làm | `BoXuLyMayKhach.guiPhanHoi` (`PrintWriter`, `<<<END>>>`) | **100% Xong** |
| **F11** | So sánh hai tệp (từ chung & từ riêng) | Phải làm | `DichVuSoSanhTep` (`Set.retainAll`, `Set.removeAll`) | **100% Xong** |
| **F12** | Xuất kết quả thống kê ra tệp CSV | Phải làm | `BoXuatCsv` (`BufferedWriter`, UTF-8 BOM, chuẩn RFC 4180) | **100% Xong** |
| **F13** | Lưu và nạp lại dữ liệu (Persistence) | Phải làm | `DichVuLuuTruTrangThai` (`ObjectOutputStream`/`InputStream`) | **100% Xong** |
| **F14** | Giao thức lệnh văn bản qua mạng | Phần lõi | `BoPhanTichGiaoThuc` (`switch` expression, `LenhMayKhach`) | **100% Xong** |
| **F15\***| Lọc từ dừng (stop-words) từ tệp cấu hình | Mở rộng | `BoLocTuDung` (`stopwords_vi.txt`, `Stream.filter`) | **100% Xong** |
| **F16\***| Thống kê cặp từ liền nhau (bigram) | Mở rộng | `DichVuCapTu` (`trichXuatCapTu`, `layTopCapTu`) | **100% Xong** |

---

## 2. Cấu trúc thư mục dự án

```text
JavaNangCao_PhanTichVanBanTiengViet/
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
├── src/                               # Mã nguồn chính theo kiến trúc phân tầng (24 tệp Java)
│   └── vn/edu/dau/ajp201/de07/
│       ├── model/                     # Record DTO (ThongKeTu, ThongKeTep, ThongKeCapTu...) & LenhMayKhach
│       ├── nghiepvu/                  # Lõi nghiệp vụ (BoTachTu, DichVuTanSuatTu, DichVuPhanTichCau, DichVuSoSanhTep, DichVuCapTu, BoPhanTichVanBan)
│       ├── dongthoi/                  # Xử lý song song (BoPhanTichSongSong, ConcurrentHashMap.merge)
│       ├── luutru/                    # Xuất CSV (BoXuatCsv) & Tuần tự hóa (DichVuLuuTruTrangThai)
│       ├── mang/                      # TCP Server (MayChuPhanTich, BoXuLyMayKhach, BoPhanTichGiaoThuc)
│       ├── giaodien/                  # TCP Client Console (MayKhachPhanTich, BoKetNoiMayKhach)
│       └── ngoaile/                   # Ngoại lệ chuẩn hóa (NgoaiLeLenhKhongHopLe, NgoaiLeXuLyTep)
└── test/                              # 123 ca kiểm thử tự động JUnit 5
    └── vn/edu/dau/ajp201/de07/test/
        ├── BoTachTuTest.java                # F03 (7 tests)
        ├── DichVuTanSuatTuTest.java         # F04, F05 (13 tests)
        ├── DichVuPhanTichCauTest.java       # F06 (7 tests)
        ├── BoPhanTichVanBanTest.java        # Facade (12 tests)
        ├── MayChuTcpTest.java               # F01, F07, F10 (5 tests)
        ├── BoKetNoiMayKhachTest.java        # F02 (8 tests)
        ├── BoPhanTichSongSongTest.java      # F08, F09 (16 tests)
        ├── DichVuSoSanhTepTest.java         # F11 (8 tests)
        ├── BoPhanTichGiaoThucTest.java      # F14 (18 tests)
        ├── BoLocTuDungTest.java             # F15* (6 tests)
        ├── DichVuCapTuTest.java             # F16* (8 tests)
        ├── BoXuatCsvTest.java               # F12 (6 tests)
        ├── DichVuLuuTruTrangThaiTest.java   # F13 (6 tests)
        ├── KiemThuMauJUnit5Test.java        # Kiểm thử bản ghi (3 tests)
        └── KiemThuDoHieuNangSongSong.java   # Runner đo hiệu năng độc lập
```

---

## 3. Hướng dẫn cài đặt và thực thi dự án

> **Lưu ý quan trọng trên Windows:**
> 1. **Đường dẫn thư mục không dấu:** Lưu/clone dự án vào đường dẫn chỉ chứa ký tự ASCII không dấu (ví dụ `D:\AJP201_GiuaKy` hoặc `D:\JavaNangCao_PhanTichVanBanTiengViet`) để tránh lỗi `ClassNotFoundException` do xung đột bảng mã ANSI khi JVM nạp classpath tuyệt đối.
> 2. **Hiển thị tiếng Việt UTF-8:** Khi chạy qua dòng lệnh cần kèm theo các cờ JVM:  
>    `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8`

---

### 3.1. Chạy trên Eclipse IDE

1. **Import dự án:** Mở Eclipse $\rightarrow$ **File $\rightarrow$ Import... $\rightarrow$ General $\rightarrow$ Existing Projects into Workspace**, trỏ tới thư mục dự án (đường dẫn không dấu).
2. **Kiểm tra JDK 21:** Vào **Window $\rightarrow$ Preferences $\rightarrow$ Java $\rightarrow$ Installed JREs**, đảm bảo **JDK 21** được tích chọn làm mặc định.
3. **Khởi động Máy chủ TCP (`MayChuPhanTich`):** Mở `src/vn/edu/dau/ajp201/de07/mang/MayChuPhanTich.java` $\rightarrow$ chuột phải chọn **Run As $\rightarrow$ Java Application** (lắng nghe tại cổng mặc định `9999`).
4. **Khởi động Máy khách (`MayKhachPhanTich`):** Mở `src/vn/edu/dau/ajp201/de07/giaodien/MayKhachPhanTich.java` $\rightarrow$ chuột phải chọn **Run As $\rightarrow$ Java Application**.
5. **Chạy toàn bộ kiểm thử JUnit 5:** Chuột phải vào thư mục `test` $\rightarrow$ **Run As $\rightarrow$ JUnit Test** (123/123 ca kiểm thử đạt 100%).

---

### 3.2. Biên dịch và chạy bằng PowerShell (CLI với JDK 21)

Nếu máy cài nhiều phiên bản Java, trỏ biến `$javac` và `$java` tới thư mục cài đặt **JDK 21** (hoặc dùng trực tiếp `javac` / `java` nếu JDK 21 đã nằm trên biến môi trường `PATH`):

#### Bước 1: Biên dịch toàn bộ dự án

```powershell
# Khai báo đường dẫn JDK 21 (chỉnh lại nếu cài ở thư mục khác)
$jdkBin = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin"
$javac  = Join-Path $jdkBin "javac.exe"

# 1. Tạo thư mục bin chứa bytecode
if (Test-Path bin) { Remove-Item -Recurse -Force bin }
New-Item -ItemType Directory -Force -Path bin | Out-Null

# 2. Lập danh sách các tệp Java (UTF-8 không BOM) và biên dịch
$files = (Get-ChildItem -Path src,test -Recurse -Filter *.java | ForEach-Object { (Resolve-Path -Relative $_.FullName).Replace('.\', '') })
$utf8NoBom = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllLines("sources.txt", $files, $utf8NoBom)

& $javac --release 21 -encoding UTF-8 -d bin -cp "lib/junit-platform-console-standalone.jar" "@sources.txt"
Remove-Item sources.txt
Write-Host "Biên dịch thành công!" -ForegroundColor Green
```

#### Bước 2: Chạy toàn bộ 123 kiểm thử JUnit 5

```powershell
$java = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"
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

#### Bước 3: Khởi động Máy chủ TCP (Server — Cửa sổ Terminal 1)

```powershell
$java = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"
& $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
    -cp bin vn.edu.dau.ajp201.de07.mang.MayChuPhanTich
```

- Mặc định máy chủ lắng nghe tại cổng `9999` với bể luồng `10` clients đồng thời.
- Để chỉ định cổng và số luồng khác (ví dụ cổng `8888`, `20` luồng):
  ```powershell
  & $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
      -cp bin vn.edu.dau.ajp201.de07.mang.MayChuPhanTich 8888 20
  ```

#### Bước 4: Khởi động Máy khách dòng lệnh (Client — Cửa sổ Terminal 2)

```powershell
$java = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"
& $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
    -cp bin vn.edu.dau.ajp201.de07.giaodien.MayKhachPhanTich
```

- Mặc định Client kết nối tới `127.0.0.1:9999`.
- Để kết nối tới máy chủ/cổng khác:
  ```powershell
  & $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
      -cp bin vn.edu.dau.ajp201.de07.giaodien.MayKhachPhanTich 127.0.0.1 8888
  ```

---

### 3.3. Hướng dẫn sử dụng các câu lệnh Client

Sau khi kết nối thành công tới `127.0.0.1:9999`, Client hiển thị dấu nhắc `AJP201-MayKhach>`. Các lệnh hỗ trợ:

#### 1. Phân tích thống kê tệp văn bản (`PHAN_TICH`)
Cú pháp: `PHAN_TICH <đường_dẫn_tệp> [topN]` (mặc định `topN = 10` nếu không truyền)
```text
AJP201-MayKhach> PHAN_TICH data/vanban1_nfc.txt 5
```
*Kết quả:* Máy chủ đọc tệp, chuẩn hóa Unicode NFC, đếm tần suất bằng `HashMap.merge`, đếm số câu và độ dài trung bình, trả về bảng thống kê chi tiết định dạng text UTF-8.

#### 2. So sánh từ vựng giữa hai tệp (`SO_SANH`)
Cú pháp: `SO_SANH <tệp_1> <tệp_2>`
```text
AJP201-MayKhach> SO_SANH data/vanban1_nfc.txt data/vanban2_nfd.txt
```
*Kết quả:* Máy chủ tính toán tập từ chung (`retainAll`), tập từ riêng từng tệp (`removeAll`) và tỉ lệ tương đồng từ vựng Jaccard Similarity (%).

#### 3. Đo tốc độ xử lý song song vs tuần tự (`BENCHMARK`)
Cú pháp: `BENCHMARK <tệp_1> <tệp_2> [tệp_3 ...]`
```text
AJP201-MayKhach> BENCHMARK data/vanban1_nfc.txt data/vanban2_nfd.txt data/vanban_so_sanh.txt
```
*Kết quả:* Đếm song song nhiều tệp bằng bể luồng `ExecutorService` và gộp bằng `ConcurrentHashMap.merge`, so sánh thời gian thực thi (ms) với đếm tuần tự và tính hệ số tăng tốc `Speedup`.

#### 4. Ngắt kết nối (`THOAT`)
```text
AJP201-MayKhach> THOAT
```
*Kết quả:* Máy chủ phản hồi tín hiệu `TAM_BIET` và đóng socket phía client an toàn mà không làm gián đoạn các client khác.

---

## 4. Kiểm thử độc lập từng tầng nghiệp vụ

Ngoài việc chạy toàn bộ qua JUnit 5 Console Launcher, có thể chạy trực tiếp bộ đo hiệu năng độc lập:

```powershell
$java = "C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"

# Chạy kiểm thử đo hiệu năng benchmark độc lập
& $java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp bin vn.edu.dau.ajp201.de07.test.KiemThuDoHieuNangSongSong
```