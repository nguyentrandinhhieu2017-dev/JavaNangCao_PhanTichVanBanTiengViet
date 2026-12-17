package vn.edu.dau.ajp201.de07.mang;

import vn.edu.dau.ajp201.de07.nghiepvu.BoPhanTichVanBan;
import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeLenhKhongHopLe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class BoXuLyMayKhach implements Runnable {

    public static final String DAU_HIEU_KET_THUC_PHAN_HOI = "<<<END>>>";

    private final Socket ketNoi;
    private final BoPhanTichVanBan boPhanTichVanBan;
    private final BoPhanTichGiaoThuc boPhanTichGiaoThuc;

    public BoXuLyMayKhach(Socket ketNoi, BoPhanTichVanBan boPhanTichVanBan) {
        this(ketNoi, boPhanTichVanBan, new BoPhanTichGiaoThuc());
    }

    public BoXuLyMayKhach(Socket ketNoi, BoPhanTichVanBan boPhanTichVanBan, BoPhanTichGiaoThuc boPhanTichGiaoThuc) {
        this.ketNoi = ketNoi;
        this.boPhanTichVanBan = boPhanTichVanBan;
        this.boPhanTichGiaoThuc = boPhanTichGiaoThuc != null ? boPhanTichGiaoThuc : new BoPhanTichGiaoThuc();
    }

    @Override
    public void run() {
        try (
            Socket ketNoiKhach = this.ketNoi;
            BufferedReader boDoc = new BufferedReader(
                    new InputStreamReader(ketNoiKhach.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter boGhi = new PrintWriter(
                    new OutputStreamWriter(ketNoiKhach.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String dong;
            while ((dong = boDoc.readLine()) != null) {
                dong = dong.trim();
                if (dong.isEmpty()) {
                    continue;
                }

                try {
                    String phanHoi = boPhanTichGiaoThuc.xuLyLenh(dong, boPhanTichVanBan);
                    guiPhanHoi(boGhi, phanHoi);
                    if (phanHoi != null && phanHoi.startsWith(BoPhanTichGiaoThuc.TIN_HIEU_NGAT_KET_NOI)) {
                        break;
                    }
                } catch (NgoaiLeLenhKhongHopLe e) {
                    guiPhanHoi(boGhi, "[LỖI CÚ PHÁP] " + e.getMessage());
                } catch (Exception e) {
                    guiPhanHoi(boGhi, "[LỖI HỆ THỐNG] " + e.getMessage());
                }
            }
        } catch (IOException ignored) {
        }
    }

    public void guiPhanHoi(PrintWriter boGhi, String phanHoi) {
        if (phanHoi != null) {
            boGhi.print(phanHoi);
            if (!phanHoi.endsWith("\n")) {
                boGhi.println();
            }
        }
        boGhi.println(DAU_HIEU_KET_THUC_PHAN_HOI);
    }
}
