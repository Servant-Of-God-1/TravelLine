package Util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Enkripsi (hash) dan pengecekan password. Password tidak pernah disimpan sebagai teks biasa. */
public final class PasswordUtil {

    private static final int ITERASI = 120_000;
    private static final int PANJANG_SALT = 16;
    private static final int PANJANG_HASH_BIT = 256;

    private PasswordUtil() {
    }

    /** Hasil berformat: pbkdf2$iterasi$salt$hash (salt dan hash dalam Base64). */
    public static String hash(char[] password) {
        byte[] salt = new byte[PANJANG_SALT];
        new SecureRandom().nextBytes(salt);
        byte[] hasil = pbkdf2(password, salt, ITERASI);
        return "pbkdf2$" + ITERASI + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hasil);
    }

    public static boolean verifikasi(char[] password, String tersimpan) {
        if (tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split("\\$");
        if (bagian.length != 4 || !bagian[0].equals("pbkdf2")) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(bagian[1]);
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] seharusnya = Base64.getDecoder().decode(bagian[3]);
            return MessageDigest.isEqual(seharusnya, pbkdf2(password, salt, iterasi));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spek = new PBEKeySpec(password, salt, iterasi, PANJANG_HASH_BIT);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spek).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritma hash password tidak tersedia", e);
        }
    }
}
