# Danh mục các sơ đồ thiết kế — Đề tài Đ07 (AJP201)

> **Học phần:** AJP201 · Lập trình Java nâng cao  
> **Đề tài:** Đ07 — Thống kê một hoặc nhiều tệp văn bản tiếng Việt qua mạng TCP đa luồng  
> **Định dạng:** Các sơ đồ được lưu dưới dạng ảnh kép **`.drawio.png`** (vừa hiển thị ảnh PNG chất lượng cao, vừa có thể kéo thả vào [draw.io](https://app.diagrams.net) để chỉnh sửa mã nguồn XML) kèm tệp nguồn **`.drawio`**.

---

## 1. Sơ đồ phân rã chức năng
* **Tệp ảnh & nguồn:** [01-phan-ra-chuc-nang.drawio.png](01-phan-ra-chuc-nang.drawio.png) · [01-phan-ra-chuc-nang.drawio](01-phan-ra-chuc-nang.drawio)
* **Mô tả:** Phân rã 16 chức năng (F01–F16) theo 5 cụm:
  1. Tầng Nghiệp Vụ Cốt Lõi (F03, F04, F05, F06)
  2. Tầng Mạng & Giao Thức (F01, F02, F07, F14)
  3. Tầng Đồng Thời & Đo Hiệu Năng (F08, F09)
  4. So Sánh & Lưu Trữ Báo Cáo (F10, F11, F12, F13)
  5. Chức Năng Mở Rộng (F15*, F16*)

---

## 2. Sơ đồ kiến trúc các tầng
* **Tệp ảnh & nguồn:** [02-kien-truc-cac-tang.drawio.png](02-kien-truc-cac-tang.drawio.png) · [02-kien-truc-cac-tang.drawio](02-kien-truc-cac-tang.drawio)
* **Mô tả:** Mô hình 5 tầng phân tầng chặt chẽ:
  * **Tầng 1 (Giao diện máy khách — `giaodien`):** `MayKhachPhanTich`, `BoKetNoiMayKhach`
  * **Tầng 2 (Máy chủ mạng TCP — `mang`):** `MayChuPhanTich`, `ServerSocket`, `ExecutorService`, `BoXuLyMayKhach`, `BoPhanTichGiaoThuc`
  * **Tầng 3 (Nghiệp vụ xử lý văn bản — `nghiepvu`):** `BoPhanTichVanBan` (Facade), `BoTachTu` (NFC), `DichVuTanSuatTu`, `DichVuPhanTichCau`, `DichVuSoSanhTep`, `BoLocTuDung`, `DichVuCapTu`
  * **Tầng 4 (Xử lý đồng thời — `dongthoi`):** `BoPhanTichSongSong`, `ConcurrentHashMap.merge`, `KetQuaDoHieuNang`
  * **Tầng 5 (Dữ liệu & lưu trữ — `luutru` & `data/`):** Tệp văn bản UTF-8, `BoXuatCsv`, `DichVuLuuTruTrangThai`

---

## 3. Sơ đồ lớp UML
* **Tệp ảnh & nguồn:** [03-so-do-lop-uml.drawio.png](03-so-do-lop-uml.drawio.png) · [03-so-do-lop-uml.drawio](03-so-do-lop-uml.drawio)
* **Mô tả:** Đầy đủ 24 lớp / record / enum thuộc 7 gói:
  * Tầng giao diện & mạng: `MayKhachPhanTich`, `BoKetNoiMayKhach`, `MayChuPhanTich`, `BoXuLyMayKhach`, `BoPhanTichGiaoThuc`
  * Tầng nghiệp vụ & đồng thời: `BoPhanTichVanBan`, `BoTachTu`, `DichVuTanSuatTu`, `DichVuPhanTichCau`, `DichVuSoSanhTep`, `BoLocTuDung`, `DichVuCapTu`, `BoPhanTichSongSong`
  * Tầng lưu trữ: `BoXuatCsv`, `DichVuLuuTruTrangThai`
  * **Records (`model`):** `ThongKeTu`, `ThongKeCau`, `ThongKeTep`, `KetQuaSoSanh`, `KetQuaDoHieuNang`, `ThongKeCapTu`
  * **Enum (`model`):** `LenhMayKhach` (`PHAN_TICH`, `SO_SANH`, `BENCHMARK`, `THOAT`)
  * **Ngoại lệ (`ngoaile`):** `NgoaiLeXuLyTep`, `NgoaiLeLenhKhongHopLe`

---

## 4. Sơ đồ tuần tự
* **Tệp ảnh & nguồn:** [04-so-do-tuan-tu.drawio.png](04-so-do-tuan-tu.drawio.png) · [04-so-do-tuan-tu.drawio](04-so-do-tuan-tu.drawio)
* **Mô tả:** Luồng tương tác hoàn chỉnh từ khi `MayKhachPhanTich` (qua `BoKetNoiMayKhach`) gửi lệnh `PHAN_TICH data/vanban1_nfc.txt 10`, `BoXuLyMayKhach` chuyển tới `BoPhanTichGiaoThuc.xuLyLenh(...)`, gọi `BoPhanTichVanBan.phanTich(...)` phối hợp `BoTachTu.tachTu(...)` (chuẩn hóa NFC) và `DichVuTanSuatTu` (`demTanSuatTu`, `layTopN`), trả về `ThongKeTep` và gửi bảng kết quả UTF-8 kèm dấu kết thúc `<<<END>>>`.

---

## 5. Lưu đồ thuật toán phần lõi
* **Tệp ảnh & nguồn:** [05-luu-do-phan-loi.drawio.png](05-luu-do-phan-loi.drawio.png) · [05-luu-do-phan-loi.drawio](05-luu-do-phan-loi.drawio)
* **Mô tả:** Chi tiết luồng thực thi trong `BoPhanTichVanBan.phanTich(Path duongDanTep, int topN, boolean dungTuDung)`:
  * Kiểm tra tệp hợp lệ (ném `NgoaiLeXuLyTep` nếu lỗi)
  * Mở tệp an toàn bằng `Files.lines` (`try-with-resources`)
  * Chuẩn hóa Unicode qua `BoTachTu.chuanHoaUnicode` (`Normalizer.Form.NFC`)
  * Nhánh câu (`DichVuPhanTichCau`): tách câu `[.?!]+`, tính trung bình `mapToInt().average() -> OptionalDouble`
  * Nhánh từ (`BoTachTu`, `BoLocTuDung`, `DichVuTanSuatTu`): giữ gạch nối/số, lọc từ dừng qua `Stream.filter(Predicate.not)`, đếm tần suất bằng `HashMap.merge`, trích xuất Top-N kèm `Collator` tiếng Việt
  * Đóng gói vào `record ThongKeTep` và giải phóng tài nguyên tự động.
