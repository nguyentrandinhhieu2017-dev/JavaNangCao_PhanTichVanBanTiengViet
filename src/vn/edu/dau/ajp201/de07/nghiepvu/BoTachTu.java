package vn.edu.dau.ajp201.de07.nghiepvu;

import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class BoTachTu {

    private static final Pattern BIEU_THUC_TU = Pattern.compile("[\\p{L}\\p{N}]+(?:[-.][\\p{L}\\p{N}]+)*");

    public BoTachTu() {
    }

    public String chuanHoaUnicode(String vanBan) {
        if (vanBan == null || vanBan.trim().isEmpty()) {
            return "";
        }
        return Normalizer.normalize(vanBan, Normalizer.Form.NFC);
    }

    public Stream<String> tachTu(String dong) {
        if (dong == null || dong.trim().isEmpty()) {
            return Stream.empty();
        }
        String daChuanHoa = chuanHoaUnicode(dong);
        return BIEU_THUC_TU.matcher(daChuanHoa)
                .results()
                .map(MatchResult::group)
                .map(String::toLowerCase);
    }

    public List<String> tachTuTuTep(Path duongDanTep) throws NgoaiLeXuLyTep {
        if (duongDanTep == null || duongDanTep.toString().trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null", duongDanTep);
        }
        if (!Files.exists(duongDanTep) || !Files.isRegularFile(duongDanTep)) {
            throw new NgoaiLeXuLyTep("Tệp không tồn tại hoặc không phải là tệp thông thường: " + duongDanTep, duongDanTep);
        }

        try (Stream<String> danhSachDong = Files.lines(duongDanTep, StandardCharsets.UTF_8)) {
            return danhSachDong
                    .map(this::chuanHoaUnicode)
                    .flatMap(this::tachTu)
                    .toList();
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Lỗi khi đọc tệp văn bản: " + duongDanTep, duongDanTep, e);
        }
    }

    public List<String> tachTuTuTep(String duongDanTep) throws NgoaiLeXuLyTep {
        if (duongDanTep == null || duongDanTep.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null");
        }
        return tachTuTuTep(Path.of(duongDanTep));
    }
}
