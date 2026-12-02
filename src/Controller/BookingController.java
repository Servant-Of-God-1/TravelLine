package Controller;

import DAO.BookingDAO;
import DAO.RouteDAO;
import DAO.ScheduleDAO;
import Model.Booking;
import Model.Route;
import Model.Schedule;
import Util.FormatUtil;
import Util.Sesi;
import Util.SimplePdf;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Alur pemesanan tiket oleh kasir: pilih jadwal dan kursi, pembayaran, lalu cetak struk PDF. */
public class BookingController {

    /** Jumlah kursi pada setiap kendaraan (kursi1 sampai kursi15 di BookTicketsLive). */
    public static final int JUMLAH_KURSI = 15;
    public static final String METODE_TUNAI = "Tunai";
    public static final String METODE_QRIS = "QRIS";
    public static final String METODE_TRANSFER = "Transfer";
    /** Folder tempat struk PDF disimpan, relatif terhadap folder kerja aplikasi. */
    public static final String FOLDER_STRUK = "struk";

    private final BookingDAO bookingDAO = new BookingDAO();
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final RouteDAO routeDAO = new RouteDAO();

    public List<String> namaRute() {
        try {
            List<String> nama = new ArrayList<>();
            for (Route r : routeDAO.findAll()) {
                nama.add(r.getName());
            }
            return nama;
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    /**
     * Jadwal pada rute dan jam keberangkatan (HH:mm) tersebut yang kursinya belum penuh pada tanggal itu.
     * Kendaraan yang kursinya sudah penuh sengaja tidak ikut dikembalikan.
     */
    public List<Schedule> jadwalTersedia(String namaRute, String jamBerangkat, LocalDate tanggal) {
        if (namaRute == null || jamBerangkat == null || tanggal == null) {
            return Collections.emptyList();
        }
        try {
            return scheduleDAO.findAvailable(namaRute, jamBerangkat, tanggal.toString(), JUMLAH_KURSI);
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    public Set<Integer> kursiTerisi(long idJadwal, LocalDate tanggal) {
        try {
            return bookingDAO.findTakenSeats(idJadwal, tanggal);
        } catch (SQLException e) {
            throw BusinessException.database(e);
        }
    }

    /**
     * Menyusun pemesanan dari input kasir, termasuk harga = harga tiket rute * jumlah kursi.
     * Belum disimpan; penyimpanan terjadi setelah pembayaran lewat {@link #simpanPembayaran}.
     */
    public Booking buatPemesanan(String namaPenumpang, Schedule jadwal, LocalDate tanggal, List<Integer> kursi) {
        if (namaPenumpang == null || namaPenumpang.trim().isEmpty()) {
            throw new BusinessException("Harap Masukkan Nama Penumpang Terlebih Dahulu");
        }
        if (jadwal == null) {
            throw new BusinessException("Harap Pilih Kode Kendaraan Terlebih Dahulu");
        }
        if (tanggal == null) {
            throw new BusinessException("Harap Pilih Tanggal Keberangkatan Terlebih Dahulu");
        }
        if (kursi == null || kursi.isEmpty()) {
            throw new BusinessException("Harap Pilih Kursi Terlebih Dahulu");
        }
        Set<Integer> terisi = kursiTerisi(jadwal.getId(), tanggal);
        for (int nomor : kursi) {
            if (terisi.contains(nomor)) {
                throw new BusinessException("Kursi nomor " + nomor + " sudah terisi. Silakan pilih kursi lain.");
            }
        }
        List<Integer> urut = new ArrayList<>(kursi);
        Collections.sort(urut);

        Booking b = new Booking();
        b.setPassengerName(namaPenumpang.trim());
        b.setScheduleId(jadwal.getId());
        b.setRouteName(jadwal.getRouteName());
        b.setVehicleCode(jadwal.getVehicleCode());
        b.setDepartureTime(jadwal.getDepartureTime());
        b.setTravelDate(tanggal);
        b.setSeats(urut);
        b.setPricePerSeat(jadwal.getRoutePrice());
        b.setTotalPrice(jadwal.getRoutePrice() * urut.size());
        return b;
    }

    /** Kembalian = uang diterima - harga tiket (negatif berarti uangnya masih kurang). */
    public static long hitungKembalian(long totalHarga, long uangDiterima) {
        return uangDiterima - totalHarga;
    }

    /**
     * Memvalidasi pembayaran dan menyimpan pemesanan ke database.
     * Pembayaran cashless (QRIS/Transfer) bernilai sama dengan harga tiket; tunai memakai uang yang diterima kasir.
     */
    public void simpanPembayaran(Booking b, String metode, String teksUangDiterima) {
        if (!METODE_TUNAI.equals(metode) && !METODE_QRIS.equals(metode) && !METODE_TRANSFER.equals(metode)) {
            throw new BusinessException("Harap Pilih Metode Pembayaran Terlebih Dahulu");
        }
        long diterima = b.getTotalPrice();
        if (METODE_TUNAI.equals(metode)) {
            if (teksUangDiterima == null || teksUangDiterima.trim().isEmpty()) {
                throw new BusinessException("Harap Masukkan Uang yang Diterima Terlebih Dahulu");
            }
            try {
                diterima = FormatUtil.parseUang(teksUangDiterima);
            } catch (NumberFormatException e) {
                throw new BusinessException("Uang yang diterima harus berupa angka");
            }
            if (diterima < b.getTotalPrice()) {
                throw new BusinessException("Uang yang diterima kurang dari biaya tiket ("
                        + FormatUtil.rupiah(b.getTotalPrice()) + ")");
            }
        }
        b.setPaymentMethod(metode);
        b.setPaidAmount(diterima);
        b.setChangeAmount(hitungKembalian(b.getTotalPrice(), diterima));
        b.setCashier(Sesi.getUsername() == null ? "-" : Sesi.getUsername());
        b.setCreatedAt(LocalDateTime.now());
        try {
            bookingDAO.insert(b);
        } catch (SQLException e) {
            if (BusinessException.dataKembar(e)) {
                throw new BusinessException("Kursi yang dipilih baru saja dipesan pihak lain. Silakan ulangi pemesanan.");
            }
            throw BusinessException.database(e);
        }
    }

    public static String nomorTransaksi(Booking b) {
        return String.format("TL-%06d", b.getId());
    }

    /** Membuat struk pembayaran berformat PDF dan mengembalikan file-nya. Dipanggil setelah pembayaran tersimpan. */
    public File cetakStruk(Booking b) {
        SimplePdf pdf = new SimplePdf(300, 22);
        pdf.tambahBaris("TRAVELLINE", 16, true, true, 0);
        pdf.tambahBaris("Konsumen Puas, Kami Senang", 8, false, true, 0);
        pdf.tambahGaris('=');
        pdf.tambahBaris("STRUK PEMBAYARAN TIKET", 10, true, true, 0);
        pdf.tambahGaris('-');
        baris(pdf, "No. Transaksi", nomorTransaksi(b));
        baris(pdf, "Waktu", b.getCreatedAt().format(FormatUtil.FORMAT_WAKTU));
        baris(pdf, "Kasir", b.getCashier());
        pdf.tambahGaris('-');
        baris(pdf, "Penumpang", b.getPassengerName());
        baris(pdf, "Rute", b.getRouteName());
        baris(pdf, "Kendaraan", b.getVehicleCode());
        baris(pdf, "Berangkat", b.getTravelDate().format(FormatUtil.FORMAT_TANGGAL) + " " + b.getDepartureTime());
        baris(pdf, "No. Kursi", daftarKursi(b.getSeats()));
        pdf.tambahGaris('-');
        baris(pdf, "Harga/Kursi", FormatUtil.rupiah(b.getPricePerSeat()));
        baris(pdf, "Jumlah Kursi", String.valueOf(b.getSeats().size()));
        pdf.tambahBaris(etiket("TOTAL") + FormatUtil.rupiah(b.getTotalPrice()), 9, true, false, LEBAR_ETIKET);
        baris(pdf, "Pembayaran", b.getPaymentMethod());
        if (METODE_TUNAI.equals(b.getPaymentMethod())) {
            baris(pdf, "Diterima", FormatUtil.rupiah(b.getPaidAmount()));
            baris(pdf, "Kembalian", FormatUtil.rupiah(b.getChangeAmount()));
        }
        pdf.tambahGaris('=');
        pdf.tambahBaris("Terima kasih telah memilih TravelLine", 8, false, true, 0);
        pdf.tambahBaris("Selamat jalan", 8, false, true, 0);

        File berkas = new File(FOLDER_STRUK, "Struk_" + nomorTransaksi(b).replace("-", "") + ".pdf");
        try {
            pdf.simpan(berkas);
        } catch (IOException e) {
            throw new BusinessException("Struk PDF gagal dibuat: " + e.getMessage(), e);
        }
        return berkas.getAbsoluteFile();
    }

    /** "1, 5, 7" dari daftar nomor kursi. */
    public static String daftarKursi(List<Integer> kursi) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kursi.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(kursi.get(i));
        }
        return sb.toString();
    }

    private static final int LEBAR_ETIKET = 16;

    private static String etiket(String label) {
        return String.format("%-14s: ", label);
    }

    private static void baris(SimplePdf pdf, String label, String nilai) {
        pdf.tambahBaris(etiket(label) + nilai, 9, false, false, LEBAR_ETIKET);
    }
}
