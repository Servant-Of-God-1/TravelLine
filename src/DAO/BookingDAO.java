package DAO;

import Model.Booking;
import Util.DatabaseConnection;
import Util.FormatUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/** Akses data tabel bookings dan booking_seats. */
public class BookingDAO {

    static final String SQL_TAKEN_SEATS = "SELECT seat_no FROM booking_seats WHERE schedule_id = ? AND travel_date = ?";
    static final String SQL_COUNT_UPCOMING = "SELECT COUNT(*) FROM booking_seats WHERE schedule_id = ? AND travel_date >= ?";
    static final String SQL_INSERT_BOOKING = "INSERT INTO bookings (passenger_name, schedule_id, route_name, vehicle_code,"
            + " departure_time, travel_date, seat_count, price_per_seat, total_price, payment_method, paid_amount,"
            + " change_amount, cashier, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    static final String SQL_LAST_ID = "SELECT last_insert_rowid()";
    static final String SQL_INSERT_SEAT = "INSERT INTO booking_seats (booking_id, schedule_id, travel_date, seat_no) VALUES (?, ?, ?, ?)";

    /** Nomor kursi yang sudah terjual pada jadwal dan tanggal tersebut. */
    public Set<Integer> findTakenSeats(long scheduleId, LocalDate tanggal) throws SQLException {
        Set<Integer> hasil = new HashSet<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_TAKEN_SEATS)) {
            ps.setLong(1, scheduleId);
            ps.setString(2, tanggal.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(rs.getInt(1));
                }
            }
        }
        return hasil;
    }

    /** Jumlah kursi terjual untuk jadwal ini mulai tanggal tertentu (dipakai sebelum jadwal dihapus). */
    public int countSeatsFrom(long scheduleId, LocalDate mulaiTanggal) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_COUNT_UPCOMING)) {
            ps.setLong(1, scheduleId);
            ps.setString(2, mulaiTanggal.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Menyimpan pemesanan beserta seluruh kursinya dalam satu transaksi.
     * Bila ada kursi yang sudah terjual (UNIQUE gagal), semuanya dibatalkan dan SQLException dilempar.
     * ID hasil penyimpanan diisikan ke objek booking.
     */
    public void insert(Booking b) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_BOOKING)) {
                    ps.setString(1, b.getPassengerName());
                    ps.setLong(2, b.getScheduleId());
                    ps.setString(3, b.getRouteName());
                    ps.setString(4, b.getVehicleCode());
                    ps.setString(5, b.getDepartureTime());
                    ps.setString(6, b.getTravelDate().toString());
                    ps.setInt(7, b.getSeats().size());
                    ps.setLong(8, b.getPricePerSeat());
                    ps.setLong(9, b.getTotalPrice());
                    ps.setString(10, b.getPaymentMethod());
                    ps.setLong(11, b.getPaidAmount());
                    ps.setLong(12, b.getChangeAmount());
                    ps.setString(13, b.getCashier());
                    ps.setString(14, b.getCreatedAt().format(FormatUtil.FORMAT_WAKTU_DB));
                    ps.executeUpdate();
                }
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery(SQL_LAST_ID)) {
                    if (rs.next()) {
                        b.setId(rs.getLong(1));
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_SEAT)) {
                    for (int kursi : b.getSeats()) {
                        ps.setLong(1, b.getId());
                        ps.setLong(2, b.getScheduleId());
                        ps.setString(3, b.getTravelDate().toString());
                        ps.setInt(4, kursi);
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
