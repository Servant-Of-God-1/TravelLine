package Util;

/** Menyimpan pengguna yang sedang login selama aplikasi berjalan. */
public final class Sesi {

    private static String username;
    private static String role;

    private Sesi() {
    }

    public static void masuk(String user, String peran) {
        username = user;
        role = peran;
    }

    public static void keluar() {
        username = null;
        role = null;
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    }
}
