import pymysql

try:
    conn = pymysql.connect(host='localhost', user='root', password='', database='db_pengaduan_sekolah', charset='utf8mb4')
    with conn.cursor() as cursor:
        cursor.execute("UPDATE siswa SET password = 'siswa123' WHERE nis = '12345'")
        cursor.execute("UPDATE admin SET password = 'admin123' WHERE username = 'admin'")
        conn.commit()
    print("SUCCESS: Passwords updated to plain text 'siswa123' and 'admin123'")
except Exception as e:
    print("ERROR:", e)
finally:
    try:
        conn.close()
    except:
        pass
