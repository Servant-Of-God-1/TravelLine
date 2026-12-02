package Controller;

import DAO.ScheduleDAO;
import DAO.VehicleDAO;
import Model.Vehicle;
import Util.FormatUtil;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Konfigurasi kendaraan: daftar, tambah, hapus, serta pencarian kendaraan yang kosong untuk sebuah jadwal. */
public class VehicleController {

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();

    public List<Vehicle> daftar() {
        try {
            return vehicleDAO.findAll();
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    public void tambah(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new BusinessException("Harap Masukkan Kode Kendaraan Terlebih Dahulu");
        }
        try {
            vehicleDAO.insert(new Vehicle(kode.trim()));
        } catch (SQLException e) {
            if (BusinessException.dataKembar(e)) {
                throw new BusinessException("Kode kendaraan sudah terdaftar");
            }
            throw BusinessException.database(e);
        }
    }

    public void hapus(Vehicle kendaraan) {
        try {
            int jumlahJadwal = scheduleDAO.countByVehicle(kendaraan.getId());
            if (jumlahJadwal > 0) {
                throw new BusinessException("Kendaraan " + kendaraan.getCode() + " masih dipakai pada " + jumlahJadwal
                        + " jadwal. Hapus jadwalnya terlebih dahulu.");
            }
            vehicleDAO.delete(kendaraan.getId());
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    /**
     * Kendaraan yang kosong pada rentang jam berangkat sampai jam estimasi (format HH:mm).
     * Bila rentang jam belum valid (estimasi tidak setelah berangkat) hasilnya daftar kosong.
     */
    public List<Vehicle> kendaraanKosong(String jamBerangkat, String jamEstimasi) {
        LocalTime berangkat = FormatUtil.parseJam(jamBerangkat);
        LocalTime estimasi = FormatUtil.parseJam(jamEstimasi);
        if (berangkat == null || estimasi == null || !estimasi.isAfter(berangkat)) {
            return new ArrayList<>();
        }
        try {
            return vehicleDAO.findFree(jamBerangkat, jamEstimasi);
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }
}
