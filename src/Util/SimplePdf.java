package Util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SimplePdf {

    private static final double LEBAR_HURUF = 0.6; // lebar karakter Courier = 600/1000 ukuran font

    private static final class Baris {
        final String teks;
        final int ukuran;
        final boolean tebal;
        final boolean tengah;

        Baris(String teks, int ukuran, boolean tebal, boolean tengah) {
            this.teks = teks;
            this.ukuran = ukuran;
            this.tebal = tebal;
            this.tengah = tengah;
        }
    }

    private final double lebar;
    private final double margin;
    private final List<Baris> daftarBaris = new ArrayList<>();

    public SimplePdf(double lebar, double margin) {
        this.lebar = lebar;
        this.margin = margin;
    }

    public void tambahBaris(String teks) {
        tambahBaris(teks, 9, false, false, 0);
    }

    /** Menambah teks; bila terlalu panjang otomatis dipecah ke baris berikutnya. */
    public void tambahBaris(String teks, int ukuran, boolean tebal, boolean tengah, int indentLanjutan) {
        int maks = (int) Math.floor((lebar - 2 * margin) / (ukuran * LEBAR_HURUF));
        boolean pertama = true;
        for (String potongan : bungkus(teks == null ? "" : teks, maks, indentLanjutan)) {
            daftarBaris.add(new Baris(potongan, ukuran, tebal, tengah && pertama));
            pertama = false;
        }
    }

    public void tambahGaris(char karakter) {
        int maks = (int) Math.floor((lebar - 2 * margin) / (9 * LEBAR_HURUF));
        daftarBaris.add(new Baris(String.valueOf(karakter).repeat(maks), 9, false, false));
    }

    public void tambahBarisKosong() {
        daftarBaris.add(new Baris("", 9, false, false));
    }

    public void simpan(File tujuan) throws IOException {
        File induk = tujuan.getAbsoluteFile().getParentFile();
        if (induk != null && !induk.exists() && !induk.mkdirs()) {
            throw new IOException("Folder tidak dapat dibuat: " + induk);
        }
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            out.write(bangun());
        }
    }

    // ---------------------------------------------------------------- internal

    private static List<String> bungkus(String teks, int maks, int indent) {
        List<String> hasil = new ArrayList<>();
        String sisa = teks;
        String awalan = "";
        while (sisa.length() + awalan.length() > maks && maks > indent + 1) {
            int ruang = maks - awalan.length();
            int potong = sisa.lastIndexOf(' ', ruang);
            if (potong <= 0) {
                potong = ruang;
            }
            hasil.add(awalan + sisa.substring(0, potong).stripTrailing());
            sisa = sisa.substring(potong).stripLeading();
            awalan = " ".repeat(indent);
        }
        hasil.add(awalan + sisa);
        return hasil;
    }

    private byte[] bangun() throws IOException {
        double tinggi = 2 * margin;
        for (Baris b : daftarBaris) {
            tinggi += b.ukuran * 1.4;
        }
        tinggi = Math.max(tinggi, 100);

        StringBuilder isi = new StringBuilder();
        double y = tinggi - margin;
        for (Baris b : daftarBaris) {
            y -= b.ukuran * 1.4;
            if (b.teks.isEmpty()) {
                continue;
            }
            double x = margin;
            if (b.tengah) {
                x = Math.max(margin, (lebar - b.teks.length() * b.ukuran * LEBAR_HURUF) / 2);
            }
            isi.append("BT /").append(b.tebal ? "F2" : "F1").append(' ').append(b.ukuran).append(" Tf ")
                    .append(angka(x)).append(' ').append(angka(y)).append(" Td (")
                    .append(escape(b.teks)).append(") Tj ET\n");
        }
        byte[] aliran = isi.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offset = new ArrayList<>();
        tulis(out, "%PDF-1.4\n");
        objek(out, offset, "<< /Type /Catalog /Pages 2 0 R >>");
        objek(out, offset, "<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        objek(out, offset, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + angka(lebar) + " " + angka(tinggi)
                + "] /Contents 4 0 R /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> >>");
        offset.add(out.size());
        tulis(out, "4 0 obj\n<< /Length " + aliran.length + " >>\nstream\n");
        out.write(aliran);
        tulis(out, "endstream\nendobj\n");
        objek(out, offset, "<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>");
        objek(out, offset, "<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold /Encoding /WinAnsiEncoding >>");

        int mulaiXref = out.size();
        tulis(out, "xref\n0 " + (offset.size() + 1) + "\n");
        tulis(out, "0000000000 65535 f \n");
        for (int o : offset) {
            tulis(out, String.format(Locale.ROOT, "%010d 00000 n \n", o));
        }
        tulis(out, "trailer\n<< /Size " + (offset.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + mulaiXref + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void objek(ByteArrayOutputStream out, List<Integer> offset, String isi) throws IOException {
        offset.add(out.size());
        tulis(out, (offset.size()) + " 0 obj\n" + isi + "\nendobj\n");
    }

    private static void tulis(ByteArrayOutputStream out, String teks) throws IOException {
        out.write(teks.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static String angka(double nilai) {
        return String.format(Locale.ROOT, "%.2f", nilai);
    }

    private static String escape(String teks) {
        StringBuilder sb = new StringBuilder();
        for (char c : teks.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c < 32 || (c >= 127 && c <= 159) || c > 255) {
                sb.append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
