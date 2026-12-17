package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.ThongKeTu;

import java.text.Collator;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Stream;

public class DichVuTanSuatTu {
    private final BoLocTuDung boLocTuDung;
    private static final Locale NGON_NGU_VIET = Locale.of("vi", "VN");

    public DichVuTanSuatTu() {
        this(null);
    }

    public DichVuTanSuatTu(BoLocTuDung boLocTuDung) {
        this.boLocTuDung = boLocTuDung;
    }

    public Map<String, Integer> demTanSuatTu(Stream<String> luongTu) {
        if (luongTu == null) {
            return new HashMap<>();
        }

        Map<String, Integer> bangTanSuat = new HashMap<>();
        luongTu.filter(Objects::nonNull)
                .map(String::trim)
                .filter(tu -> !tu.isEmpty())
                .map(tu -> Normalizer.normalize(tu, Normalizer.Form.NFC))
                .map(String::toLowerCase)
                .forEach(tu -> bangTanSuat.merge(tu, 1, Integer::sum));

        return bangTanSuat;
    }

    public List<ThongKeTu> layTopN(Map<String, Integer> bangTanSuat, int n) {
        if (bangTanSuat == null || bangTanSuat.isEmpty() || n <= 0) {
            return Collections.emptyList();
        }

        Collator boSoSanhViet = Collator.getInstance(NGON_NGU_VIET);
        Comparator<Map.Entry<String, Integer>> boSapXep =
                Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry::getKey, boSoSanhViet);

        return bangTanSuat.entrySet().stream()
                .filter(muc -> muc.getKey() != null && muc.getValue() != null)
                .sorted(boSapXep)
                .limit(n)
                .map(muc -> new ThongKeTu(muc.getKey(), muc.getValue()))
                .toList();
    }

    public Map<String, Integer> sapXepTheoBangChuCai(Map<String, Integer> bangTanSuat) {
        Collator boSoSanhViet = Collator.getInstance(NGON_NGU_VIET);
        Map<String, Integer> bangDaSapXep = new TreeMap<>(boSoSanhViet);

        if (bangTanSuat != null) {
            bangTanSuat.forEach((tu, soLan) -> {
                if (tu != null && soLan != null) {
                    bangDaSapXep.put(tu, soLan);
                }
            });
        }

        return bangDaSapXep;
    }
}
