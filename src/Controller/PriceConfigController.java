package Controller;

import DAO.PriceConfigDAO;
import DAO.VehicleDAO;
import Model.PriceConfig;
import View.FrontUI.CashierScreen;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.SQLException;

public class PriceConfigController {
    public static final int TOTAL_TRIP_HARI = 4;
    public static final int MAKS_TARGET_PENUMPANG = 15;

    private final PriceConfigDAO priceConfigDAO = new PriceConfigDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();

    private final PriceConfig draf = new PriceConfig();
    private boolean mingguanTerisi;
    private boolean bulananTerisi;
    private boolean enamBulanTerisi;
    private boolean tahunanTerisi;
    private boolean prediksiTerisi;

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
    
    public void isiBulanan(double gaji, double sewaArmada, double operasionalArmada, double daruratArmada) {
        tolakNegatif(gaji, sewaArmada, operasionalArmada, daruratArmada);
        draf.setSalary(gaji);
        draf.setVehicleRent(sewaArmada);
        draf.setVehicleOperational(operasionalArmada);
        draf.setVehicleEmergency(daruratArmada);
        bulananTerisi = true;
    }

    public void isiEnamBulanan(double pemeliharaanUnit) {
        tolakNegatif(pemeliharaanUnit);
        draf.setUnitMaintenance(pemeliharaanUnit);
        enamBulanTerisi = true;
    }

    public void isiTahunan(double pajakKendaraan, double pajakUsaha, double penyusutanUnit) {
        tolakNegatif(pajakKendaraan, pajakUsaha, penyusutanUnit);
        draf.setVehicleTax(pajakKendaraan);
        draf.setBusinessTax(pajakUsaha);
        draf.setUnitDepreciation(penyusutanUnit);
        tahunanTerisi = true;
    }

    public void isiPrediksi(double targetPenumpang) {
        if (targetPenumpang < 1 || targetPenumpang > MAKS_TARGET_PENUMPANG || targetPenumpang != Math.floor(targetPenumpang)) {
            throw new BusinessException("Target penumpang per hari harus berupa bilangan bulat 1 sampai " + MAKS_TARGET_PENUMPANG);
        }
        draf.setTargetPassengers((int) targetPenumpang);
        prediksiTerisi = true;
    }
    
    public boolean adaKendaraan() {
        try {
            return vehicleDAO.countAll() > 0;
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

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

    public PriceConfig konfigurasiTersimpan() {
        try {
            return priceConfigDAO.find();
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    public static long hitungBiayaTetapHarian(PriceConfig k, int jumlahKendaraan) {
        return hitungBiayaTetapHarian(k.getRoutineCheck(), k.getDriverEmergency(), k.getSalary(), k.getVehicleRent(),
                k.getVehicleOperational(), k.getVehicleEmergency(), k.getUnitMaintenance(), k.getVehicleTax(),
                k.getBusinessTax(), k.getUnitDepreciation(), jumlahKendaraan);
    }

    public static long hitungBiayaTetapHarian(double pemeriksaanRutin, double daruratDriver, double gaji,
            double sewaArmada, double operasionalArmada, double daruratArmada, double pemeliharaanUnit,
            double pajakKendaraan, double pajakUsaha, double penyusutanUnit, int jumlahKendaraan) {
        if (jumlahKendaraan <= 0) {
            throw new IllegalArgumentException("jumlah Kendaraan harus lebih dari 0");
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

    public static long hitungBiayaBbmPerTrip(double jarakRuteKm, double jarakPerLiter, double hargaBbm) {
        if (jarakPerLiter <= 0) {
            throw new IllegalArgumentException("jarak/Liter harus lebih dari 0");
        }
        BigDecimal liter = bd(jarakRuteKm).divide(bd(jarakPerLiter), MathContext.DECIMAL128);
        return bulatAtas(liter.multiply(bd(hargaBbm)));
    }

    public static long hitungHargaTitikImpas(long biayaTetapHari, long biayaBbmTrip, int targetPenumpangHari) {
        if (targetPenumpangHari <= 0) {
            throw new IllegalArgumentException("target Penumpang/Hari harus lebih dari 0");
        }
        BigDecimal total = BigDecimal.valueOf(biayaTetapHari)
                .add(BigDecimal.valueOf(biayaBbmTrip).multiply(BigDecimal.valueOf(TOTAL_TRIP_HARI)));
        return bulatAtas(total.divide(BigDecimal.valueOf(targetPenumpangHari), MathContext.DECIMAL128));
    }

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
