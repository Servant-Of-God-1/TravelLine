package Controller;

import DAO.EmployeeDAO;
import Model.Employee;
import Util.PasswordUtil;
import Util.Sesi;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/** Konfigurasi tenaga kerja: daftar, tambah, dan hapus pegawai. */
public class EmployeeController {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public List<Employee> daftar() {
        try {
            return employeeDAO.findAll();
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    /** Pilihan di combo box (Sopir, Admin, Cashir/Kasir) menjadi nilai role di database. Null bila belum memilih. */
    public static String peranDariLabel(String label) {
        if (label == null) {
            return null;
        }
        switch (label.trim().toLowerCase()) {
            case "admin":
                return "admin";
            case "kasir":
            case "cashir":
            case "cashier":
                return "kasir";
            case "sopir":
                return "sopir";
            default:
                return null;
        }
    }

    public static String labelDariPeran(String role) {
        if ("admin".equals(role)) {
            return "Admin";
        }
        if ("kasir".equals(role)) {
            return "Kasir";
        }
        return "Sopir";
    }

    public void tambah(String username, String labelProfesi, char[] password, char[] konfirmasi) {
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("Harap Masukkan Username Terlebih Dahulu");
        }
        String peran = peranDariLabel(labelProfesi);
        if (peran == null) {
            throw new BusinessException("Harap Pilih Profesi Terlebih Dahulu");
        }
        if (password == null || password.length == 0 || konfirmasi == null || konfirmasi.length == 0) {
            throw new BusinessException("Harap Masukkan Password Terlebih Dahulu");
        }
        if (!Arrays.equals(password, konfirmasi)) {
            throw new BusinessException("Harap Masukkan Password Dengan Benar");
        }
        try {
            employeeDAO.insert(new Employee(username.trim(), PasswordUtil.hash(password), peran));
        } catch (SQLException e) {
            if (BusinessException.dataKembar(e)) {
                throw new BusinessException("Username sudah dipakai pegawai lain");
            }
            throw BusinessException.database(e);
        }
    }

    public void hapus(Employee pegawai) {
        if (pegawai.getUsername().equalsIgnoreCase(Sesi.getUsername())) {
            throw new BusinessException("Akun yang sedang digunakan tidak dapat dihapus");
        }
        try {
            if ("admin".equals(pegawai.getRole()) && employeeDAO.countByRole("admin") <= 1) {
                throw new BusinessException("Admin terakhir tidak dapat dihapus");
            }
            employeeDAO.delete(pegawai.getId());
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }
}
