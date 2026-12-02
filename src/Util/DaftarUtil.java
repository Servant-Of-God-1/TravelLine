package Util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * Membuat daftar vertikal yang bisa di-scroll (konsepnya seperti LazyColumn di Android):
 * setiap item berupa satu baris berisi teks dan tombol Hapus di sampingnya, bukan tabel.
 */
public final class DaftarUtil {

    /** Satu item pada daftar. keterangan boleh null. */
    public static final class Baris {
        private final String judul;
        private final String keterangan;
        private final Runnable aksiHapus;

        public Baris(String judul, String keterangan, Runnable aksiHapus) {
            this.judul = judul;
            this.keterangan = keterangan;
            this.aksiHapus = aksiHapus;
        }
    }

    private DaftarUtil() {
    }

    /** Mengganti isi JScrollPane dengan daftar baris. Bila kosong ditampilkan pesanKosong. */
    public static void tampilkan(JScrollPane scroll, List<Baris> daftar, String pesanKosong) {
        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Color.WHITE);

        if (daftar.isEmpty()) {
            JLabel kosong = new JLabel(pesanKosong, SwingConstants.CENTER);
            kosong.setFont(new Font("Roboto", Font.ITALIC, 16));
            kosong.setForeground(Color.GRAY);
            kosong.setAlignmentX(Component.CENTER_ALIGNMENT);
            kosong.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));
            isi.add(kosong);
        }
        for (Baris item : daftar) {
            isi.add(buatBaris(item));
        }
        isi.add(Box.createVerticalGlue());

        scroll.setViewportView(isi);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.revalidate();
        scroll.repaint();
    }

    /** Dialog konfirmasi Ya/Tidak untuk penghapusan. True bila pengguna memilih Ya. */
    public static boolean konfirmasiHapus(Component induk, String pesan) {
        Object[] pilihan = {"Ya", "Tidak"};
        int hasil = JOptionPane.showOptionDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[1]);
        return hasil == JOptionPane.YES_OPTION;
    }

    private static JPanel buatBaris(Baris item) {
        JPanel baris = new JPanel(new BorderLayout(12, 0));
        baris.setBackground(Color.WHITE);
        baris.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xDDDDDD)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);
        JLabel judul = new JLabel(item.judul);
        judul.setFont(new Font("Roboto", Font.BOLD, 18));
        teks.add(judul);
        if (item.keterangan != null && !item.keterangan.isEmpty()) {
            JLabel keterangan = new JLabel(item.keterangan);
            keterangan.setFont(new Font("Roboto", Font.PLAIN, 14));
            keterangan.setForeground(Color.DARK_GRAY);
            teks.add(keterangan);
        }
        baris.add(teks, BorderLayout.CENTER);

        JButton hapus = new JButton("Hapus");
        hapus.setFont(new Font("Roboto", Font.BOLD, 14));
        hapus.setBackground(new Color(0xD32F2F));
        hapus.setForeground(Color.WHITE);
        hapus.setFocusPainted(false);
        hapus.addActionListener(e -> item.aksiHapus.run());
        baris.add(hapus, BorderLayout.EAST);

        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, baris.getPreferredSize().height));
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        return baris;
    }
}
