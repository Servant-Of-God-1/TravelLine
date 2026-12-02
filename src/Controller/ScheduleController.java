package Controller;

import DAO.BookingDAO;
import DAO.RouteDAO;
import DAO.ScheduleDAO;
import DAO.VehicleDAO;
import Model.Route;
import Model.Schedule;
import Model.Vehicle;
import Util.FormatUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Konfigurasi jadwal: daftar, tambah, dan hapus jadwal keberangkatan. */
public class ScheduleController {

    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final RouteDAO routeDAO = new RouteDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    public List<Schedule> daftar() {
        try {
            return scheduleDAO.findAll();
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    /** Jam dalam format HH:mm. */
    public void tambah(String kodeKendaraan, String namaRute, String jamBerangkat, String jamEstimasi) {
        LocalTime berangkat = FormatUtil.parseJam(jamBerangkat);
        LocalTime estimasi = FormatUtil.parseJam(jamEstimasi);
        if (berangkat == null || estimasi == null) {
            throw new BusinessException("Harap Masukkan Jam Keberangkatan dan Jam Estimasi");
        }
        if (!estimasi.isAfter(berangkat)) {
            throw new BusinessException("Jam estimasi harus setelah jam keberangkatan");
        }
        if (namaRute == null || namaRute.trim().isEmpty()) {
            throw new BusinessException("Belum ada rute. Tambahkan rute terlebih dahulu.");
        }
        if (kodeKendaraan == null || kodeKendaraan.trim().isEmpty()) {
            throw new BusinessException("Tidak ada kendaraan yang kosong pada rentang jam tersebut");
        }
        try {
            Vehicle kendaraan = null;
            for (Vehicle v : vehicleDAO.findFree(jamBerangkat, jamEstimasi)) {
                if (v.getCode().equalsIgnoreCase(kodeKendaraan)) {
                    kendaraan = v;
                }
            }
            if (kendaraan == null) {
                throw new BusinessException("Kendaraan " + kodeKendaraan + " tidak kosong pada rentang jam tersebut");
            }
            Route rute = routeDAO.findByName(namaRute);
            if (rute == null) {
                throw new BusinessException("Rute " + namaRute + " tidak ditemukan");
            }
            Schedule jadwal = new Schedule();
            jadwal.setVehicleId(kendaraan.getId());
            jadwal.setRouteId(rute.getId());
            jadwal.setDepartureTime(jamBerangkat);
            jadwal.setEstimateTime(jamEstimasi);
            scheduleDAO.insert(jadwal);
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    public void hapus(Schedule jadwal) {
        try {
            int terjual = bookingDAO.countSeatsFrom(jadwal.getId(), LocalDate.now());
            if (terjual > 0) {
                throw new BusinessException("Jadwal ini sudah memiliki " + terjual
                        + " kursi terjual untuk hari ini atau tanggal mendatang, sehingga tidak dapat dihapus.");
            }
            scheduleDAO.delete(jadwal.getId());
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }
}
