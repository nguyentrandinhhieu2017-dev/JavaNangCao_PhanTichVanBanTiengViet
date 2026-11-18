package vn.edu.dau.ajp201.de07.ngoaile;

/**
 * Ngoại lệ ném ra khi máy khách gửi lệnh không đúng định dạng hoặc thiếu tham số.
 * Phục vụ chức năng: F14 (Giao thức lệnh văn bản).
 */
public class InvalidCommandException extends Exception {
    private final String rawCommand;

    public InvalidCommandException(String message) {
        super(message);
        this.rawCommand = "";
    }

    public InvalidCommandException(String message, String rawCommand) {
        super(message);
        this.rawCommand = rawCommand;
    }

    public String getRawCommand() {
        return rawCommand;
    }
}
