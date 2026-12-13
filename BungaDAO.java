import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) untuk tabel bunga: CRUD memakai PreparedStatement dan ResultSet.
 * INSERT memakai transaction (commit / rollback).
 */
public class BungaDAO {

    // READ: ambil semua bunga beserta nama kategorinya
    public List<Bunga> getAll() throws SQLException {
        String sql = "SELECT b.id_bunga, b.id_kategori, k.nama_kategori, b.nama_bunga, b.harga, b.stok "
                + "FROM bunga b LEFT JOIN kategori k ON b.id_kategori = k.id_kategori "
                + "ORDER BY b.id_bunga";
        List<Bunga> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Bunga(
                        rs.getInt("id_bunga"),
                        rs.getInt("id_kategori"),
                        rs.getString("nama_kategori"),
                        rs.getString("nama_bunga"),
                        rs.getDouble("harga"),
                        rs.getInt("stok")));
            }
        }
        return hasil;
    }

    // READ: daftar kategori untuk combo box
    public List<Pilihan> getKategori() throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori FROM kategori ORDER BY nama_kategori";
        List<Pilihan> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pilihan(rs.getInt("id_kategori"), rs.getString("nama_kategori")));
            }
        }
        return hasil;
    }

    // CREATE: dalam satu transaksi (id baru dihitung manual, lalu INSERT)
    public void insert(Bunga b) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idBaru = Koneksi.idBerikutnya(conn, "bunga", "id_bunga");
                String sql = "INSERT INTO bunga (id_bunga, id_kategori, nama_bunga, harga, stok) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idBaru);
                    ps.setInt(2, b.getIdKategori());
                    ps.setString(3, b.getNamaBunga());
                    ps.setDouble(4, b.getHarga());
                    ps.setInt(5, b.getStok());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // UPDATE
    public void update(Bunga b) throws SQLException {
        String sql = "UPDATE bunga SET id_kategori = ?, nama_bunga = ?, harga = ?, stok = ? WHERE id_bunga = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getIdKategori());
            ps.setString(2, b.getNamaBunga());
            ps.setDouble(3, b.getHarga());
            ps.setInt(4, b.getStok());
            ps.setInt(5, b.getIdBunga());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int idBunga) throws SQLException {
        String sql = "DELETE FROM bunga WHERE id_bunga = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBunga);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Bunga ini sudah dipakai di data pesanan, jadi tidak bisa dihapus.", e);
        }
    }
}
