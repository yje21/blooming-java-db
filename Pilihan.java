/** Item sederhana (id + teks) untuk mengisi JComboBox: kategori, pelanggan, pegawai. */
public class Pilihan {

    private final int id;
    private final String label;

    public Pilihan(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return label;
    }
}
