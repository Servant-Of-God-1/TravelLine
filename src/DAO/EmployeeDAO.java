package DAO;

import Model.Employee;
import Util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel employees. */
public class EmployeeDAO {

    static final String SQL_INSERT = "INSERT INTO employees (username, password_hash, role) VALUES (?, ?, ?)";
    static final String SQL_FIND_BY_USERNAME = "SELECT id, username, password_hash, role FROM employees WHERE username = ?";
    static final String SQL_FIND_ALL = "SELECT id, username, password_hash, role FROM employees ORDER BY role, username";
    static final String SQL_DELETE = "DELETE FROM employees WHERE id = ?";
    static final String SQL_COUNT_ALL = "SELECT COUNT(*) FROM employees";
    static final String SQL_COUNT_BY_ROLE = "SELECT COUNT(*) FROM employees WHERE role = ?";

    public void insert(Employee pegawai) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setString(1, pegawai.getUsername());
            ps.setString(2, pegawai.getPasswordHash());
            ps.setString(3, pegawai.getRole());
            ps.executeUpdate();
        }
    }

    /** Mengembalikan null bila username tidak ada (pencarian tidak membedakan huruf besar/kecil). */
    public Employee findByUsername(String username) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public List<Employee> findAll() throws SQLException {
        List<Employee> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_FIND_ALL)) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public int countAll() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_COUNT_ALL)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByRole(String role) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_COUNT_BY_ROLE)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Employee petakan(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getLong("id"));
        e.setUsername(rs.getString("username"));
        e.setPasswordHash(rs.getString("password_hash"));
        e.setRole(rs.getString("role"));
        return e;
    }
}
