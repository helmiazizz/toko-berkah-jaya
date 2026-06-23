-- ============================================
-- Database: Toko Berkah Jaya
-- Sistem Manajemen Penjualan
-- Arsitektur Header-Detail Transaksi
-- ============================================

DROP DATABASE IF EXISTS db_tokoberkah;
CREATE DATABASE db_tokoberkah;
USE db_tokoberkah;

-- Tabel Kategori Barang
CREATE TABLE tb_kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

-- Tabel Barang
CREATE TABLE tb_barang (
    id_barang VARCHAR(10) PRIMARY KEY,
    id_kategori INT,
    nama_barang VARCHAR(100) NOT NULL,
    satuan VARCHAR(20),
    harga_jual DOUBLE NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    FOREIGN KEY (id_kategori) REFERENCES tb_kategori(id_kategori)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- Tabel Customer
CREATE TABLE tb_customer (
    id_customer VARCHAR(10) PRIMARY KEY,
    nama_customer VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(15)
) ENGINE=InnoDB;

-- Tabel User (Admin / Petugas)
CREATE TABLE tb_user (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100),
    level ENUM('Admin', 'Petugas') NOT NULL DEFAULT 'Petugas'
) ENGINE=InnoDB;

-- Tabel Penjualan (Header Transaksi)
CREATE TABLE tb_penjualan (
    id_jual INT AUTO_INCREMENT PRIMARY KEY,
    no_faktur VARCHAR(20) UNIQUE,
    tgl_transaksi DATE NOT NULL,
    id_customer VARCHAR(10),
    total_bayar DOUBLE,
    id_user INT,
    FOREIGN KEY (id_customer) REFERENCES tb_customer(id_customer)
        ON UPDATE CASCADE ON DELETE SET NULL,
    FOREIGN KEY (id_user) REFERENCES tb_user(id_user)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- Tabel Detail Penjualan (Detail Item per Transaksi)
CREATE TABLE tb_detail_penjualan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_jual INT,
    id_barang VARCHAR(10),
    harga_satuan DOUBLE,
    jumlah_beli INT NOT NULL,
    subtotal DOUBLE,
    FOREIGN KEY (id_jual) REFERENCES tb_penjualan(id_jual)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_barang) REFERENCES tb_barang(id_barang)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================
-- Data Awal (Sample Data)
-- ============================================

-- Insert User
INSERT INTO tb_user (username, password, nama_lengkap, level) VALUES
('admin', 'admin123', 'Administrator', 'Admin'),
('petugas1', 'petugas123', 'Helmi Aziz', 'Petugas');

-- Insert Kategori
INSERT INTO tb_kategori (nama_kategori) VALUES
('Makanan'),
('Minuman'),
('Elektronik'),
('Alat Tulis'),
('Kebutuhan Rumah');

-- Insert Barang
INSERT INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok) VALUES
('BRG001', 1, 'Indomie Goreng', 'Pcs', 3500, 100),
('BRG002', 1, 'Beras 5kg', 'Karung', 65000, 50),
('BRG003', 2, 'Aqua 600ml', 'Botol', 4000, 200),
('BRG004', 2, 'Teh Botol Sosro', 'Botol', 5000, 150),
('BRG005', 3, 'Lampu LED 12W', 'Pcs', 25000, 30),
('BRG006', 4, 'Buku Tulis Sidu', 'Pcs', 5000, 80),
('BRG007', 4, 'Pulpen Pilot', 'Pcs', 8000, 60),
('BRG008', 5, 'Sabun Cuci Piring', 'Botol', 12000, 40),
('BRG009', 5, 'Sapu Ijuk', 'Pcs', 15000, 25),
('BRG010', 1, 'Gula Pasir 1kg', 'Kg', 14000, 70);

-- Insert Customer
INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES
('CST001', 'Ahmad Fauzi', 'Jl. Merdeka No. 10, Jakarta', '081234567890'),
('CST002', 'Siti Nurhaliza', 'Jl. Sudirman No. 25, Bandung', '082345678901'),
('CST003', 'Rudi Hartono', 'Jl. Gatot Subroto No. 5, Surabaya', '083456789012'),
('CST004', 'Dewi Sartika', 'Jl. Diponegoro No. 15, Yogyakarta', '084567890123'),
('CST005', 'Bambang Wijaya', 'Jl. Ahmad Yani No. 30, Semarang', '085678901234');

-- Insert Sample Penjualan (Header)
INSERT INTO tb_penjualan (no_faktur, tgl_transaksi, id_customer, total_bayar, id_user) VALUES
('INV-20260501-001', '2026-05-01', 'CST001', 55000, 1),
('INV-20260502-001', '2026-05-02', 'CST002', 130000, 2),
('INV-20260503-001', '2026-05-03', 'CST003', 75000, 1),
('INV-20260504-001', '2026-05-04', 'CST004', 50000, 2),
('INV-20260505-001', '2026-05-05', 'CST005', 60000, 1);

-- Insert Sample Detail Penjualan
INSERT INTO tb_detail_penjualan (id_jual, id_barang, harga_satuan, jumlah_beli, subtotal) VALUES
-- Faktur 1: Ahmad Fauzi beli Indomie + Aqua
(1, 'BRG001', 3500, 10, 35000),
(1, 'BRG003', 4000, 5, 20000),
-- Faktur 2: Siti beli Beras
(2, 'BRG002', 65000, 2, 130000),
-- Faktur 3: Rudi beli Lampu LED
(3, 'BRG005', 25000, 3, 75000),
-- Faktur 4: Dewi beli Buku Tulis
(4, 'BRG006', 5000, 10, 50000),
-- Faktur 5: Bambang beli Sabun Cuci Piring
(5, 'BRG008', 12000, 5, 60000);
