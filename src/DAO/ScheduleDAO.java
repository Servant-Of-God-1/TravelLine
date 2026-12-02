package DAO;

import Model.Schedule;
import Util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel schedules. */
public class ScheduleDAO {

    static final String SQL_INSERT = "INSERT INTO schedules (vehicle_id, route_id, departure_time, estimate_time) VALUES (?, ?, ?, ?)";
    static final String SQL_FIND_ALL = "SELECT s.id, s.vehicle_id, v.code AS vehicle_code, s.route_id, r.name AS route_name,"
            + " r.ticket_price AS route_price, s.departure_time, s.estimate_time"
            + " FROM schedules s JOIN vehicles v ON v.id = s.vehicle_id JOIN routes r ON r.id = s.route_id"
            + " ORDER BY s.departure_time, v.code";
    // Jadwal untuk rute dan jam tertentu yang kursinya belum penuh pada tanggal tersebut.
    static final String SQL_FIND_AVAILABLE = "SELECT s.id, s.vehicle_id, v.code AS vehicle_code, s.route_id, r.name AS route_name,"
            + " r.ticket_price AS route_price, s.departure_time, s.estimate_time, ? - COUNT(bs.id) AS free_seats"
            + " FROM schedules s JOIN vehicles v ON v.id = s.vehicle_id JOIN routes r ON r.id = s.route_id"
            + " LEFT JOIN booking_seats bs ON bs.schedule_id = s.id AND bs.travel_date = ?"
            + " WHERE r.name = ? AND s.departure_time = ?"
            + " GROUP BY s.id HAVING COUNT(bs.id) < ? ORDER BY v.code";
    static final String SQL_DELETE = "DELETE FROM schedules WHERE id = ?";
    static final String SQL_COUNT_BY_VEHICLE = "SELECT COUNT(*) FROM schedules WHERE vehicle_id = ?";
    static final String SQL_COUNT_BY_ROUTE = "SELECT COUNT(*) FROM schedules WHERE route_id = ?";

    public void insert(Schedule jadwal) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setLong(1, jadwal.getVehicleId());
            ps.setLong(2, jadwal.getRouteId());
            ps.setString(3, jadwal.getDepartureTime());
            ps.setString(4, jadwal.getEstimateTime());
            ps.executeUpdate();
        }
    }

    public List<Schedule> findAll() throws SQLException {
        List<Schedule> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_FIND_ALL)) {
            while (rs.next()) {
                hasil.add(petakan(rs, false));
            }
        }
        return hasil;
    }

    /**
     * @param tanggal   format yyyy-MM-dd
     * @param kapasitas jumlah kursi per kendaraan
     */
    public List<Schedule> findAvailable(String namaRute, String jamBerangkat, String tanggal, int kapasitas) throws SQLException {
        List<Schedule> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_AVAILABLE)) {
            ps.setInt(1, kapasitas);
            ps.setString(2, tanggal);
            ps.setString(3, namaRute);
            ps.setString(4, jamBerangkat);
            ps.setInt(5, kapasitas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs, true));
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

    public int countByVehicle(long vehicleId) throws SQLException {
        return hitung(SQL_COUNT_BY_VEHICLE, vehicleId);
    }

    public int countByRoute(long routeId) throws SQLException {
        return hitung(SQL_COUNT_BY_ROUTE, routeId);
    }

    private int hitung(String sql, long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Schedule petakan(ResultSet rs, boolean denganKursi) throws SQLException {
        Schedule s = new Schedule();
        s.setId(rs.getLong("id"));
        s.setVehicleId(rs.getLong("vehicle_id"));
        s.setVehicleCode(rs.getString("vehicle_code"));
        s.setRouteId(rs.getLong("route_id"));
        s.setRouteName(rs.getString("route_name"));
        s.setRoutePrice(rs.getLong("route_price"));
        s.setDepartureTime(rs.getString("departure_time"));
        s.setEstimateTime(rs.getString("estimate_time"));
        if (denganKursi) {
            s.setFreeSeats(rs.getInt("free_seats"));
        }
        return s;
    }
}
