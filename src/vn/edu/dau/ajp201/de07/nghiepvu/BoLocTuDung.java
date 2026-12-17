package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class BoLocTuDung {

    public static final Set<String> TU_DUNG_MAC_DINH = Set.of(
            "và", "của", "là", "các", "những", "trong", "cho", "với", "được", "có",
            "một", "này", "đó", "khi", "người", "đã", "sẽ", "thì", "về", "tại",
            "như", "nhưng", "mà", "ở", "bằng", "rất", "nhiều", "theo", "từ", "lại",
            "ra", "lên", "đến", "qua", "vào", "nếu", "thế", "vì", "do", "nữa",
            "đều", "hơn", "cũng", "bởi", "làm", "lúc", "cùng", "nên", "chỉ", "đang",
            "bị", "tự", "cả", "phải", "biết", "sự", "việc", "sau", "trước", "rồi",
            "đi", "họ", "chúng", "tôi", "bạn", "anh", "chị", "em", "ông", "bà",
            "nó", "ấy", "đây", "đâu", "sao", "ai", "gì", "nào", "mỗi", "mọi",
            "toàn", "bộ", "khác", "thêm", "nhất", "đầu", "cuối", "giữa"
    );

    private final Set<String> tapTuDung = new HashSet<>();

    public BoLocTuDung() {
        Path duongDanViet = Path.of("data/stopwords_vi.txt");
        Path duongDanMacDinh = Path.of("data/stopwords.txt");

        boolean daNap = false;
        if (Files.exists(duongDanViet) && Files.isRegularFile(duongDanViet)) {
            try {
                napTuTep(duongDanViet);
                daNap = true;
            } catch (NgoaiLeXuLyTep ignored) {
            }
        } else if (Files.exists(duongDanMacDinh) && Files.isRegularFile(duongDanMacDinh)) {
            try {
                napTuTep(duongDanMacDinh);
                daNap = true;
            } catch (NgoaiLeXuLyTep ignored) {
            }
        }

        if (!daNap || tapTuDung.isEmpty()) {
            napTuDungMacDinh();
        }
    }

    public BoLocTuDung(Set<String> tuKhoiTao) {
        if (tuKhoiTao != null) {
            tuKhoiTao.forEach(tu -> {
                if (tu != null && !tu.trim().isEmpty()) {
                    tapTuDung.add(chuanHoa(tu));
                }
            });
        }
    }

    public BoLocTuDung(Path duongDanTuDung) throws NgoaiLeXuLyTep {
        napTuTep(duongDanTuDung);
    }

    public void napTuTep(Path duongDanTuDung) throws NgoaiLeXuLyTep {
        if (duongDanTuDung == null) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp từ dừng không được null", duongDanTuDung);
        }
        if (!Files.exists(duongDanTuDung) || !Files.isRegularFile(duongDanTuDung)) {
            throw new NgoaiLeXuLyTep("Tệp từ dừng không tồn tại hoặc không phải là tệp: " + duongDanTuDung, duongDanTuDung);
        }

        Set<String> danhSachMoi = new HashSet<>();
        try (Stream<String> luongDong = Files.lines(duongDanTuDung, StandardCharsets.UTF_8)) {
            luongDong.map(String::trim)
                    .filter(dong -> !dong.isEmpty() && !dong.startsWith("#"))
                    .map(this::chuanHoa)
                    .forEach(danhSachMoi::add);
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Lỗi vào ra khi đọc tệp từ dừng: " + duongDanTuDung, duongDanTuDung, e);
        }

        this.tapTuDung.clear();
        this.tapTuDung.addAll(danhSachMoi);
    }

    public void napTuTep(String chuoiDuongDan) throws NgoaiLeXuLyTep {
        if (chuoiDuongDan == null || chuoiDuongDan.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp từ dừng không được rỗng hoặc null");
        }
        napTuTep(Path.of(chuoiDuongDan.trim()));
    }

    public void napTuDungMacDinh() {
        this.tapTuDung.clear();
        for (String tu : TU_DUNG_MAC_DINH) {
            this.tapTuDung.add(chuanHoa(tu));
        }
    }

    public boolean laTuDung(String tu) {
        if (tu == null) {
            return false;
        }
        String daCatKhoangTrang = tu.trim();
        if (daCatKhoangTrang.isEmpty()) {
            return false;
        }
        return tapTuDung.contains(chuanHoa(daCatKhoangTrang));
    }

    public Stream<String> loc(Stream<String> luongTu) {
        if (luongTu == null) {
            return Stream.empty();
        }
        return luongTu.filter(Predicate.not(this::laTuDung));
    }

    public Set<String> layDanhSachTuDung() {
        return Collections.unmodifiableSet(tapTuDung);
    }

    public int kichThuoc() {
        return tapTuDung.size();
    }

    private String chuanHoa(String tu) {
        return Normalizer.normalize(tu.trim(), Normalizer.Form.NFC).toLowerCase();
    }
}
