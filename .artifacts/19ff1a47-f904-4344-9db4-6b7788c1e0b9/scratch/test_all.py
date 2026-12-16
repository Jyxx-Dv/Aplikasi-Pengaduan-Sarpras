import urllib.request
import json

def test_login(identifier, password):
    url = "http://localhost/pengaduan_api/api/auth/login.php"
    payload = {"identifier": identifier, "password": password}
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(url, data=data, headers={"Content-Type": "application/json"}, method="POST")
    try:
        with urllib.request.urlopen(req) as resp:
            print(f"Login ({identifier}):", resp.status, resp.read().decode())
    except urllib.error.HTTPError as e:
        print(f"Login ({identifier}) HTTP ERROR:", e.code, e.read().decode())

def test_kategori():
    url = "http://localhost/pengaduan_api/api/kategori/index.php"
    try:
        with urllib.request.urlopen(url) as resp:
            print("Kategori:", resp.status, resp.read().decode())
    except urllib.error.HTTPError as e:
        print("Kategori HTTP ERROR:", e.code, e.read().decode())

if __name__ == "__main__":
    print("--- RUNNING BACKEND API VALIDATION ---")
    test_kategori()
    test_login("12345", "siswa123")
    test_login("admin", "admin123")
