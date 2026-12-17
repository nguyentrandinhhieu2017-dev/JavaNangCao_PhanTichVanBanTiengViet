package vn.edu.dau.ajp201.de07.model;

import java.io.Serializable;
import java.util.List;

public record ThongKeTep(
        String tenTep,
        int tongSoTu,
        List<ThongKeTu> tuPhoBienNhat,
        ThongKeCau thongKeCau
) implements Serializable {
}
