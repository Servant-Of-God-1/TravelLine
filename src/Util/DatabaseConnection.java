package Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Pembuat koneksi ke database SQLite TravelLine.
 * File database (travelline.db) dibuat otomatis di folder kerja aplikasi,
 * begitu juga seluruh tabelnya saat koneksi pertama kali dibuka.
 */
public final class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:travelline.db";
    private static boolean tabelSiap = false;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            // Dilaporkan dengan pesan yang jelas saat getConnection() dipanggil.
        }
    }

    private DatabaseConnection() {
    }
    public static synchronized Connection getConnection() throws SQLException {
        Connection koneksi;
        try {
            koneksi = DriverManager.getConnection(URL);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
                throw new SQLException("Driver SQLite (sqlite-jdbc) belum ditambahkan ke Libraries proyek.", e);
            }
            throw e;
        }
        try (Statement st = koneksi.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        if (!tabelSiap) {
            try {
                buatTabel(koneksi);
                tabelSiap = true;
            } catch (SQLException e) {
                koneksi.close();
                throw e;
            }
        }
        return koneksi;
    }

    private static void buatTabel(Connection koneksi) throws SQLException {
        try (Statement st = koneksi.createStatement()) {
            for (String sql : SKEMA) {
                st.execute(sql);
            }
        }
    }

    static final String[] SKEMA = {
        "CREATE TABLE IF NOT EXISTS employees ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " username TEXT NOT NULL UNIQUE COLLATE NOCASE,"
        + " password_hash TEXT NOT NULL,"
        + " role TEXT NOT NULL CHECK (role IN ('admin','kasir','sopir')))",

        "CREATE TABLE IF NOT EXISTS vehicles ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " code TEXT NOT NULL UNIQUE COLLATE NOCASE)",

        "CREATE TABLE IF NOT EXISTS routes ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " name TEXT NOT NULL UNIQUE COLLATE NOCASE,"
        + " distance_km REAL NOT NULL CHECK (distance_km > 0),"
        + " ticket_price INTEGER NOT NULL CHECK (ticket_price >= 0))",

        "CREATE TABLE IF NOT EXISTS schedules ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " vehicle_id INTEGER NOT NULL REFERENCES vehicles(id) ON DELETE RESTRICT,"
        + " route_id INTEGER NOT NULL REFERENCES routes(id) ON DELETE RESTRICT,"
        + " departure_time TEXT NOT NULL,"
        + " estimate_time TEXT NOT NULL,"
        + " CHECK (departure_time < estimate_time))",

        "CREATE TABLE IF NOT EXISTS price_config ("
        + " id INTEGER PRIMARY KEY CHECK (id = 1),"
        + " fuel_price REAL NOT NULL,"
        + " km_per_liter REAL NOT NULL,"
        + " routine_check REAL NOT NULL,"
        + " driver_emergency REAL NOT NULL,"
        + " salary REAL NOT NULL,"
        + " vehicle_rent REAL NOT NULL,"
        + " vehicle_operational REAL NOT NULL,"
        + " vehicle_emergency REAL NOT NULL,"
        + " unit_maintenance REAL NOT NULL,"
        + " vehicle_tax REAL NOT NULL,"
        + " business_tax REAL NOT NULL,"
        + " unit_depreciation REAL NOT NULL,"
        + " target_passengers INTEGER NOT NULL,"
        + " fixed_cost_daily INTEGER NOT NULL)",

        // Data pemesanan disalin (snapshot) agar riwayat tetap utuh walau jadwalnya dihapus.
        "CREATE TABLE IF NOT EXISTS bookings ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " passenger_name TEXT NOT NULL,"
        + " schedule_id INTEGER REFERENCES schedules(id) ON DELETE SET NULL,"
        + " route_name TEXT NOT NULL,"
        + " vehicle_code TEXT NOT NULL,"
        + " departure_time TEXT NOT NULL,"
        + " travel_date TEXT NOT NULL,"
        + " seat_count INTEGER NOT NULL,"
        + " price_per_seat INTEGER NOT NULL,"
        + " total_price INTEGER NOT NULL,"
        + " payment_method TEXT NOT NULL,"
        + " paid_amount INTEGER NOT NULL,"
        + " change_amount INTEGER NOT NULL,"
        + " cashier TEXT,"
        + " created_at TEXT NOT NULL)",

        // UNIQUE mencegah satu kursi terjual dua kali pada jadwal dan tanggal yang sama.
        "CREATE TABLE IF NOT EXISTS booking_seats ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " booking_id INTEGER NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,"
        + " schedule_id INTEGER REFERENCES schedules(id) ON DELETE SET NULL,"
        + " travel_date TEXT NOT NULL,"
        + " seat_no INTEGER NOT NULL CHECK (seat_no BETWEEN 1 AND 15),"
        + " UNIQUE (schedule_id, travel_date, seat_no))"
    };
}
