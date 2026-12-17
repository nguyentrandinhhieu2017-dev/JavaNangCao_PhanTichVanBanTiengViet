package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.model.KetQuaSoSanh;

import java.util.*;

public class DichVuSoSanhTep {

    public DichVuSoSanhTep() {
    }

    public KetQuaSoSanh soSanh(Map<String, Integer> tuTep1, Map<String, Integer> tuTep2) {
        Set<String> khoa1 = (tuTep1 != null) ? tuTep1.keySet() : Collections.emptySet();
        Set<String> khoa2 = (tuTep2 != null) ? tuTep2.keySet() : Collections.emptySet();

        Set<String> tuChung = layTuChung(khoa1, khoa2);
        Set<String> tuRieng1 = layTuRieng(khoa1, khoa2);
        Set<String> tuRieng2 = layTuRieng(khoa2, khoa1);

        return new KetQuaSoSanh(tuChung, tuRieng1, tuRieng2);
    }

    public Set<String> layTuChung(Set<String> tap1, Set<String> tap2) {
        if (tap1 == null || tap1.isEmpty() || tap2 == null || tap2.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> ketQua = new TreeSet<>(tap1);
        ketQua.retainAll(tap2);
        return ketQua;
    }

    public Set<String> layPhanGiao(Set<String> tap1, Set<String> tap2) {
        return layTuChung(tap1, tap2);
    }

    public Set<String> layTuRieng(Set<String> tap1, Set<String> tap2) {
        if (tap1 == null || tap1.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> ketQua = new TreeSet<>(tap1);
        if (tap2 != null && !tap2.isEmpty()) {
            ketQua.removeAll(tap2);
        }
        return ketQua;
    }

    public Set<String> layPhanHieu(Set<String> tap1, Set<String> tap2) {
        return layTuRieng(tap1, tap2);
    }

    public double tinhDoTuongDong(Set<String> tap1, Set<String> tap2) {
        if (tap1 == null && tap2 == null) {
            return 0.0;
        }
        Set<String> t1 = (tap1 != null) ? tap1 : Collections.emptySet();
        Set<String> t2 = (tap2 != null) ? tap2 : Collections.emptySet();

        Set<String> tapHop = new HashSet<>(t1);
        tapHop.addAll(t2);
        if (tapHop.isEmpty()) {
            return 0.0;
        }

        Set<String> phanGiao = new HashSet<>(t1);
        phanGiao.retainAll(t2);
        return (double) phanGiao.size() / tapHop.size();
    }
}
