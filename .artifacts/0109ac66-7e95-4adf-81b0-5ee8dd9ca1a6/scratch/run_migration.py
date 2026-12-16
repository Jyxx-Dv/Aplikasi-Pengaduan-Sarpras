import pymysql

conn = pymysql.connect(host='localhost', user='root', password='', database='db_pengaduan_sekolah', charset='utf8mb4')
try:
    with conn.cursor() as cursor:
        cursor.execute("UPDATE siswa SET status_registrasi = 'APPROVED' WHERE status_registrasi IS NULL OR status_registrasi = ''")

        # 2. device_registrations
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS device_registrations (
                id INT AUTO_INCREMENT PRIMARY KEY,
                device_hash VARCHAR(64) NOT NULL UNIQUE,
                nis_terdaftar VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_dev_reg_siswa FOREIGN KEY (nis_terdaftar) REFERENCES siswa(nis) ON DELETE CASCADE ON UPDATE CASCADE
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
        """)
        print("Created device_registrations table.")

        # 3. device_history_log
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS device_history_log (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nis VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                id_admin INT DEFAULT NULL,
                aksi ENUM('REGISTRASI', 'APPROVE', 'REJECT', 'BIND_DEVICE', 'RESET_DEVICE', 'TRANSFER_DEVICE') NOT NULL,
                old_device_hash VARCHAR(64) DEFAULT NULL,
                new_device_hash VARCHAR(64) DEFAULT NULL,
                alasan TEXT DEFAULT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_dev_hist_siswa FOREIGN KEY (nis) REFERENCES siswa(nis) ON DELETE CASCADE ON UPDATE CASCADE,
                CONSTRAINT fk_dev_hist_admin FOREIGN KEY (id_admin) REFERENCES admin(id_admin) ON DELETE SET NULL ON UPDATE CASCADE
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
        """)
        print("Created device_history_log table.")

    conn.commit()
    print("Migration executed successfully!")
finally:
    conn.close()
