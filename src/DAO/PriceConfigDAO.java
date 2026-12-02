package DAO;

import Model.PriceConfig;
import Util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Akses data tabel price_config (hanya satu baris, selalu id = 1; menyimpan lagi berarti menimpa). */
public class PriceConfigDAO {

    static final String SQL_FIND = "SELECT fuel_price, km_per_liter, routine_check, driver_emergency, salary, vehicle_rent,"
            + " vehicle_operational, vehicle_emergency, unit_maintenance, vehicle_tax, business_tax, unit_depreciation,"
            + " target_passengers, fixed_cost_daily FROM price_config WHERE id = 1";
    static final String SQL_SAVE = "INSERT OR REPLACE INTO price_config (id, fuel_price, km_per_liter, routine_check,"
            + " driver_emergency, salary, vehicle_rent, vehicle_operational, vehicle_emergency, unit_maintenance,"
            + " vehicle_tax, business_tax, unit_depreciation, target_passengers, fixed_cost_daily)"
            + " VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    /** Mengembalikan null bila kasir belum pernah mengisi konfigurasi harga. */
    public PriceConfig find() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_FIND)) {
            if (!rs.next()) {
                return null;
            }
            PriceConfig k = new PriceConfig();
            k.setFuelPrice(rs.getDouble("fuel_price"));
            k.setKmPerLiter(rs.getDouble("km_per_liter"));
            k.setRoutineCheck(rs.getDouble("routine_check"));
            k.setDriverEmergency(rs.getDouble("driver_emergency"));
            k.setSalary(rs.getDouble("salary"));
            k.setVehicleRent(rs.getDouble("vehicle_rent"));
            k.setVehicleOperational(rs.getDouble("vehicle_operational"));
            k.setVehicleEmergency(rs.getDouble("vehicle_emergency"));
            k.setUnitMaintenance(rs.getDouble("unit_maintenance"));
            k.setVehicleTax(rs.getDouble("vehicle_tax"));
            k.setBusinessTax(rs.getDouble("business_tax"));
            k.setUnitDepreciation(rs.getDouble("unit_depreciation"));
            k.setTargetPassengers(rs.getInt("target_passengers"));
            k.setFixedCostDaily(rs.getLong("fixed_cost_daily"));
            return k;
        }
    }

    public void save(PriceConfig k) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_SAVE)) {
            ps.setDouble(1, k.getFuelPrice());
            ps.setDouble(2, k.getKmPerLiter());
            ps.setDouble(3, k.getRoutineCheck());
            ps.setDouble(4, k.getDriverEmergency());
            ps.setDouble(5, k.getSalary());
            ps.setDouble(6, k.getVehicleRent());
            ps.setDouble(7, k.getVehicleOperational());
            ps.setDouble(8, k.getVehicleEmergency());
            ps.setDouble(9, k.getUnitMaintenance());
            ps.setDouble(10, k.getVehicleTax());
            ps.setDouble(11, k.getBusinessTax());
            ps.setDouble(12, k.getUnitDepreciation());
            ps.setInt(13, k.getTargetPassengers());
            ps.setLong(14, k.getFixedCostDaily());
            ps.executeUpdate();
        }
    }
}
