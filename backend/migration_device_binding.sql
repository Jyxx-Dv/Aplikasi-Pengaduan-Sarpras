-- Migration for Registration Approval & Device Binding System

USE db_pengaduan_sekolah;

-- 1. Add status_registrasi and device_hash columns to siswa table
ALTER TABLE siswa
ADD COLUMN IF NOT EXISTS status_registrasi ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'APPROVED',
ADD COLUMN IF NOT EXISTS alasan_penolakan TEXT DEFAULT NULL,
ADD COLUMN IF NOT EXISTS device_hash VARCHAR(64) DEFAULT NULL,
ADD COLUMN IF NOT EXISTS registered_at DATETIME DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS device_bound_at DATETIME DEFAULT NULL;

-- Set existing students to APPROVED so legacy seeded data continues working seamlessly
UPDATE siswa SET status_registrasi = 'APPROVED' WHERE status_registrasi IS NULL OR status_registrasi = 'PENDING';

-- 2. Create device_registrations table (Constraint: 1 Device = 1 Student Account Registration)
CREATE TABLE IF NOT EXISTS device_registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    device_hash VARCHAR(64) NOT NULL UNIQUE,
    nis_terdaftar VARCHAR(20) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (nis_terdaftar) REFERENCES siswa(nis) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Create device_history_log table (Audit Trail for Reset, Approval & Device Transfers)
CREATE TABLE IF NOT EXISTS device_history_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nis VARCHAR(20) NOT NULL,
    id_admin INT DEFAULT NULL,
    aksi ENUM('REGISTRASI', 'APPROVE', 'REJECT', 'BIND_DEVICE', 'RESET_DEVICE', 'TRANSFER_DEVICE') NOT NULL,
    old_device_hash VARCHAR(64) DEFAULT NULL,
    new_device_hash VARCHAR(64) DEFAULT NULL,
    alasan TEXT DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (nis) REFERENCES siswa(nis) ON DELETE CASCADE,
    FOREIGN KEY (id_admin) REFERENCES admin(id_admin) ON DELETE SET NULL
) ENGINE=InnoDB;
