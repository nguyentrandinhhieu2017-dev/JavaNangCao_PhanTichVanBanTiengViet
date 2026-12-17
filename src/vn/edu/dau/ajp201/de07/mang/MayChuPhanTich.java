package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MayChuPhanTich {

    private final int cong;
    private final int kichThuocBeLuong;
    private final BoPhanTichVanBan boPhanTichVanBan;
    private ServerSocket mayChuSocket;
    private ExecutorService beLuongMayKhach;
    private volatile boolean dangChay;
    private final CountDownLatch chotKhoiDong;

    public MayChuPhanTich(int cong, int kichThuocBeLuong) {
        this(cong, kichThuocBeLuong, new BoPhanTichVanBan());
    }

    public MayChuPhanTich(int cong, int kichThuocBeLuong, BoPhanTichVanBan boPhanTichVanBan) {
        if (cong < 0 || cong > 65535) {
            throw new IllegalArgumentException("Cổng không hợp lệ: " + cong + " (phải từ 0 đến 65535)");
        }
        if (kichThuocBeLuong <= 0) {
            throw new IllegalArgumentException("Số luồng trong bể phải lớn hơn 0: " + kichThuocBeLuong);
        }
        this.cong = cong;
        this.kichThuocBeLuong = kichThuocBeLuong;
        this.boPhanTichVanBan = boPhanTichVanBan != null ? boPhanTichVanBan : new BoPhanTichVanBan();
        this.dangChay = false;
        this.chotKhoiDong = new CountDownLatch(1);
    }

    public void khoiDong() {
        if (dangChay) {
            return;
        }
        dangChay = true;
        beLuongMayKhach = Executors.newFixedThreadPool(kichThuocBeLuong);

        try (ServerSocket ss = new ServerSocket(cong)) {
            this.mayChuSocket = ss;
            chotKhoiDong.countDown();
            System.out.println("Máy chủ TCP đang lắng nghe tại cổng " + ss.getLocalPort()
                    + " với bể " + kichThuocBeLuong + " luồng.");

            while (dangChay && !ss.isClosed()) {
                try {
                    Socket ketNoiKhach = ss.accept();
                    if (!dangChay || ss.isClosed()) {
                        if (ketNoiKhach != null && !ketNoiKhach.isClosed()) {
                            ketNoiKhach.close();
                        }
                        break;
                    }
                    beLuongMayKhach.submit(new BoXuLyMayKhach(ketNoiKhach, boPhanTichVanBan));
                } catch (SocketException e) {
                    if (!dangChay || ss.isClosed()) {
                        break;
                    }
                    System.err.println("Lỗi tiếp nhận kết nối mạng: " + e.getMessage());
                } catch (IOException e) {
                    if (dangChay && !ss.isClosed()) {
                        System.err.println("Lỗi vào ra khi nhận kết nối: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            if (dangChay) {
                System.err.println("Không thể khởi động máy chủ tại cổng " + cong + ": " + e.getMessage());
            }
        } finally {
            chotKhoiDong.countDown();
            dungLai();
        }
    }

    public void dungLai() {
        dangChay = false;
        if (mayChuSocket != null && !mayChuSocket.isClosed()) {
            try {
                mayChuSocket.close();
            } catch (IOException ignored) {
            }
        }
        if (beLuongMayKhach != null && !beLuongMayKhach.isShutdown()) {
            beLuongMayKhach.shutdown();
            try {
                if (!beLuongMayKhach.awaitTermination(2, TimeUnit.SECONDS)) {
                    beLuongMayKhach.shutdownNow();
                }
            } catch (InterruptedException e) {
                beLuongMayKhach.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean choKhoiDong(long thoiGianCho, TimeUnit donVi) throws InterruptedException {
        boolean daSanSang = chotKhoiDong.await(thoiGianCho, donVi);
        return daSanSang && dangChay();
    }

    public ServerSocket layMayChuSocket() {
        return mayChuSocket;
    }

    public int layCong() {
        if (mayChuSocket != null && !mayChuSocket.isClosed()) {
            return mayChuSocket.getLocalPort();
        }
        return cong;
    }

    public boolean dangChay() {
        return dangChay && mayChuSocket != null && !mayChuSocket.isClosed();
    }

    public static void main(String[] args) {
        int cong = 9999;
        int soLuong = 10;
        if (args.length > 0) {
            try {
                cong = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        }
        if (args.length > 1) {
            try {
                soLuong = Integer.parseInt(args[1]);
            } catch (NumberFormatException ignored) {
            }
        }

        MayChuPhanTich mayChu = new MayChuPhanTich(cong, soLuong);
        Runtime.getRuntime().addShutdownHook(new Thread(mayChu::dungLai));
        mayChu.khoiDong();
    }
}
