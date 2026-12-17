package vn.edu.dau.ajp201.de07.giaodien;

import vn.edu.dau.ajp201.de07.mang.BoXuLyMayKhach;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class BoKetNoiMayKhach implements AutoCloseable {

    private Socket ketNoi;
    private BufferedReader boDoc;
    private PrintWriter boGhi;

    public BoKetNoiMayKhach() {
    }

    public void ketNoi(String diaChi, int cong) throws NgoaiLeXuLyTep {
        if (diaChi == null || diaChi.isBlank()) {
            throw new NgoaiLeXuLyTep("Địa chỉ máy chủ không được null hoặc rỗng");
        }
        if (cong < 0 || cong > 65535) {
            throw new NgoaiLeXuLyTep("Cổng không hợp lệ: " + cong + " (phải từ 0 đến 65535)");
        }

        close();

        try {
            this.ketNoi = new Socket(diaChi, cong);
            this.ketNoi.setSoTimeout(10000);
            this.boDoc = new BufferedReader(
                    new InputStreamReader(this.ketNoi.getInputStream(), StandardCharsets.UTF_8));
            this.boGhi = new PrintWriter(
                    new OutputStreamWriter(this.ketNoi.getOutputStream(), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            close();
            throw new NgoaiLeXuLyTep("Không thể kết nối tới máy chủ TCP tại " + diaChi + ":" + cong + ": " + e.getMessage(), e);
        }
    }

    public String guiLenh(String lenh) throws NgoaiLeXuLyTep {
        if (lenh == null) {
            throw new IllegalArgumentException("Lệnh gửi đi không được null");
        }
        if (!daKetNoi()) {
            throw new IllegalStateException("Chưa kết nối tới máy chủ hoặc kết nối đã bị đóng.");
        }

        try {
            boGhi.println(lenh);
            StringBuilder phanHoi = new StringBuilder();
            String dong;
            while ((dong = boDoc.readLine()) != null) {
                if (BoXuLyMayKhach.DAU_HIEU_KET_THUC_PHAN_HOI.equals(dong.trim())) {
                    break;
                }
                phanHoi.append(dong).append("\n");
            }
            return phanHoi.toString();
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Lỗi giao tiếp khi gửi lệnh tới máy chủ: " + e.getMessage(), e);
        }
    }

    public boolean daKetNoi() {
        return ketNoi != null && ketNoi.isConnected() && !ketNoi.isClosed();
    }

    @Override
    public void close() {
        if (boGhi != null) {
            try {
                boGhi.close();
            } catch (Exception ignored) {
            }
            boGhi = null;
        }
        if (boDoc != null) {
            try {
                boDoc.close();
            } catch (Exception ignored) {
            }
            boDoc = null;
        }
        if (ketNoi != null) {
            try {
                if (!ketNoi.isClosed()) {
                    ketNoi.close();
                }
            } catch (IOException ignored) {
            }
            ketNoi = null;
        }
    }
}
