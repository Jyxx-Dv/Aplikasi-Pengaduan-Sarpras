-- Database: db_pengaduan_sekolah

CREATE DATABASE IF NOT EXISTS db_pengaduan_sekolah CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_pengaduan_sekolah;

-- Table: admin
CREATE TABLE IF NOT EXISTS admin (
    id_admin INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- Table: siswa
CREATE TABLE IF NOT EXISTS siswa (
    nis VARCHAR(20) PRIMARY KEY,
    nama_siswa VARCHAR(100) NOT NULL,
    kelas VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- Table: kategori
CREATE TABLE IF NOT EXISTS kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    ket_kategori VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- Table: aspirasi
CREATE TABLE IF NOT EXISTS aspirasi (
    id_aspirasi INT AUTO_INCREMENT PRIMARY KEY,
    nis VARCHAR(20) NOT NULL,
    id_kategori INT NOT NULL,
    lokasi VARCHAR(150) NOT NULL,
    keterangan TEXT NOT NULL,
    foto VARCHAR(255) DEFAULT NULL,
    status ENUM('Menunggu', 'Diproses', 'Selesai') DEFAULT 'Menunggu',
    feedback TEXT DEFAULT NULL,
    tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (nis) REFERENCES siswa(nis) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_nis (nis),
    INDEX idx_status (status)
) ENGINE=InnoDB;

-- Table: riwayat_status
CREATE TABLE IF NOT EXISTS riwayat_status (
    id_riwayat INT AUTO_INCREMENT PRIMARY KEY,
    id_aspirasi INT NOT NULL,
    status ENUM('Menunggu', 'Diproses', 'Selesai') NOT NULL,
    catatan TEXT DEFAULT NULL,
    id_admin INT DEFAULT NULL,
    tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_aspirasi) REFERENCES aspirasi(id_aspirasi) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (id_admin) REFERENCES admin(id_admin) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_aspirasi (id_aspirasi)
) ENGINE=InnoDB;

-- Insert Default Data
-- Admin username: admin, password: admin123 (hashed)
INSERT INTO admin (username, password) VALUES
('admin', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi');

-- Siswa nis: 12345, nama: Budi Santoso, kelas: XII PPLG 1, password: siswa123 (hashed)
INSERT INTO siswa (nis, nama_siswa, kelas, password) VALUES
('12345', 'Budi Santoso', 'XII PPLG 1', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi');

-- Default Kategori Spesifik & Lengkap
INSERT INTO kategori (ket_kategori) VALUES
('Ruang Kelas (Meja, Kursi, Papan Tulis, Proyektor, AC/Kipas)'),
('Laboratorium Komputer & IPA (Komputer, Alat Lab, Listrik)'),
('Kantin Sekolah (Wastafel, Meja/Kursi, Kebersihan, Keran)'),
('Toilet & Kamar Mandi (Pintu, Keran, Air, Gayung, Kebersihan)'),
('Fasilitas Olahraga (Lapangan, Ring Basket, Net Voli, Gawang)'),
('Perpustakaan & Ruang Baca (Meja Baca, Rak Buku, Lampu)');
