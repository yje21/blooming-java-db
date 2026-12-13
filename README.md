# Blooming - Aplikasi Toko Bunga (Java Swing + MySQL + Thread)

Latihan / case study materi **Thread dan Database** pada Java.

- **Nama:** (Yoja Asri Pravida)
- **NIM:** (F1D02510099)

## Deskripsi

**Blooming** adalah aplikasi toko bunga berbasis GUI (Java Swing) yang terhubung ke database MySQL `db_florist`. Aplikasi memiliki dua bagian:

1. **Data Bunga:** CRUD (tambah, lihat, ubah, hapus) data bunga.
2. **Kasir:** memilih pelanggan, pegawai, dan bunga, memasukkannya ke keranjang, lalu checkout. Checkout menyimpan pesanan, rincian pesanan, dan mengurangi stok bunga dalam satu transaksi database.

Seluruh akses database dijalankan di **thread terpisah** agar tampilan tidak membeku.

## Struktur File

| File | Peran |
|---|---|
| `BloomingApp.java` | GUI utama (tab Data Bunga dan tab Kasir) beserta pengaturan thread |
| `BungaDAO.java` | DAO untuk tabel `bunga` (CRUD) dan daftar kategori |
| `PesananDAO.java` | DAO untuk transaksi pesanan (checkout) serta daftar pelanggan dan pegawai |
| `Koneksi.java` | Pengelola koneksi database (URL, user, password) |
| `Bunga.java` | Class model data bunga |
| `ItemKeranjang.java` | Class model satu baris keranjang |
| `Pilihan.java` | Class model sederhana (id + teks) untuk isi `JComboBox` |
| `mysql-connector-j-26.10.0.jar` | Library JDBC (SQL connector) |
| `db_florist.sql` | File database yang bisa di-import |

## Database

Database: `db_florist`, dengan tabel `bunga`, `kategori`, `pelanggan`, `pegawai`, `pesanan`, dan `detail_pesanan`.

```
kategori (id_kategori, nama_kategori)
bunga (id_bunga, id_kategori, nama_bunga, harga, stok)
pelanggan (id_pelanggan, nama_pelanggan, telepon, alamat)
pegawai (id_pegawai, nama_pegawai, jabatan)
pesanan (id_pesanan, id_pelanggan, id_pegawai, tgl_pesan)
detail_pesanan (id_detail, id_pesanan, id_bunga, jumlah)
```

## Ketentuan Tugas dan Penerapannya

### 1. Database dan SQL Connector
File `mysql-connector-j-26.10.0.jar` disalin ke folder project. Pada VS Code, jar ditambahkan lewat **JAVA PROJECTS, Referenced Libraries**. Koneksi dibuat di `Koneksi.java` memakai `DriverManager.getConnection(...)`.

### 2. CRUD dengan DAO (connection, PreparedStatement, transaction, ResultSet)

| Operasi | Method | Keterangan |
|---|---|---|
| Create | `BungaDAO.insert()` | `PreparedStatement` di dalam **transaction** (`setAutoCommit(false)`, `commit`, `rollback`) |
| Read | `BungaDAO.getAll()` | `SELECT` dengan `LEFT JOIN` ke kategori, hasil dibaca lewat `ResultSet` |
| Update | `BungaDAO.update()` | `UPDATE ... WHERE id_bunga = ?` |
| Delete | `BungaDAO.delete()` | `DELETE ... WHERE id_bunga = ?`, pelanggaran foreign key ditangani dengan pesan yang jelas |

Semua query memakai `PreparedStatement` (parameter `?`) untuk mencegah SQL injection, dan koneksi ditutup otomatis dengan **try-with-resources**.

**Transaction pada checkout** (`PesananDAO.simpan()`), dalam satu transaksi:
1. `INSERT` ke tabel `pesanan`.
2. Untuk setiap item: `UPDATE bunga SET stok = stok - ? WHERE id_bunga = ? AND stok >= ?`. Jika stok tidak cukup, proses dihentikan.
3. `INSERT` ke tabel `detail_pesanan`.
4. Semua berhasil: `commit()`. Ada yang gagal: `rollback()`, sehingga tidak ada data yang tersimpan setengah-setengah.

Catatan: kolom id pada database tidak `AUTO_INCREMENT`, sehingga id baru dihitung dengan `MAX(id) + 1` di dalam transaksi yang sama (`Koneksi.idBerikutnya()`).

### 3. Pola: DB di thread, lalu invokeLater, lalu UI

```java
new Thread(() -> {
    try {
        tugas.jalankan();                       // proses database (di thread terpisah)
        SwingUtilities.invokeLater(() -> {      // kembali ke thread UI (EDT)
            lblStatus.setText(" Berhasil!");
            aturTombol(true);
        });
    } catch (Exception ex) {
        SwingUtilities.invokeLater(() -> { /* tampilkan error di UI */ });
    }
}).start();
```

Pola ini dipakai pada method `muatData()` (membaca data) dan `jalankanDiThread()` (insert, update, delete, checkout) di `BloomingApp.java`. Komponen Swing hanya diubah lewat `SwingUtilities.invokeLater`, karena Swing tidak aman diakses dari thread selain Event Dispatch Thread.

### 4. GUI dan Thread
Saat tombol diklik:
1. Semua tombol dinonaktifkan (`aturTombol(false)`).
2. Label status menampilkan **"Saving..."**.
3. Proses database berjalan di thread terpisah.
4. Setelah selesai, tombol diaktifkan kembali dan label menjadi "Berhasil!" (atau "Gagal." beserta dialog error).

Konstanta `JEDA_SIMULASI_MS` (600 ms) menambah jeda buatan agar tulisan "Saving..." terlihat jelas. Nilainya bisa diubah menjadi 0.

## Komponen GUI yang Digunakan

| Kategori | Class / Interface |
|---|---|
| Top-level container | `JFrame` |
| Intermediate container | `JTabbedPane`, `JPanel`, `JScrollPane` |
| Atomic component | `JLabel`, `JTextField`, `JComboBox`, `JSpinner`, `JButton`, `JTable` (dengan `DefaultTableModel`) |
| Layout | `BorderLayout`, `GridLayout`, `FlowLayout` |
| Event listener | `ActionListener` (lambda), `ListSelectionListener`, `WindowAdapter` |

## Cara Menjalankan

1. Pastikan JDK dan MySQL/MariaDB sudah terpasang dan server database menyala.
2. Import database: buat database `db_florist`, lalu import file `db_florist.sql` (misalnya lewat phpMyAdmin, tab Import).
3. Buka `Koneksi.java`, sesuaikan `USER` dan `PASSWORD` dengan MySQL di komputer Anda. Jika memakai MariaDB connector, ganti `jdbc:mysql://` menjadi `jdbc:mariadb://`.
4. Kompilasi dan jalankan dari folder project:

   **Windows**
   ```
   javac -cp ".;mysql-connector-j-26.10.0.jar" *.java
   java -cp ".;mysql-connector-j-26.10.0.jar" BloomingApp
   ```

   **Mac / Linux**
   ```
   javac -cp ".:mysql-connector-j-26.10.0.jar" *.java
   java -cp ".:mysql-connector-j-26.10.0.jar" BloomingApp
   ```

## Screenshot

### Tab Data Bunga (data dari database)
![Data Bunga](screenshot-1-data-bunga.png)

### Status "Saving..." saat proses berjalan (tombol nonaktif)
![Saving](screenshot-2-saving.png)

### Tab Kasir dengan keranjang
![Kasir](screenshot-3-kasir.png)

### Struk setelah checkout
![Struk](screenshot-4-strukk.png)

### Data di database setelah checkout (tabel pesanan / detail_pesanan)
![Database](screenshot-5-database.png)
