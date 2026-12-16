import pymysql

conn = pymysql.connect(host='localhost', user='root', password='', database='db_pengaduan_sekolah', charset='utf8mb4')
try:
    with conn.cursor() as cursor:
        cursor.execute("SHOW CREATE TABLE siswa")
        res = cursor.fetchone()
        print("Siswa Table Definition:\n", res[1])
finally:
    conn.close()
