package vn.edu.dau.ajp201.de07.dongthoi;

import vn.edu.dau.ajp201.de07.model.KetQuaDoHieuNang;
import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

public class BoPhanTichSongSong implements AutoCloseable {

    private final ExecutorService beLuong;
    private final BoPhanTichVanBan boPhanTichVanBan;

    public BoPhanTichSongSong(ExecutorService beLuong, BoPhanTichVanBan boPhanTichVanBan) {
        this.beLuong = beLuong != null ? beLuong : Executors.newFixedThreadPool(
                Math.max(1, Runtime.getRuntime().availableProcessors()));
        this.boPhanTichVanBan = boPhanTichVanBan != null ? boPhanTichVanBan : new BoPhanTichVanBan();
    }

    public BoPhanTichSongSong(int soLuong, BoPhanTichVanBan boPhanTichVanBan) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số luồng trong bể phải lớn hơn 0: " + soLuong);
        }
        this.beLuong = Executors.newFixedThreadPool(soLuong);
        this.boPhanTichVanBan = boPhanTichVanBan != null ? boPhanTichVanBan : new BoPhanTichVanBan();
    }

    public BoPhanTichSongSong(BoPhanTichVanBan boPhanTichVanBan) {
        this(Executors.newFixedThreadPool(Math.max(1, Runtime.getRuntime().availableProcessors())), boPhanTichVanBan);
    }

    public BoPhanTichSongSong() {
        this(new BoPhanTichVanBan());
    }

    public Map<String, Integer> demNhieuTep(List<Path> danhSachTep) throws NgoaiLeXuLyTep {
        if (danhSachTep == null || danhSachTep.isEmpty()) {
            return new ConcurrentHashMap<>();
        }

        for (Path tep : danhSachTep) {
            if (tep == null || !Files.exists(tep) || !Files.isRegularFile(tep)) {
                throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không hợp lệ: " + tep, tep);
            }
        }

        ConcurrentHashMap<String, Integer> bangKetQua = new ConcurrentHashMap<>();

        List<Callable<Map<String, Integer>>> danhSachTacVu = danhSachTep.stream()
                .<Callable<Map<String, Integer>>>map(tep -> () -> {
                    Map<String, Integer> tanSuatMotTep = demMotTep(tep);
                    tanSuatMotTep.forEach((tu, soLan) -> bangKetQua.merge(tu, soLan, Integer::sum));
                    return tanSuatMotTep;
                })
                .toList();

        List<Future<Map<String, Integer>>> danhSachTuongLai;
        try {
            danhSachTuongLai = beLuong.invokeAll(danhSachTacVu);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NgoaiLeXuLyTep("Quá trình xử lý song song bị gián đoạn", null, e);
        }

        for (Future<Map<String, Integer>> tuongLai : danhSachTuongLai) {
            try {
                tuongLai.get();
            } catch (ExecutionException e) {
                Throwable nguyenNhan = e.getCause();
                if (nguyenNhan instanceof NgoaiLeXuLyTep loiTep) {
                    throw loiTep;
                }
                throw new NgoaiLeXuLyTep("Lỗi xử lý tệp trong luồng con: " + nguyenNhan.getMessage(), null, nguyenNhan);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new NgoaiLeXuLyTep("Quá trình nhận kết quả song song bị gián đoạn", null, e);
            }
        }

        return bangKetQua;
    }

    public KetQuaDoHieuNang chayDoHieuNang(List<Path> danhSachTep) throws NgoaiLeXuLyTep {
        if (danhSachTep == null || danhSachTep.isEmpty()) {
            throw new NgoaiLeXuLyTep("Danh sách tệp đo hiệu năng không được để trống hoặc null");
        }
        for (Path tep : danhSachTep) {
            if (tep == null || !Files.exists(tep) || !Files.isRegularFile(tep)) {
                throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không hợp lệ: " + tep, tep);
            }
        }

        long batDauTuanTu = System.nanoTime();
        Map<String, Integer> bangTuanTu = new HashMap<>();
        for (Path tep : danhSachTep) {
            Map<String, Integer> tanSuatMotTep = demMotTep(tep);
            tanSuatMotTep.forEach((tu, soLan) -> bangTuanTu.merge(tu, soLan, Integer::sum));
        }
        long thoiLuongTuanTuNs = System.nanoTime() - batDauTuanTu;

        long batDauSongSong = System.nanoTime();
        demNhieuTep(danhSachTep);
        long thoiLuongSongSongNs = System.nanoTime() - batDauSongSong;

        long thoiGianTuanTuMs = Math.max(1, TimeUnit.NANOSECONDS.toMillis(thoiLuongTuanTuNs));
        long thoiGianSongSongMs = Math.max(1, TimeUnit.NANOSECONDS.toMillis(thoiLuongSongSongNs));
        double heSoTangToc = (double) thoiGianTuanTuMs / thoiGianSongSongMs;

        return new KetQuaDoHieuNang(thoiGianTuanTuMs, thoiGianSongSongMs, heSoTangToc);
    }

    private Map<String, Integer> demMotTep(Path duongDanTep) throws NgoaiLeXuLyTep {
        if (duongDanTep == null || !Files.exists(duongDanTep) || !Files.isRegularFile(duongDanTep)) {
            throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không hợp lệ: " + duongDanTep, duongDanTep);
        }
        try (Stream<String> danhSachDong = Files.lines(duongDanTep, StandardCharsets.UTF_8)) {
            Stream<String> luongTu = danhSachDong.flatMap(boPhanTichVanBan.layBoTachTu()::tachTu);
            return boPhanTichVanBan.layDichVuTanSuatTu().demTanSuatTu(luongTu);
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Lỗi đọc tệp văn bản: " + duongDanTep, duongDanTep, e);
        }
    }

    public void tatBeLuong() {
        if (beLuong != null && !beLuong.isShutdown()) {
            beLuong.shutdown();
            try {
                if (!beLuong.awaitTermination(3, TimeUnit.SECONDS)) {
                    beLuong.shutdownNow();
                }
            } catch (InterruptedException e) {
                beLuong.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void close() {
        tatBeLuong();
    }

    public ExecutorService layBeLuong() {
        return beLuong;
    }

    public BoPhanTichVanBan layBoPhanTichVanBan() {
        return boPhanTichVanBan;
    }
}
