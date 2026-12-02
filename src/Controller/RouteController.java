package Controller;

import DAO.RouteDAO;
import DAO.ScheduleDAO;
import DAO.VehicleDAO;
import Model.PriceConfig;
import Model.Route;
import Util.FormatUtil;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Konfigurasi rute: daftar, tambah (dengan harga tiket minimal titik impas), dan hapus. */
public class RouteController {

    private final RouteDAO routeDAO = new RouteDAO();
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final PriceConfigController konfigurasi = new PriceConfigController();

    public List<Route> daftar() {
        try {
            return routeDAO.findAll();
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    public List<String> namaRute() {
        List<String> nama = new ArrayList<>();
        for (Route r : daftar()) {
            nama.add(r.getName());
        }
        return nama;
    }

    /** Memastikan konfigurasi harga sudah diisi kasir; bila belum, dilempar pesan yang menjelaskannya. */
    public void pastikanKonfigurasiTersedia() {
        ambilKonfigurasi();
    }

    /**
     * Harga tiket titik impas (BEP) per penumpang untuk jarak tertentu, dipakai mengisi otomatis kolom harga.
     * Mengembalikan null bila jarak belum berupa angka yang valid.
     */
    public Long hargaTitikImpas(String teksJarak) {
        double jarak;
        try {
            jarak = FormatUtil.parseDesimal(teksJarak);
        } catch (NumberFormatException e) {
            return null;
        }
        if (jarak <= 0) {
            return null;
        }
        return hitungHargaTitikImpas(ambilKonfigurasi(), jarak);
    }

    public void tambah(String nama, String teksJarak, String teksHarga) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new BusinessException("Harap Masukkan Nama Rute Terlebih Dahulu");
        }
        double jarak;
        try {
            jarak = FormatUtil.parseDesimal(teksJarak);
        } catch (NumberFormatException e) {
            throw new BusinessException("Harap Masukkan Jarak Rute Berupa Angka");
        }
        if (jarak <= 0) {
            throw new BusinessException("Jarak rute harus lebih dari 0");
        }
        long harga;
        try {
            harga = FormatUtil.parseUang(teksHarga);
        } catch (NumberFormatException e) {
            throw new BusinessException("Harap Masukkan Harga Tiket Berupa Angka");
        }
        long minimum = hitungHargaTitikImpas(ambilKonfigurasi(), jarak);
        if (harga < minimum) {
            throw new BusinessException("Harga tiket di bawah biaya operasional. Harga minimal untuk rute ini adalah "
                    + FormatUtil.rupiah(minimum));
        }
        try {
            routeDAO.insert(new Route(nama.trim(), jarak, harga));
        } catch (SQLException e) {
            if (BusinessException.dataKembar(e)) {
                throw new BusinessException("Rute dengan nama tersebut sudah ada");
            }
            throw BusinessException.database(e);
        }
    }

    public void hapus(Route rute) {
        try {
            int jumlahJadwal = scheduleDAO.countByRoute(rute.getId());
            if (jumlahJadwal > 0) {
                throw new BusinessException("Rute " + rute.getName() + " masih dipakai pada " + jumlahJadwal
                        + " jadwal. Hapus jadwalnya terlebih dahulu.");
            }
            routeDAO.delete(rute.getId());
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    // ------------------------------------------------------------ bantu

    private PriceConfig ambilKonfigurasi() {
        PriceConfig k = konfigurasi.konfigurasiTersimpan();
        if (k == null) {
            throw new BusinessException("Konfigurasi harga belum diisi. Minta kasir mengisi menu Konfigurasi Harga terlebih dahulu.");
        }
        return k;
    }

    private long hitungHargaTitikImpas(PriceConfig k, double jarakKm) {
        long bbmPerTrip = PriceConfigController.hitungBiayaBbmPerTrip(jarakKm, k.getKmPerLiter(), k.getFuelPrice());
        return PriceConfigController.hitungHargaTitikImpas(k.getFixedCostDaily(), bbmPerTrip, k.getTargetPassengers());
    }
}
