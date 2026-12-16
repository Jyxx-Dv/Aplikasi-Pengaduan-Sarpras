import pymysql

try:
    conn = pymysql.connect(host='localhost', user='root', password='', database='db_pengaduan_sekolah', charset='utf8mb4')
    with conn.cursor() as cursor:
        # Clear / Insert admin (password: admin123 -> plain text or hash)
        cursor.execute("DELETE FROM admin WHERE username = 'admin'")
        cursor.execute("INSERT INTO admin (username, password, aktif) VALUES ('admin', 'admin123', 1)")

        # Clear / Insert siswa (password: siswa123 -> plain text or hash)
        cursor.execute("DELETE FROM siswa WHERE nis = '12345'")
        cursor.execute("INSERT INTO siswa (nis, nama_siswa, kelas, password, aktif) VALUES ('12345', 'Siswa Test', 'XII PPLG 1', 'siswa123', 1)")

        conn.commit()
    print("SUCCESS: Default accounts seeded!")
except Exception as e:
    print("ERROR:", e)
finally:
    try:
        conn.close()
    except:
        pass
