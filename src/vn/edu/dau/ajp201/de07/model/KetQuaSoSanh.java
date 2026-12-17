package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public record KetQuaSoSanh(
        Set<String> tuChung,
        Set<String> tuRiengTep1,
        Set<String> tuRiengTep2
) implements Serializable {

    public KetQuaSoSanh {
        tuChung = (tuChung == null)
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(tuChung));
        tuRiengTep1 = (tuRiengTep1 == null)
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(tuRiengTep1));
        tuRiengTep2 = (tuRiengTep2 == null)
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(tuRiengTep2));
    }

    public double tiLeTuongDong() {
        int kichThuocHop = tuChung.size() + tuRiengTep1.size() + tuRiengTep2.size();
        if (kichThuocHop == 0) {
            return 0.0;
        }
        return (double) tuChung.size() / kichThuocHop;
    }

    public double layTiLeTuongDong() {
        return tiLeTuongDong();
    }

    public double phanTramTuongDong() {
        return tiLeTuongDong() * 100.0;
    }
}
