package vn.edu.dau.ajp201.de07.luutru;

import vn.edu.dau.ajp201.de07.ngoaile.NgoaiLeXuLyTep;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class DichVuLuuTruTrangThai {

    public DichVuLuuTruTrangThai() {
    }

    public void luuTrangThai(Object duLieu, Path duongDanXuat) throws NgoaiLeXuLyTep {
        kiemTraDuongDan(duongDanXuat);
        if (duLieu == null) {
            throw new NgoaiLeXuLyTep("Dữ liệu cần lưu không được null", duongDanXuat);
        }

        chuanBiThuMucCha(duongDanXuat);

        try (ObjectOutputStream luongGhi = new ObjectOutputStream(Files.newOutputStream(duongDanXuat))) {
            luongGhi.writeObject(duLieu);
            luongGhi.flush();
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Lỗi vào ra khi lưu trạng thái đối tượng xuống tệp: " + duongDanXuat, duongDanXuat, e);
        }
    }

    public void luuTrangThai(Object duLieu, String duongDanXuat) throws NgoaiLeXuLyTep {
        if (duongDanXuat == null || duongDanXuat.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null");
        }
        luuTrangThai(duLieu, Path.of(duongDanXuat.trim()));
    }

    public Object napTrangThai(Path duongDanDoc) throws NgoaiLeXuLyTep {
        kiemTraDuongDan(duongDanDoc);
        if (!Files.exists(duongDanDoc) || !Files.isRegularFile(duongDanDoc)) {
            throw new NgoaiLeXuLyTep("Tệp trạng thái không tồn tại hoặc không phải là tệp: " + duongDanDoc, duongDanDoc);
        }

        try (ObjectInputStream luongDoc = new ObjectInputStream(Files.newInputStream(duongDanDoc))) {
            return luongDoc.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new NgoaiLeXuLyTep("Lỗi khi đọc hoặc giải tuần tự hóa tệp trạng thái: " + duongDanDoc, duongDanDoc, e);
        }
    }

    public Object napTrangThai(String duongDanDoc) throws NgoaiLeXuLyTep {
        if (duongDanDoc == null || duongDanDoc.trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null");
        }
        return napTrangThai(Path.of(duongDanDoc.trim()));
    }

    private void kiemTraDuongDan(Path duongDan) throws NgoaiLeXuLyTep {
        if (duongDan == null || duongDan.toString().trim().isEmpty()) {
            throw new NgoaiLeXuLyTep("Đường dẫn tệp không được rỗng hoặc null", duongDan);
        }
    }

    private void chuanBiThuMucCha(Path duongDan) throws NgoaiLeXuLyTep {
        try {
            Path thuMucCha = duongDan.toAbsolutePath().getParent();
            if (thuMucCha != null && !Files.exists(thuMucCha)) {
                Files.createDirectories(thuMucCha);
            }
        } catch (IOException e) {
            throw new NgoaiLeXuLyTep("Không thể tạo thư mục cha cho tệp: " + duongDan, duongDan, e);
        }
    }
}
