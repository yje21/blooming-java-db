-- DATABASE MODUL 5: db_florist
-- Struktur mengikuti hasil akhir Modul 2.
-- Data dasar berasal dari INSERT Modul 3 dan data tambahan dari Modul 4.
-- Catatan: UPDATE/DELETE latihan Modul 3 tidak diterapkan agar data yang
-- direferensikan oleh tabel pesanan dan detail_pesanan tetap tersedia.
-- Bonus INSERT pelanggan id 109 Modul 3 tidak dimasukkan karena id 109
-- digunakan untuk Muhamad Fatio pada INSERT tambahan Modul 4.

CREATE DATABASE db_florist;
USE db_florist;

-- STRUKTUR TABEL (MODUL 2)

CREATE TABLE kategori (
    id_kategori INT,
    nama_kategori VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_kategori)
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id_pelanggan INT,
    nama_pelanggan VARCHAR(50) NOT NULL,
    telepon VARCHAR(15),
    alamat VARCHAR(100),
    PRIMARY KEY (id_pelanggan)
) ENGINE=InnoDB;

CREATE TABLE pegawai (
    id_pegawai INT,
    nama_pegawai VARCHAR(50) NOT NULL,
    jabatan VARCHAR(30),
    PRIMARY KEY (id_pegawai)
) ENGINE=InnoDB;

CREATE TABLE bunga (
    id_bunga INT,
    id_kategori INT,
    nama_bunga VARCHAR(50) NOT NULL,
    harga DECIMAL(10,2),
    stok INT,
    PRIMARY KEY (id_bunga),
    CONSTRAINT fk_bunga_kategori
        FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
) ENGINE=InnoDB;

CREATE TABLE pesanan (
    id_pesanan INT,
    id_pelanggan INT,
    id_pegawai INT,
    tgl_pesan DATE,
    PRIMARY KEY (id_pesanan),
    CONSTRAINT fk_pesanan_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    CONSTRAINT fk_pesanan_pegawai
        FOREIGN KEY (id_pegawai) REFERENCES pegawai(id_pegawai)
) ENGINE=InnoDB;

CREATE TABLE detail_pesanan (
    id_detail INT,
    id_pesanan INT,
    id_bunga INT,
    jumlah INT,
    PRIMARY KEY (id_detail),
    CONSTRAINT fk_detail_pesanan
        FOREIGN KEY (id_pesanan) REFERENCES pesanan(id_pesanan),
    CONSTRAINT fk_detail_bunga
        FOREIGN KEY (id_bunga) REFERENCES bunga(id_bunga)
) ENGINE=InnoDB;

-- DATA MODUL 3: PELANGGAN
-- Kolom no_hp ditulis sebagai telepon karena telah diubah pada Modul 2.

INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, telepon, alamat) VALUES
(101, 'Dita Ayu', '081234567801', 'Mataram'),
(102, 'Fadila Rosidatul', '081234567802', 'Cakranegara'),
(103, 'Mochammad Gaza', '081234567803', 'Ampenan'),
(104, 'Salsabila Nailafahdi', '081234567804', 'Selaparang');

INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, telepon, alamat) VALUES
(105, 'Zunnun Qorina', '081234567805', 'Gunungsari'),
(106, 'Rifdah Asyliyah', '081234567806', 'Narmada'),
(107, 'Tegu Ilham', '081234567807', 'Pagesangan'),
(108, 'Sabrina Salsabila', '081234567808', 'Sekarbela');

-- DATA MODUL 3: PEGAWAI

INSERT INTO pegawai (id_pegawai, nama_pegawai, jabatan) VALUES
(201, 'Imas Nazalia', 'Kasir'),
(202, 'Muhammad Tegar', 'Florist'),
(203, 'Muhammad Izzul', 'Admin'),
(204, 'Samara Wardasadiya', 'Kurir');

INSERT INTO pegawai (id_pegawai, nama_pegawai, jabatan) VALUES
(205, 'Haechan Lee', 'Florist'),
(206, 'Naylarifa Maulida', 'Kasir'),
(207, 'Gayatri Pradnya', 'Gudang'),
(208, 'Mutia Ayu', 'Admin');

-- DATA TAMBAHAN MODUL 4: KATEGORI DAN PELANGGAN
-- Alamat Muhamad Fatio diisi 'Mataram' agar tidak ada nilai NULL pada dataset Modul 5.

INSERT INTO kategori (id_kategori, nama_kategori) VALUES
(1, 'Bunga Potong'),
(2, 'Tanaman Hias'),
(3, 'Buket'),
(4, 'Bunga Papan');

INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, telepon, alamat) VALUES
(109, 'Muhamad Fatio', '081234567809', 'Mataram');

-- DATA TAMBAHAN MODUL 4: BUNGA
-- Stok Lily Pink diisi 10 agar tidak ada nilai NULL pada dataset Modul 5.

INSERT INTO bunga (id_bunga, id_kategori, nama_bunga, harga, stok) VALUES
(1, 1, 'Mawar Merah', 80000, 25),
(2, 2, 'Lily Putih', 90000, 18),
(3, 1, 'Anggrek Bulan', 100000, 12),
(4, 3, 'Buket Wisuda', 300000, 8),
(5, 3, 'Buket Mawar', 280000, 6),
(6, 2, 'Tulip Pink', 120000, 15),
(7, 1, 'Melati Putih', 15000, 30),
(8, 4, 'Bunga Matahari', 250000, 5),
(9, 4, 'Anyelir Merah', 18000, 20),
(10, 2, 'Lily Pink', 130000, 10);

-- DATA TAMBAHAN MODUL 4: PESANAN

INSERT INTO pesanan (id_pesanan, id_pelanggan, id_pegawai, tgl_pesan) VALUES
(1001, 101, 201, '2026-10-05'),
(1002, 102, 206, '2026-10-08'),
(1003, 103, 202, '2026-10-10'),
(1004, 104, 201, '2026-10-12'),
(1005, 105, 202, '2026-10-14'),
(1006, 106, 204, '2026-10-16'),
(1007, 101, 203, '2026-10-21'),
(1008, 108, 205, '2026-10-18'),
(1009, 108, 208, '2026-10-22'),
(1010, 103, 206, '2026-10-25');

-- DATA TAMBAHAN MODUL 4: DETAIL PESANAN

INSERT INTO detail_pesanan (id_detail, id_pesanan, id_bunga, jumlah) VALUES
(1, 1001, 1, 10),
(2, 1002, 2, 5),
(3, 1003, 1, 8),
(4, 1003, 4, 2),
(5, 1004, 2, 10),
(6, 1004, 5, 3),
(7, 1005, 3, 5),
(8, 1005, 4, 4),
(9, 1006, 1, 10),
(10, 1006, 8, 1),
(11, 1007, 2, 10),
(12, 1008, 1, 12),
(13, 1008, 5, 5),
(14, 1009, 2, 10),
(15, 1009, 4, 1),
(16, 1010, 1, 14),
(17, 1010, 3, 10),
(18, 1010, 8, 1);

-- RINGKASAN JUMLAH DATA:
-- kategori       : 4 baris
-- pelanggan      : 9 baris
-- pegawai        : 8 baris
-- bunga          : 10 baris
-- pesanan        : 10 baris
-- detail_pesanan : 18 baris
