/** Model data untuk tabel bunga. */
public class Bunga {

    private int idBunga;
    private final int idKategori;
    private final String namaKategori;
    private final String namaBunga;
    private final double harga;
    private final int stok;

    public Bunga(int idBunga, int idKategori, String namaKategori, String namaBunga, double harga, int stok) {
        this.idBunga = idBunga;
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.namaBunga = namaBunga;
        this.harga = harga;
        this.stok = stok;
    }

    public int getIdBunga() {
        return idBunga;
    }

    public void setIdBunga(int idBunga) {
        this.idBunga = idBunga;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public String getNamaBunga() {
        return namaBunga;
    }

    public double getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    /** Teks yang tampil di JComboBox pada tab Kasir. */
    @Override
    public String toString() {
        return namaBunga + " (stok " + stok + ")";
    }
}
