import urllib.request
import json

for prefix in ["pengaduan", "pengaduan_api"]:
    login_url = f"http://localhost/{prefix}/api/auth/login.php"
    login_data = json.dumps({"identifier": "12345", "password": "siswa123"}).encode('utf-8')
    req = urllib.request.Request(login_url, data=login_data, method='POST')
    req.add_header('Content-Type', 'application/json')
    try:
        with urllib.request.urlopen(req) as resp:
            print(f"SUCCESS with prefix '{prefix}':", resp.read().decode())
            break
    except Exception as e:
        print(f"Failed prefix '{prefix}': {e}")
