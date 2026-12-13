/** Satu baris di keranjang belanja. */
public class ItemKeranjang {

    private final int idBunga;
    private final String nama;
    private final double harga;
    private int jumlah;

    public ItemKeranjang(int idBunga, String nama, double harga, int jumlah) {
        this.idBunga = idBunga;
        this.nama = nama;
        this.harga = harga;
        this.jumlah = jumlah;
    }

    public int getIdBunga() {
        return idBunga;
    }

    public String getNama() {
        return nama;
    }

    public double getHarga() {
        return harga;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void tambahJumlah(int tambahan) {
        jumlah += tambahan;
    }

    public double getSubtotal() {
        return harga * jumlah;
    }
}
