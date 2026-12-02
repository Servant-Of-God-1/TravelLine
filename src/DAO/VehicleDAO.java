package DAO;

import Model.Vehicle;
import Util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel vehicles. */
public class VehicleDAO {

    static final String SQL_INSERT = "INSERT INTO vehicles (code) VALUES (?)";
    static final String SQL_FIND_ALL = "SELECT id, code FROM vehicles ORDER BY code";
    static final String SQL_DELETE = "DELETE FROM vehicles WHERE id = ?";
    static final String SQL_COUNT_ALL = "SELECT COUNT(*) FROM vehicles";
    // Kendaraan kosong = tidak punya jadwal yang jamnya beririsan dengan rentang [berangkat, estimasi].
    static final String SQL_FIND_FREE = "SELECT v.id, v.code FROM vehicles v WHERE NOT EXISTS ("
            + " SELECT 1 FROM schedules s WHERE s.vehicle_id = v.id"
            + " AND s.departure_time < ? AND ? < s.estimate_time) ORDER BY v.code";

    public void insert(Vehicle kendaraan) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setString(1, kendaraan.getCode());
            ps.executeUpdate();
        }
    }

    public List<Vehicle> findAll() throws SQLException {
        List<Vehicle> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_FIND_ALL)) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    /** Kendaraan yang belum terpakai jadwal lain pada rentang jam berangkat sampai jam estimasi (format HH:mm). */
    public List<Vehicle> findFree(String jamBerangkat, String jamEstimasi) throws SQLException {
        List<Vehicle> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_FREE)) {
            ps.setString(1, jamEstimasi);
            ps.setString(2, jamBerangkat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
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

    private Vehicle petakan(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setId(rs.getLong("id"));
        v.setCode(rs.getString("code"));
        return v;
    }
}
