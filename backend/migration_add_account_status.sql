-- Migration: tambah status aktif untuk siswa dan admin.
-- Jalankan sekali pada database yang sudah ada (kompatibel MariaDB/MySQL modern).
ALTER TABLE siswa ADD COLUMN IF NOT EXISTS aktif TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE admin ADD COLUMN IF NOT EXISTS aktif TINYINT(1) NOT NULL DEFAULT 1;
