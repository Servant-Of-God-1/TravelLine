package DAO;

import Model.Route;
import Util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel routes. */
public class RouteDAO {

    static final String SQL_INSERT = "INSERT INTO routes (name, distance_km, ticket_price) VALUES (?, ?, ?)";
    static final String SQL_FIND_ALL = "SELECT id, name, distance_km, ticket_price FROM routes ORDER BY name";
    static final String SQL_FIND_BY_NAME = "SELECT id, name, distance_km, ticket_price FROM routes WHERE name = ?";
    static final String SQL_DELETE = "DELETE FROM routes WHERE id = ?";

    public void insert(Route rute) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setString(1, rute.getName());
            ps.setDouble(2, rute.getDistanceKm());
            ps.setLong(3, rute.getTicketPrice());
            ps.executeUpdate();
        }
    }

    public List<Route> findAll() throws SQLException {
        List<Route> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_FIND_ALL)) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    /** Mengembalikan null bila nama rute tidak ditemukan. */
    public Route findByName(String nama) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_NAME)) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Route petakan(ResultSet rs) throws SQLException {
        Route r = new Route();
        r.setId(rs.getLong("id"));
        r.setName(rs.getString("name"));
        r.setDistanceKm(rs.getDouble("distance_km"));
        r.setTicketPrice(rs.getLong("ticket_price"));
        return r;
    }
}
