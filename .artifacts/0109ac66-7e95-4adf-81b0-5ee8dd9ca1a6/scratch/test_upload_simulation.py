import urllib.request
import base64
import os
import json

# 1. Login or get token for user '12345'
# Let's check how login works: POST http://localhost/pengaduan/api/auth/login.php
login_url = "http://localhost/pengaduan/api/auth/login.php"
login_data = json.dumps({"identifier": "12345", "password": "siswa123"}).encode('utf-8')

req = urllib.request.Request(login_url, data=login_data, method='POST')
req.add_header('Content-Type', 'application/json')

try:
    with urllib.request.urlopen(req) as resp:
        res = json.loads(resp.read().decode('utf-8'))
        print("Login result:", res)
        token = res["data"]["token"]
except Exception as e:
    print("Login failed, ensure Apache XAMPP is running and database is seeded:", e)
    exit(1)

# 2. Test uploading pengaduan with image
url = "http://localhost/pengaduan/api/siswa/pengaduan.php"

img_path = "test_proof.jpg"
with open(img_path, "wb") as f:
    # Minimal JPEG header
    f.write(b'\xff\xd8\xff\xe0\x00\x10JFIF\x00\x01\x01\x01\x00`\x00`\x00\x00\xff\xdb\x00C\x00\x08\x06\x06\x07\x06\x05\x08\x07\x07\x07\t\t\x08\n\x0c\x14\r\x0c\x0b\x0b\x0c\x19\x12\x13\x0f\x14\x1d\x1a\x1f \x1d\x1a\x1c\x1c$')

boundary = '----WebKitFormBoundary7MA4YWxkTrZu0gW'
body = []

body.append(f'--{boundary}\r\n'.encode())
body.append(b'Content-Disposition: form-data; name="id_kategori"\r\n\r\n')
body.append(b'1\r\n')

body.append(f'--{boundary}\r\n'.encode())
body.append(b'Content-Disposition: form-data; name="lokasi"\r\n\r\n')
body.append(b'Lab Komputer 1\r\n')

body.append(f'--{boundary}\r\n'.encode())
body.append(b'Content-Disposition: form-data; name="keterangan"\r\n\r\n')
body.append(b'Monitor rusak saat praktikum\r\n')

with open(img_path, "rb") as f:
    file_data = f.read()

body.append(f'--{boundary}\r\n'.encode())
body.append(f'Content-Disposition: form-data; name="foto"; filename="{img_path}"\r\n'.encode())
body.append(b'Content-Type: image/jpeg\r\n\r\n')
body.append(file_data)
body.append(b'\r\n')

body.append(f'--{boundary}--\r\n'.encode())
data = b''.join(body)

req_upload = urllib.request.Request(url, data=data, method='POST')
req_upload.add_header('Authorization', f'Bearer {token}')
req_upload.add_header('Content-Type', f'multipart/form-data; boundary={boundary}')

try:
    with urllib.request.urlopen(req_upload) as resp:
        print("Upload result:", resp.read().decode('utf-8'))
except Exception as e:
    print("Upload error:", e)
finally:
    if os.path.exists(img_path):
        os.remove(img_path)
