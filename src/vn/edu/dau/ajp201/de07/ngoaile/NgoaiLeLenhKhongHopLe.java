package vn.edu.dau.ajp201.de07.ngoaile;

public class NgoaiLeLenhKhongHopLe extends Exception {
    private final String lenhTho;

    public NgoaiLeLenhKhongHopLe(String thongBao) {
        super(thongBao);
        this.lenhTho = "";
    }

    public NgoaiLeLenhKhongHopLe(String thongBao, String lenhTho) {
        super(thongBao);
        this.lenhTho = lenhTho;
    }

    public String layLenhTho() {
        return lenhTho;
    }
}
