# Toko Berkah Jaya - Aplikasi Kasir (Point of Sale) Desktop

Toko Berkah Jaya adalah aplikasi kasir (Point of Sale) berbasis desktop yang dirancang menggunakan Java Swing dan database MySQL. Aplikasi ini mengusung desain antarmuka modern bernuansa putih bersih ("White Modern UI") yang minimalis, responsif, dan mudah digunakan. Proyek ini dibuat untuk memenuhi tugas praktikum/kuliah pada mata kuliah Pemrograman 2 (Semester 6).

---

## 🚀 Fitur Utama

1. **Dashboard Informatif**
   - Ringkasan statistik (Total Pendapatan, Jumlah Produk, Jumlah Pelanggan, Transaksi Hari Ini).
   - Tabel transaksi terbaru untuk memantau aktivitas kasir secara real-time.

2. **Transaksi Penjualan (Multi-Item Cart)**
   - Pencarian barang mudah & cepat.
   - Sistem Keranjang Belanja (Cart) yang mendukung pembelian beberapa item sekaligus dalam satu transaksi.
   - Pembuatan Nomor Faktur otomatis secara dinamis (`INV-YYYYMMDD-XXX`).
   - Perhitungan total belanja, input nominal bayar, dan kalkulasi uang kembalian secara otomatis.
   - Riwayat transaksi kasir hari ini.

3. **Manajemen Data Master (CRUD)**
   - **Data Barang**: Pengelolaan data produk, harga jual, stok, dan kategori.
   - **Data Kategori**: Pengelompokan produk berdasarkan kategori.
   - **Data Pelanggan (Customer)**: Pencatatan identitas pelanggan (Nama, Nomor Telepon, Alamat).

4. **Laporan Penjualan & Filter Tanggal**
   - Rekapitulasi penjualan dengan visualisasi terstruktur berbasis header-detail.
   - Pencarian dan filter laporan berdasarkan rentang tanggal menggunakan komponen *Date Picker* kustom.

5. **Sistem Login & Hak Akses (Role-Based Access Control / RBAC)**
   - **Admin**: Memiliki akses penuh ke seluruh menu aplikasi, termasuk pengelolaan master data dan laporan.
   - **Petugas (Kasir)**: Hanya memiliki akses ke menu Transaksi Penjualan dan menu data master pendukung.

---

## 🛠️ Spesifikasi Teknologi

- **Bahasa Pemrograman:** Java SE (Standard Edition)
- **GUI Framework:** Java Swing
- **Database:** MySQL
- **Database Connector:** MySQL Connector/J 8.3.0 (Disertakan di dalam folder `lib/`)
- **IDE Support:** NetBeans IDE / Eclipse / IntelliJ IDEA

---

## 📂 Struktur Direktori Proyek

```text
TokoBerkahJaya/
├── bin/                       # File hasil kompilasi (.class)
├── database/                  # Skema database SQL
│   └── db_tokoberkah.sql
├── lib/                       # Library / Driver JDBC (.jar)
│   └── mysql-connector-j-8.3.0.jar
├── resources/                 # Aset gambar, ikon, dan logo
├── src/                       # Source code Java (.java)
│   ├── Main.java              # Entry point aplikasi & konfigurasi tema
│   ├── LoginFrame.java        # Form login
│   ├── MainFrame.java         # Frame utama & navigasi sidebar
│   ├── DashboardPanel.java    # Panel dashboard statistik
│   ├── TransaksiPanel.java    # Panel transaksi penjualan (kasir)
│   ├── BarangPanel.java       # Panel CRUD barang
│   ├── KategoriPanel.java     # Panel CRUD kategori barang
│   ├── CustomerPanel.java     # Panel CRUD customer
│   ├── LaporanPanel.java      # Panel laporan penjualan
│   ├── DatePickerField.java   # Komponen input kalender kustom
│   └── Koneksi.java           # Konfigurasi koneksi database MySQL
├── nbproject/                 # Konfigurasi NetBeans IDE
├── build.xml                  # Konfigurasi Ant Build
└── manifest.mf                # Manifest file untuk JAR packaging
```

---

## ⚙️ Persiapan dan Instalasi Database

1. **Aktifkan MySQL Server melalui XAMPP:**
   - Jalankan XAMPP Control Panel.
   - Pastikan service **MySQL** berjalan di port **3307** (konfigurasi default aplikasi ini).
     *(Jika ingin menggunakan port default 3306, Anda dapat mengubah konfigurasi URL pada file [Koneksi.java](src/Koneksi.java)).*

2. **Import Database:**
   - Buka phpMyAdmin (`http://localhost:3307/phpmyadmin` atau `http://localhost/phpmyadmin` sesuai port Anda).
   - Buat database baru dengan nama `db_tokoberkah`.
   - Pilih tab **Import**, cari file `database/db_tokoberkah.sql`, lalu klik **Import / Go**.

---

## 💻 Cara Menjalankan Aplikasi

### Opsi A: Menggunakan NetBeans IDE (Direkomendasikan)
1. Buka NetBeans IDE.
2. Pilih menu **File** > **Open Project**.
3. Arahkan ke folder `TokoBerkahJaya` lalu klik **Open Project**.
4. Klik kanan pada nama proyek di panel sebelah kiri, pilih **Clean and Build**.
5. Klik tombol **Run Project** (ikon Segitiga Hijau) atau tekan tombol `F6`.

### Opsi B: Menggunakan Command Line (Terminal / CMD)
Pastikan Anda berada di direktori utama proyek (`TokoBerkahJaya`).

1. **Kompilasi Program:**
   ```bash
   javac -d bin -cp "lib/mysql-connector-j-8.3.0.jar" src/*.java
   ```

2. **Menjalankan Program:**
   - **Windows (PowerShell/CMD):**
     ```cmd
     java -cp "bin;lib/mysql-connector-j-8.3.0.jar" Main
     ```
   - **Linux / macOS:**
     ```bash
     java -cp "bin:lib/mysql-connector-j-8.3.0.jar" Main
     ```

---

## 🔑 Akun Uji Coba

Gunakan kredensial berikut untuk masuk ke dalam aplikasi:

| Peran (Role) | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin` | Seluruh menu & data master |
| **Petugas / Kasir** | `petugas` | `petugas` | Transaksi & Laporan harian |

---

*Catatan: Aplikasi ini dikembangkan menggunakan antarmuka modern bebas border (flat look UI) dengan visualisasi yang nyaman untuk melayani kebutuhan Point of Sale secara efisien.*
