package Controller;

import java.sql.SQLException;

public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String pesan) {
        super(pesan);
    }

    public BusinessException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    public static BusinessException database(SQLException e) {
        return new BusinessException("Terjadi kesalahan pada database: " + e.getMessage(), e);
    }

    public static boolean dataKembar(SQLException e) {
        return e.getMessage() != null && e.getMessage().contains("UNIQUE");
    }
}
