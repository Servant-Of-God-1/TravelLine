package Controller;

import java.sql.SQLException;

/** Kesalahan yang pesannya layak ditampilkan langsung kepada pengguna (validasi atau aturan bisnis). */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String pesan) {
        super(pesan);
    }

    public BusinessException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    /** Membungkus kegagalan database menjadi pesan yang mudah dipahami. */
    public static BusinessException database(SQLException e) {
        return new BusinessException("Terjadi kesalahan pada database: " + e.getMessage(), e);
    }

    /** True bila SQLException berasal dari pelanggaran UNIQUE (data kembar). */
    public static boolean dataKembar(SQLException e) {
        return e.getMessage() != null && e.getMessage().contains("UNIQUE");
    }
}
