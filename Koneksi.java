import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Pengelola koneksi database.
 * Ubah USER dan PASSWORD sesuai MySQL/MariaDB di komputer Anda.
 */
public class Koneksi {

    private static final String URL = "jdbc:mysql://localhost:3306/db_florist?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // isi password MySQL Anda (XAMPP biasanya kosong)

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Semua kolom id di db_florist tidak AUTO_INCREMENT, jadi id baru dihitung manual: MAX(id) + 1.
     * Dipanggil di dalam transaksi yang sama dengan INSERT.
     * (nama tabel dan kolom hanya berasal dari kode, bukan dari input pengguna)
     */
    static int idBerikutnya(Connection conn, String tabel, String kolom) throws SQLException {
        String sql = "SELECT COALESCE(MAX(" + kolom + "), 0) + 1 FROM " + tabel;
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
