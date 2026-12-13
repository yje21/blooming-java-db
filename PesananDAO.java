import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk transaksi pesanan (tabel pesanan, detail_pesanan, dan update stok bunga).
 */
public class PesananDAO {

    public List<Pilihan> getPelanggan() throws SQLException {
        return ambilPilihan("SELECT id_pelanggan, nama_pelanggan FROM pelanggan ORDER BY nama_pelanggan");
    }

    public List<Pilihan> getPegawai() throws SQLException {
        return ambilPilihan("SELECT id_pegawai, nama_pegawai FROM pegawai ORDER BY nama_pegawai");
    }

    private List<Pilihan> ambilPilihan(String sql) throws SQLException {
        List<Pilihan> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pilihan(rs.getInt(1), rs.getString(2)));
            }
        }
        return hasil;
    }

    /**
     * Menyimpan pesanan dalam SATU TRANSAKSI:
     * 1) INSERT pesanan  2) untuk tiap item: kurangi stok + INSERT detail_pesanan.
     * Kalau ada satu langkah gagal (misalnya stok kurang), semuanya di-rollback.
     *
     * @return id pesanan yang baru dibuat
     */
    public int simpan(int idPelanggan, int idPegawai, List<ItemKeranjang> items) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);   // mulai transaksi
            try {
                int idPesanan = Koneksi.idBerikutnya(conn, "pesanan", "id_pesanan");
                String sqlPesanan = "INSERT INTO pesanan (id_pesanan, id_pelanggan, id_pegawai, tgl_pesan) "
                        + "VALUES (?, ?, ?, CURDATE())";
                try (PreparedStatement ps = conn.prepareStatement(sqlPesanan)) {
                    ps.setInt(1, idPesanan);
                    ps.setInt(2, idPelanggan);
                    ps.setInt(3, idPegawai);
                    ps.executeUpdate();
                }

                int idDetail = Koneksi.idBerikutnya(conn, "detail_pesanan", "id_detail");
                String sqlStok = "UPDATE bunga SET stok = stok - ? WHERE id_bunga = ? AND stok >= ?";
                String sqlDetail = "INSERT INTO detail_pesanan (id_detail, id_pesanan, id_bunga, jumlah) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psStok = conn.prepareStatement(sqlStok);
                     PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                    for (ItemKeranjang item : items) {
                        psStok.setInt(1, item.getJumlah());
                        psStok.setInt(2, item.getIdBunga());
                        psStok.setInt(3, item.getJumlah());
                        if (psStok.executeUpdate() == 0) {
                            throw new SQLException("Stok " + item.getNama() + " tidak cukup. Pesanan dibatalkan.");
                        }
                        psDetail.setInt(1, idDetail++);
                        psDetail.setInt(2, idPesanan);
                        psDetail.setInt(3, item.getIdBunga());
                        psDetail.setInt(4, item.getJumlah());
                        psDetail.executeUpdate();
                    }
                }
                conn.commit();           // semua berhasil -> simpan permanen
                return idPesanan;
            } catch (SQLException e) {
                conn.rollback();         // ada yang gagal -> batalkan semua
                throw e;
            }
        }
    }
}
