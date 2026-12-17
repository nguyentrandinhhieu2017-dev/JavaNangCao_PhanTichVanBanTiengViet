package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.ThongKeCapTu;

import java.text.Collator;
import java.text.Normalizer;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DichVuCapTu {

    private Map<String, Integer> bangTanSuat;

    public DichVuCapTu() {
        this.bangTanSuat = new HashMap<>();
    }

    public Map<String, Integer> trichXuatCapTu(List<String> danhSachTu) {
        if (danhSachTu == null || danhSachTu.size() < 2) {
            this.bangTanSuat = new HashMap<>();
            return new HashMap<>();
        }

        Map<String, Integer> ketQua = new HashMap<>();
        for (int i = 0; i < danhSachTu.size() - 1; i++) {
            String tu1 = chuanHoaTu(danhSachTu.get(i));
            String tu2 = chuanHoaTu(danhSachTu.get(i + 1));

            if (tu1.isEmpty() || tu2.isEmpty()) {
                continue;
            }

            String capTu = tu1 + " " + tu2;
            ketQua.merge(capTu, 1, Integer::sum);
        }

        this.bangTanSuat = ketQua;
        return ketQua;
    }

    public List<ThongKeCapTu> layTopCapTu(Map<String, Integer> bangTanSuatCapTu, int n) {
        if (bangTanSuatCapTu == null || bangTanSuatCapTu.isEmpty() || n <= 0) {
            return List.of();
        }

        Collator boSoSanhViet = Collator.getInstance(Locale.of("vi", "VN"));
        Comparator<Map.Entry<String, Integer>> boSapXep = Comparator
                .<Map.Entry<String, Integer>, Integer>comparing(Map.Entry::getValue, Comparator.reverseOrder())
                .thenComparing(Map.Entry::getKey, boSoSanhViet);

        return bangTanSuatCapTu.entrySet().stream()
                .sorted(boSapXep)
                .limit(n)
                .map(muc -> new ThongKeCapTu(muc.getKey(), muc.getValue()))
                .toList();
    }

    public List<ThongKeCapTu> layTopCapTu(int n) {
        return layTopCapTu(this.bangTanSuat, n);
    }

    public Map<String, Integer> layBangTanSuat() {
        return bangTanSuat != null ? Collections.unmodifiableMap(bangTanSuat) : Map.of();
    }

    private String chuanHoaTu(String tu) {
        if (tu == null) {
            return "";
        }
        String daCatKhoangTrang = tu.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(daCatKhoangTrang, Normalizer.Form.NFC);
    }
}
