package Controller;

import DAO.PriceConfigDAO;
import DAO.VehicleDAO;
import Model.PriceConfig;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.SQLException;

/**
 * Konfigurasi harga oleh kasir (halaman PriceConfiguration) beserta rumus biaya operasional dan harga titik impas.
 * Satu objek menampung isian dari tiap langkah (mingguan, bulanan, 6 bulan, tahunan, prediksi)
 * sampai akhirnya disimpan; menyimpan ulang kapan pun menimpa konfigurasi sebelumnya.
 */
public class PriceConfigController {

    /** Banyaknya perjalanan per hari yang dipakai pada rumus harga tiket titik impas. */
    public static final int TOTAL_TRIP_HARI = 4;
    /** Kapasitas kursi satu kendaraan; target penumpang per hari tidak boleh melebihinya. */
    public static final int MAKS_TARGET_PENUMPANG = 15;

    private final PriceConfigDAO priceConfigDAO = new PriceConfigDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();

    private final PriceConfig draf = new PriceConfig();
    private boolean mingguanTerisi;
    private boolean bulananTerisi;
    private boolean enamBulanTerisi;
    private boolean tahunanTerisi;
    private boolean prediksiTerisi;

    // ------------------------------------------------------------ isian per langkah

    /** Langkah 1: biaya operasional per minggu. */
    public void isiMingguan(double hargaBbm, double jarakPerLiter, double pemeriksaanRutin, double daruratDriver) {
        if (hargaBbm <= 0) {
            throw new BusinessException("Harga bahan bakar harus lebih dari 0");
        }
        if (jarakPerLiter <= 0) {
            throw new BusinessException("Jarak tempuh per liter harus lebih dari 0");
        }
        tolakNegatif(pemeriksaanRutin, daruratDriver);
        draf.setFuelPrice(hargaBbm);
        draf.setKmPerLiter(jarakPerLiter);
        draf.setRoutineCheck(pemeriksaanRutin);
        draf.setDriverEmergency(daruratDriver);
        mingguanTerisi = true;
    }

    /** Langkah 2: biaya operasional per bulan. */
    public void isiBulanan(double gaji, double sewaArmada, double operasionalArmada, double daruratArmada) {
        tolakNegatif(gaji, sewaArmada, operasionalArmada, daruratArmada);
        draf.setSalary(gaji);
        draf.setVehicleRent(sewaArmada);
        draf.setVehicleOperational(operasionalArmada);
        draf.setVehicleEmergency(daruratArmada);
        bulananTerisi = true;
    }

    /** Langkah 3: biaya operasional per 6 bulan. */
    public void isiEnamBulanan(double pemeliharaanUnit) {
        tolakNegatif(pemeliharaanUnit);
        draf.setUnitMaintenance(pemeliharaanUnit);
        enamBulanTerisi = true;
    }

    /** Langkah 4: biaya operasional per tahun. */
    public void isiTahunan(double pajakKendaraan, double pajakUsaha, double penyusutanUnit) {
        tolakNegatif(pajakKendaraan, pajakUsaha, penyusutanUnit);
        draf.setVehicleTax(pajakKendaraan);
        draf.setBusinessTax(pajakUsaha);
        draf.setUnitDepreciation(penyusutanUnit);
        tahunanTerisi = true;
    }

    /** Langkah 5: prediksi jumlah penumpang per hari. */
    public void isiPrediksi(double targetPenumpang) {
        if (targetPenumpang < 1 || targetPenumpang > MAKS_TARGET_PENUMPANG || targetPenumpang != Math.floor(targetPenumpang)) {
            throw new BusinessException("Target penumpang per hari harus berupa bilangan bulat 1 sampai " + MAKS_TARGET_PENUMPANG);
        }
        draf.setTargetPassengers((int) targetPenumpang);
        prediksiTerisi = true;
    }

    /**
     * Menghitung biaya tetap harian lalu menyimpan seluruh konfigurasi ke database.
     * Biaya tetap harian bergantung pada jumlah kendaraan saat ini, jadi dihitung ulang setiap kali disimpan.
     */
    public PriceConfig simpan() {
        if (!(mingguanTerisi && bulananTerisi && enamBulanTerisi && tahunanTerisi && prediksiTerisi)) {
            throw new BusinessException("Data konfigurasi belum lengkap");
        }
        try {
            int jumlahKendaraan = vehicleDAO.countAll();
            if (jumlahKendaraan == 0) {
                throw new BusinessException("Belum ada kendaraan terdaftar. Minta admin menambahkan kendaraan terlebih dahulu.");
            }
            draf.setFixedCostDaily(hitungBiayaTetapHarian(draf, jumlahKendaraan));
            priceConfigDAO.save(draf);
            return draf;
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    /** Konfigurasi yang tersimpan saat ini, atau null bila belum pernah diisi. */
    public PriceConfig konfigurasiTersimpan() {
        try {
            return priceConfigDAO.find();
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    // ------------------------------------------------------------ rumus

    /**
     * B_tetap_hari (dibulatkan ke atas) =
     * ((Pemeriksaan_Rutin + Dana_Darurat_Driver) / 5)
     * + ((Gaji/20 + Sewa/20 + Operasional_Armada/20 + Dana_Darurat_Armada/20) / jumlah_kendaraan)
     * + (Pemeliharaan_Unit / 120)
     * + ((Pajak_Unit + Pajak_Usaha + Penyusutan_Unit) / 240)
     */
    public static long hitungBiayaTetapHarian(PriceConfig k, int jumlahKendaraan) {
        return hitungBiayaTetapHarian(k.getRoutineCheck(), k.getDriverEmergency(), k.getSalary(), k.getVehicleRent(),
                k.getVehicleOperational(), k.getVehicleEmergency(), k.getUnitMaintenance(), k.getVehicleTax(),
                k.getBusinessTax(), k.getUnitDepreciation(), jumlahKendaraan);
    }

    public static long hitungBiayaTetapHarian(double pemeriksaanRutin, double daruratDriver, double gaji,
            double sewaArmada, double operasionalArmada, double daruratArmada, double pemeliharaanUnit,
            double pajakKendaraan, double pajakUsaha, double penyusutanUnit, int jumlahKendaraan) {
        if (jumlahKendaraan <= 0) {
            throw new IllegalArgumentException("jumlahKendaraan harus lebih dari 0");
        }
        MathContext mc = MathContext.DECIMAL128;
        BigDecimal mingguan = bd(pemeriksaanRutin).add(bd(daruratDriver)).divide(BigDecimal.valueOf(5), mc);
        BigDecimal bulanan = bd(gaji).divide(BigDecimal.valueOf(20), mc)
                .add(bd(sewaArmada).divide(BigDecimal.valueOf(20), mc))
                .add(bd(operasionalArmada).divide(BigDecimal.valueOf(20), mc))
                .add(bd(daruratArmada).divide(BigDecimal.valueOf(20), mc))
                .divide(BigDecimal.valueOf(jumlahKendaraan), mc);
        BigDecimal enamBulan = bd(pemeliharaanUnit).divide(BigDecimal.valueOf(120), mc);
        BigDecimal tahunan = bd(pajakKendaraan).add(bd(pajakUsaha)).add(bd(penyusutanUnit))
                .divide(BigDecimal.valueOf(240), mc);
        return bulatAtas(mingguan.add(bulanan).add(enamBulan).add(tahunan));
    }

    /** B_BBM_trip (dibulatkan ke atas) = (Jarak_Rute / jarak_tempuh_per_liter) * Harga_BBM. */
    public static long hitungBiayaBbmPerTrip(double jarakRuteKm, double jarakPerLiter, double hargaBbm) {
        if (jarakPerLiter <= 0) {
            throw new IllegalArgumentException("jarakPerLiter harus lebih dari 0");
        }
        BigDecimal liter = bd(jarakRuteKm).divide(bd(jarakPerLiter), MathContext.DECIMAL128);
        return bulatAtas(liter.multiply(bd(hargaBbm)));
    }

    /** Harga_Tiket_BEP (dibulatkan ke atas) = (B_tetap_hari + B_BBM_trip * Total_Trip_Hari) / Target_Penumpang_Hari. */
    public static long hitungHargaTitikImpas(long biayaTetapHari, long biayaBbmTrip, int targetPenumpangHari) {
        if (targetPenumpangHari <= 0) {
            throw new IllegalArgumentException("targetPenumpangHari harus lebih dari 0");
        }
        BigDecimal total = BigDecimal.valueOf(biayaTetapHari)
                .add(BigDecimal.valueOf(biayaBbmTrip).multiply(BigDecimal.valueOf(TOTAL_TRIP_HARI)));
        return bulatAtas(total.divide(BigDecimal.valueOf(targetPenumpangHari), MathContext.DECIMAL128));
    }

    // ------------------------------------------------------------ bantu

    private static BigDecimal bd(double nilai) {
        return BigDecimal.valueOf(nilai);
    }

    private static long bulatAtas(BigDecimal nilai) {
        return nilai.setScale(0, RoundingMode.CEILING).longValueExact();
    }

    private static void tolakNegatif(double... nilai) {
        for (double n : nilai) {
            if (n < 0) {
                throw new BusinessException("Nilai biaya tidak boleh negatif");
            }
        }
    }
}
