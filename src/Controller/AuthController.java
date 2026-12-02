package Controller;

import DAO.EmployeeDAO;
import Model.Employee;
import Util.PasswordUtil;
import Util.Sesi;
import java.sql.SQLException;

/** Alur login. */
public class AuthController {

    /** Akun bawaan yang dibuat otomatis bila belum ada satu pun pegawai, agar aplikasi bisa dimasuki pertama kali. */
    public static final String ADMIN_AWAL_USERNAME = "admin";
    public static final String ADMIN_AWAL_PASSWORD = "admin123";

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    /** Memeriksa username dan password lalu mencatat sesi. Role dikembalikan lewat Employee.getRole(). */
    public Employee login(String username, char[] password) {
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("Harap Masukkan Username Terlebih Dahulu");
        }
        if (password == null || password.length == 0) {
            throw new BusinessException("Harap Masukkan Password Terlebih Dahulu");
        }
        try {
            siapkanAkunAwal();
            Employee pegawai = employeeDAO.findByUsername(username.trim());
            if (pegawai == null || !PasswordUtil.verifikasi(password, pegawai.getPasswordHash())) {
                throw new BusinessException("Username atau Password Salah");
            }
            if ("sopir".equals(pegawai.getRole())) {
                throw new BusinessException("Akun sopir tidak memiliki akses ke aplikasi ini");
            }
            Sesi.masuk(pegawai.getUsername(), pegawai.getRole());
            return pegawai;
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    public void logout() {
        Sesi.keluar();
    }

    private void siapkanAkunAwal() throws SQLException {
        if (employeeDAO.countAll() == 0) {
            employeeDAO.insert(new Employee(ADMIN_AWAL_USERNAME,
                    PasswordUtil.hash(ADMIN_AWAL_PASSWORD.toCharArray()), "admin"));
        }
    }
}
