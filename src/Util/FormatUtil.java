package Util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/** Format dan konversi tanggal, jam, serta mata uang rupiah. */
public final class FormatUtil {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    public static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    public static final DateTimeFormatter FORMAT_WAKTU_DB = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private FormatUtil() {
    }

    /** 90000 menjadi "Rp 90.000". */
    public static String rupiah(long nilai) {
        NumberFormat nf = NumberFormat.getIntegerInstance(INDONESIA);
        nf.setGroupingUsed(true);
        return "Rp " + nf.format(nilai);
    }

    /** 120.0 menjadi "120 km", 12.5 menjadi "12,5 km". */
    public static String jarak(double km) {
        NumberFormat nf = NumberFormat.getNumberInstance(INDONESIA);
        nf.setMaximumFractionDigits(2);
        return nf.format(km) + " km";
    }

    /** Mengambil angka dari teks seperti "100.000" atau "Rp 100000". Hanya digit yang dipakai. */
    public static long parseUang(String teks) {
        if (teks == null) {
            throw new NumberFormatException("kosong");
        }
        String digit = teks.replaceAll("[^0-9]", "");
        if (digit.isEmpty()) {
            throw new NumberFormatException("tidak ada angka");
        }
        return Long.parseLong(digit);
    }

    /** Mengubah teks seperti "12,5" atau "12.5" menjadi 12.5. */
    public static double parseDesimal(String teks) {
        if (teks == null) {
            throw new NumberFormatException("kosong");
        }
        String bersih = teks.trim().replace(',', '.');
        if (!bersih.matches("\\d+(\\.\\d+)?")) {
            throw new NumberFormatException("bukan angka: " + teks);
        }
        return Double.parseDouble(bersih);
    }

    /** Jam dari JSpinner bertipe tanggal menjadi teks "HH:mm". */
    public static String jamDariDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime().format(FORMAT_JAM);
    }

    public static LocalDate tanggalDariDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /** "08:30" menjadi LocalTime, atau null bila formatnya salah. */
    public static LocalTime parseJam(String teks) {
        try {
            return LocalTime.parse(teks, FORMAT_JAM);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
