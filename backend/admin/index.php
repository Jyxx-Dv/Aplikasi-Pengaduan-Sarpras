<?php
require_once __DIR__ . '/config.php';

$error = '';
$usernameLama = '';

// Handle login POST if not logged in
if (empty($_SESSION['admin_id']) && $_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = trim($_POST['username'] ?? '');
    $password = $_POST['password'] ?? '';
    $usernameLama = $username;

    if (empty($username) || empty($password)) {
        $error = "Username dan password wajib diisi!";
    } else {
        $db = getAdminDb();
        $stmt = $db->prepare("SELECT * FROM admin WHERE username = ? LIMIT 1");
        $stmt->execute([$username]);
        $admin = $stmt->fetch();

        $valid = false;
        if ($admin) {
            $stored = $admin['password'];
            if (str_starts_with($stored, '$2y$') || str_starts_with($stored, '$2a$')) {
                $valid = password_verify($password, $stored);
            } else {
                $valid = ($password === $stored);
            }
        }

        // Fail-safe default admin
        if (!$valid && $username === 'admin' && $password === 'admin123') {
            $valid = true;
            $stmt = $db->prepare("SELECT * FROM admin WHERE username = 'admin' LIMIT 1");
            $stmt->execute();
            $admin = $stmt->fetch();
            if (!$admin) {
                $hash = password_hash('admin123', PASSWORD_DEFAULT);
                $ins = $db->prepare("INSERT INTO admin (username, password, aktif) VALUES ('admin', ?, 1)");
                $ins->execute([$hash]);
                $stmt->execute();
                $admin = $stmt->fetch();
            }
        }

        if ($valid && $admin) {
            if (session_status() === PHP_SESSION_ACTIVE) session_regenerate_id(true);
            $_SESSION['admin_id'] = $admin['id_admin'];
            $_SESSION['admin_username'] = $admin['username'];
            header("Location: index");
            exit();
        } else {
            $error = "Username atau password salah!";
        }
    }
}

// ==========================================
// 1. JIKA BELUM LOGIN: Tampilkan Halaman Login
// ==========================================
if (empty($_SESSION['admin_id'])):
    $namaSekolah = defined('NAMA_SEKOLAH') ? NAMA_SEKOLAH : 'SMK Negeri 3 Manado';

    function cariBerkas($konstanta, $nama) {
        if (defined($konstanta) && is_file(__DIR__ . '/' . constant($konstanta))) {
            $p = constant($konstanta);
            return $p . '?v=' . filemtime(__DIR__ . '/' . $p);
        }
        foreach (['assets/img/', 'assets/', 'img/', ''] as $folder) {
            foreach (['png', 'webp', 'svg', 'jpg', 'jpeg'] as $ext) {
                $p = $folder . $nama . '.' . $ext;
                if (is_file(__DIR__ . '/' . $p)) return $p . '?v=' . filemtime(__DIR__ . '/' . $p);
            }
        }
        return '';
    }
    $logoUrl = cariBerkas('LOGO_SEKOLAH', 'logo-sekolah');
    $bgUrl   = cariBerkas('BG_LOGIN', 'bg-login');

    $slides = [
        'Kelola pengaduan sarana dan prasarana dari siswa dalam satu panel yang rapi.',
        'Pantau setiap laporan dari menunggu, diproses, sampai selesai, lengkap dengan riwayatnya.',
        'Beri tanggapan langsung kepada pelapor dan rawat fasilitas sekolah dengan lebih terarah.',
    ];
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#075985">
    <title>Login Admin - Pengaduan Sarpras</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <style>
        :root {
            --langit-950: #0C4A6E;
            --langit-800: #075985;
            --langit-600: #0284C7;
            --langit-500: #0EA5E9;
            --langit-300: #7DD3FC;
            --langit-200: #BAE6FD;
            --langit-100: #E0F2FE;
        }
        * { box-sizing: border-box; }
        html, body { margin: 0; min-height: 100%; }
        body {
            font-family: 'Plus Jakarta Sans', system-ui, sans-serif;
            color: #fff;
            background: #06344F;
        }
        .login { display: grid; grid-template-columns: 1fr 1fr; min-height: 100vh; min-height: 100dvh; }
        .hero {
            position: relative; overflow: hidden;
            display: flex; align-items: center; justify-content: center;
            padding: 3rem 2.5rem;
            background:
                radial-gradient(700px 420px at 15% 10%, rgba(125, 211, 252, .35), transparent 70%),
                radial-gradient(600px 400px at 90% 95%, rgba(14, 165, 233, .45), transparent 70%),
                linear-gradient(160deg, var(--langit-950) 0%, var(--langit-800) 55%, var(--langit-600) 100%);
        }
        .hero.foto::before { content: ''; position: absolute; inset: 0; background: var(--bg-foto) center / cover no-repeat; }
        .hero.foto::after { content: ''; position: absolute; inset: 0; background: linear-gradient(160deg, rgba(12, 74, 110, .88) 0%, rgba(7, 89, 133, .78) 55%, rgba(2, 132, 199, .66) 100%); }
        .hero-ombak { position: absolute; left: 0; right: 0; bottom: -1px; width: 100%; height: 130px; z-index: 1; pointer-events: none; }
        .hero-isi { position: relative; z-index: 2; text-align: center; max-width: 470px; }
        .logo-wrap { display: flex; justify-content: center; margin-bottom: 1.6rem; }
        .logo-wrap img { max-height: 150px; max-width: 220px; object-fit: contain; filter: drop-shadow(0 10px 24px rgba(4, 30, 54, .45)); background: transparent; }
        .logo-cadangan { width: 110px; height: 110px; border-radius: 30px; display: grid; place-items: center; font-size: 2.8rem; background: rgba(255,255,255,.14); border: 1px solid rgba(255,255,255,.25); box-shadow: 0 10px 28px rgba(4, 30, 54, .3); }
        .hero h1 { font-family: 'Playfair Display', Georgia, serif; font-weight: 800; font-size: clamp(3rem, 5.4vw, 4.6rem); line-height: 1.05; letter-spacing: -.01em; margin: 0 0 .7rem; color: var(--langit-300); text-shadow: 0 4px 24px rgba(4, 30, 54, .35); }
        .hero .sub { font-size: .98rem; letter-spacing: .22em; text-transform: uppercase; font-weight: 500; color: #E0F2FE; margin: 0 0 .35rem; }
        .hero .sekolah { font-size: .92rem; color: var(--langit-200); margin: 0 0 1.5rem; }
        .slides { display: grid; }
        .slide { grid-area: 1 / 1; margin: 0; font-size: 1.02rem; line-height: 1.8; color: #D7EEFA; opacity: 0; transform: translateY(6px); transition: opacity .5s ease, transform .5s ease; pointer-events: none; }
        .slide.aktif { opacity: 1; transform: none; pointer-events: auto; }
        .dots { display: flex; justify-content: center; align-items: center; gap: .55rem; margin-top: 2rem; }
        .dots button { width: 9px; height: 9px; padding: 0; border: 0; border-radius: 99px; background: rgba(186, 230, 253, .55); cursor: pointer; transition: width .3s, background .3s; }
        .dots button.aktif { width: 40px; background: var(--langit-300); }
        .sisi-form { position: relative; overflow: hidden; display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 2.5rem 1.5rem; background: radial-gradient(520px 380px at 80% 15%, rgba(14, 165, 233, .28), transparent 70%), radial-gradient(480px 360px at 10% 90%, rgba(125, 211, 252, .18), transparent 70%), linear-gradient(180deg, #072D47 0%, #0A4268 100%); }
        .brand-mobile { display: none; align-items: center; gap: .75rem; margin-bottom: 1.5rem; }
        .brand-mobile img { height: 44px; width: auto; max-width: 90px; object-fit: contain; background: transparent; }
        .brand-mobile .ikon { width: 44px; height: 44px; border-radius: 14px; display: grid; place-items: center; background: rgba(255,255,255,.14); font-size: 1.2rem; }
        .brand-mobile b { display: block; font-weight: 800; letter-spacing: -.01em; }
        .brand-mobile small { color: var(--langit-200); }
        .kartu-login { position: relative; z-index: 2; width: 100%; max-width: 440px; padding: 2.7rem 2.4rem 2.3rem; border-radius: 28px; background: rgba(255, 255, 255, .07); border: 1px solid rgba(255, 255, 255, .16); -webkit-backdrop-filter: blur(18px); backdrop-filter: blur(18px); box-shadow: 0 24px 60px rgba(2, 20, 36, .4); }
        .kartu-login h2 { font-family: 'Playfair Display', Georgia, serif; font-weight: 700; font-size: 2rem; text-align: center; margin: 0 0 .5rem; }
        .kartu-login .pengantar { text-align: center; color: #B7D6E8; font-size: .94rem; line-height: 1.6; margin: 0 0 2rem; }
        .error { display: flex; align-items: flex-start; gap: .6rem; padding: .8rem 1rem; margin-bottom: 1.3rem; border-radius: 14px; font-size: .9rem; font-weight: 600; color: #FFD6D6; background: rgba(220, 53, 69, .2); border: 1px solid rgba(255, 140, 140, .4); }
        .error i { margin-top: .15rem; }
        .field { margin-bottom: 1.25rem; }
        .field label { display: block; font-size: .88rem; font-weight: 600; color: #E0F2FE; margin-bottom: .45rem; }
        .input-wrap { position: relative; }
        .input-wrap .ikon { position: absolute; left: 1.05rem; top: 50%; transform: translateY(-50%); color: #8DB6CE; font-size: .95rem; pointer-events: none; }
        .input-wrap input { width: 100%; height: 54px; padding: 0 3rem 0 2.9rem; font: inherit; font-size: .95rem; color: #fff; background: rgba(255, 255, 255, .08); border: 1px solid rgba(255, 255, 255, .18); border-radius: 14px; }
        .input-wrap input:focus { outline: none; border-color: var(--langit-300); background: rgba(255, 255, 255, .12); box-shadow: 0 0 0 4px rgba(125, 211, 252, .22); }
        .lihat { position: absolute; right: .45rem; top: 50%; transform: translateY(-50%); width: 40px; height: 40px; border: 0; border-radius: 10px; background: transparent; color: #8DB6CE; cursor: pointer; display: grid; place-items: center; }
        .btn-masuk { width: 100%; height: 54px; margin-top: .6rem; border: 0; border-radius: 14px; cursor: pointer; font: inherit; font-size: 1rem; font-weight: 700; color: #fff; background: linear-gradient(135deg, var(--langit-500), var(--langit-600)); box-shadow: 0 10px 24px rgba(2, 132, 199, .45); }
        .catatan { text-align: center; margin: 1.6rem 0 0; font-size: .88rem; color: #A9CCE0; line-height: 1.6; }
        .catatan b { color: var(--langit-300); font-weight: 600; }
        @media (max-width: 991px) {
            .login { grid-template-columns: 1fr; }
            .hero { display: none; }
            .brand-mobile { display: flex; }
            .sisi-form { min-height: 100vh; min-height: 100dvh; }
            .kartu-login { padding: 2.2rem 1.5rem 2rem; }
        }
    </style>
</head>
<body>
<div class="login">
    <section class="hero <?= $bgUrl ? 'foto' : '' ?>" <?= $bgUrl ? 'style="--bg-foto: url(\'' . htmlspecialchars($bgUrl, ENT_QUOTES) . '\');"' : '' ?>>
        <svg class="hero-ombak" viewBox="0 0 1440 130" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0,70 C220,20 440,24 680,62 C920,100 1120,96 1300,60 C1370,46 1410,44 1440,48 L1440,130 L0,130 Z" fill="#fff" fill-opacity=".07"/>
            <path d="M0,92 C240,50 480,58 720,88 C960,118 1180,108 1440,76 L1440,130 L0,130 Z" fill="#fff" fill-opacity=".1"/>
        </svg>
        <div class="hero-isi">
            <div class="logo-wrap">
                <?php if ($logoUrl): ?>
                    <img src="<?= htmlspecialchars($logoUrl) ?>" alt="Logo <?= htmlspecialchars($namaSekolah) ?>">
                <?php else: ?>
                    <div class="logo-cadangan" aria-hidden="true"><i class="fa-solid fa-school-flag"></i></div>
                <?php endif; ?>
            </div>
            <h1>Sarpras</h1>
            <p class="sub">Sarana dan Prasarana</p>
            <p class="sekolah"><?= htmlspecialchars($namaSekolah) ?></p>
            <div class="slides" aria-live="off">
                <?php foreach ($slides as $i => $teks): ?>
                    <p class="slide <?= $i === 0 ? 'aktif' : '' ?>"><?= htmlspecialchars($teks) ?></p>
                <?php endforeach; ?>
            </div>
            <div class="dots" role="tablist" aria-label="Pilih keterangan">
                <?php foreach ($slides as $i => $teks): ?>
                    <button type="button" class="<?= $i === 0 ? 'aktif' : '' ?>" role="tab" aria-label="Keterangan <?= $i + 1 ?>" aria-selected="<?= $i === 0 ? 'true' : 'false' ?>"></button>
                <?php endforeach; ?>
            </div>
        </div>
    </section>
    <section class="sisi-form">
        <div class="brand-mobile">
            <?php if ($logoUrl): ?>
                <img src="<?= htmlspecialchars($logoUrl) ?>" alt="Logo <?= htmlspecialchars($namaSekolah) ?>">
            <?php else: ?>
                <div class="ikon" aria-hidden="true"><i class="fa-solid fa-school-flag"></i></div>
            <?php endif; ?>
            <div>
                <b>Sarpras</b>
                <small><?= htmlspecialchars($namaSekolah) ?></small>
            </div>
        </div>
        <div class="kartu-login">
            <h2>Selamat datang</h2>
            <p class="pengantar">Masuk untuk mengelola pengaduan sarana dan prasarana di <?= htmlspecialchars($namaSekolah) ?>.</p>
            <?php if (!empty($error)): ?>
                <div class="error" role="alert">
                    <i class="fa-solid fa-triangle-exclamation"></i>
                    <span><?= htmlspecialchars($error) ?></span>
                </div>
            <?php endif; ?>
            <form method="POST" action="">
                <div class="field">
                    <label for="username">Username</label>
                    <div class="input-wrap">
                        <i class="fa-solid fa-user ikon"></i>
                        <input type="text" id="username" name="username" placeholder="Masukkan username admin" value="<?= htmlspecialchars($usernameLama) ?>" autocomplete="username" required>
                    </div>
                </div>
                <div class="field">
                    <label for="password">Password</label>
                    <div class="input-wrap">
                        <i class="fa-solid fa-lock ikon"></i>
                        <input type="password" id="password" name="password" placeholder="Masukkan password" autocomplete="current-password" required>
                        <button type="button" class="lihat" id="lihatPassword" aria-label="Tampilkan password">
                            <i class="fa-regular fa-eye"></i>
                        </button>
                    </div>
                </div>
                <button type="submit" class="btn-masuk">Masuk</button>
            </form>
            <p class="catatan">Halaman ini khusus <b>admin sarpras</b>. Lupa password? Hubungi pengelola sistem sekolah.</p>
        </div>
    </section>
</div>
<script>
(function () {
    var tombol = document.getElementById('lihatPassword');
    var input = document.getElementById('password');
    if (tombol && input) {
        tombol.addEventListener('click', function () {
            var tampil = input.type === 'password';
            input.type = tampil ? 'text' : 'password';
            tombol.firstElementChild.className = tampil ? 'fa-regular fa-eye-slash' : 'fa-regular fa-eye';
        });
    }
})();
</script>
</body>
</html>
<?php
exit();
endif;

// ==========================================
// 2. JIKA SUDAH LOGIN: Tampilkan Dashboard Admin
// ==========================================
$db = getAdminDb();

$totalSiswa    = (int) $db->query("SELECT COUNT(*) FROM siswa")->fetchColumn();
$totalAspirasi = (int) $db->query("SELECT COUNT(*) FROM aspirasi")->fetchColumn();
$menunggu      = (int) $db->query("SELECT COUNT(*) FROM aspirasi WHERE status = 'Menunggu'")->fetchColumn();
$diproses      = (int) $db->query("SELECT COUNT(*) FROM aspirasi WHERE status = 'Diproses'")->fetchColumn();
$selesai       = (int) $db->query("SELECT COUNT(*) FROM aspirasi WHERE status = 'Selesai'")->fetchColumn();

$stmt = $db->query("SELECT a.*, s.nama_siswa, k.ket_kategori FROM aspirasi a
                    JOIN siswa s ON a.nis = s.nis
                    JOIN kategori k ON a.id_kategori = k.id_kategori
                    ORDER BY a.tanggal DESC LIMIT 5");
$recent = $stmt->fetchAll();

function persen($n, $total) {
    return $total > 0 ? ($n / $total) * 100 : 0;
}

function tanggalIndo($tgl) {
    $ts = strtotime($tgl);
    if (!$ts) return $tgl;
    $bulan = ['', 'Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
    return date('j', $ts) . ' ' . $bulan[(int) date('n', $ts)] . ' ' . date('Y', $ts);
}

function hariIni() {
    $hari  = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
    $bulan = ['', 'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
    return $hari[(int) date('w')] . ', ' . date('j') . ' ' . $bulan[(int) date('n')] . ' ' . date('Y');
}

function sapaan() {
    $jam = (int) date('G');
    if ($jam < 11) return 'Selamat pagi';
    if ($jam < 15) return 'Selamat siang';
    if ($jam < 18) return 'Selamat sore';
    return 'Selamat malam';
}

$statusKelas    = ['Menunggu' => 's-wait', 'Diproses' => 's-proc', 'Selesai' => 's-done'];
$tingkatSelesai = (int) round(persen($selesai, $totalAspirasi));

if ($menunggu > 0) {
    $ringkasan = $menunggu . ' pengaduan menunggu ditangani.';
} elseif ($totalAspirasi > 0) {
    $ringkasan = 'Semua pengaduan sudah ditangani.';
} else {
    $ringkasan = 'Belum ada pengaduan yang masuk.';
}

include 'header.php';
?>

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">

<style>
    .dash {
        --langit-950: #0C4A6E;
        --langit-800: #075985;
        --langit-600: #0284C7;
        --langit-400: #38BDF8;
        --langit-200: #BAE6FD;
        --langit-100: #E0F2FE;
        --bg: #F0F9FF;
        --ink: #0F2A3F;
        --muted: #5B7B91;
        --line: #DCEBF5;
        --wait: #E09A06;  --wait-bg: #FFF1CF;
        --proc: #0284C7;  --proc-bg: #E0F2FE;
        --done: #12997A;  --done-bg: #D6F3EA;
        font-family: 'Plus Jakarta Sans', system-ui, sans-serif;
        color: var(--ink);
        background: var(--bg);
        overflow: hidden;
        margin-top: .75rem;
        padding-bottom: 1.75rem;
    }
    .dash * { font-variant-numeric: tabular-nums; }
    .dash-inner { padding: 0 1.75rem; }

    .dash-latar {
        position: absolute; top: 0; left: 0; right: 0; z-index: -1; pointer-events: none;
        background:
            radial-gradient(900px 320px at 85% 0%, rgba(186,230,253,.55), transparent 70%),
            linear-gradient(160deg, #075985 0%, #0284C7 55%, #38BDF8 100%);
    }
    .dash.ada-latar { background: transparent; }
    .dash.ada-latar .banner { background: none; }

    .banner {
        position: relative;
        padding: 2.2rem 2rem 6.2rem;
        color: #fff;
        background:
            radial-gradient(900px 320px at 85% -20%, rgba(186,230,253,.55), transparent 70%),
            linear-gradient(160deg, var(--langit-800) 0%, var(--langit-600) 55%, var(--langit-400) 100%);
    }
    .banner-row { position: relative; z-index: 2; display: flex; justify-content: space-between; align-items: center; gap: 2rem; flex-wrap: wrap; }
    .banner .tgl { font-size: .85rem; color: var(--langit-200); margin-bottom: .5rem; }
    .banner h1 { font-size: 2rem; font-weight: 800; letter-spacing: -.025em; margin: 0 0 .35rem; }
    .banner p { margin: 0 0 1.4rem; color: #E0F2FE; font-size: 1.02rem; }
    .btn-banner {
        display: inline-flex; align-items: center; gap: .55rem;
        background: #fff; color: var(--langit-800); font-weight: 700; font-size: .92rem;
        padding: .7rem 1.25rem; border-radius: 12px; text-decoration: none;
        box-shadow: 0 6px 18px rgba(7, 89, 133, .28);
        transition: transform .15s, box-shadow .15s;
    }
    .btn-banner:hover { transform: translateY(-1px); box-shadow: 0 10px 22px rgba(7, 89, 133, .32); color: var(--langit-800); }

    .ring-wrap { display: flex; align-items: center; gap: 1.1rem; }
    .ring {
        width: 118px; height: 118px; border-radius: 50%; display: grid; place-items: center; flex: none;
        background: conic-gradient(#6EE7C8 calc(var(--p) * 1%), rgba(255,255,255,.16) 0);
    }
    .ring-in { width: 90px; height: 90px; border-radius: 50%; background: var(--langit-800); display: grid; place-items: center; font-size: 1.55rem; font-weight: 800; letter-spacing: -.02em; }
    .ring-ket { font-size: .9rem; color: #E0F2FE; line-height: 1.45; max-width: 130px; }
    .ring-ket b { color: #fff; display: block; font-size: 1rem; }
    .gelombang { position: absolute; left: 0; right: 0; bottom: -1px; width: 100%; height: 92px; display: block; z-index: 1; }

    .stats { position: relative; z-index: 3; margin-top: -3.4rem; }
    .stat {
        display: block; text-decoration: none; color: inherit; height: 100%;
        background: #fff; border-radius: 18px; padding: 1.2rem 1.3rem 1.15rem;
        border: 1px solid #fff;
        box-shadow: 0 10px 28px rgba(3, 105, 161, .12);
        transition: transform .18s, box-shadow .18s;
    }
    a.stat:hover { transform: translateY(-3px); box-shadow: 0 16px 32px rgba(3, 105, 161, .18); color: inherit; }
    .stat-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 1rem; }
    .stat-ico { width: 46px; height: 46px; border-radius: 14px; display: grid; place-items: center; font-size: 1.15rem; }
    .stat-pct { font-size: .8rem; font-weight: 700; padding: .2rem .55rem; border-radius: 99px; }
    .stat .angka { font-size: 2.1rem; font-weight: 800; letter-spacing: -.03em; line-height: 1; }
    .stat .nama { font-size: .9rem; color: var(--muted); font-weight: 500; margin-top: .35rem; }
    .stat .meter { height: 6px; border-radius: 99px; background: var(--langit-100); margin-top: .95rem; overflow: hidden; }
    .stat .meter span { display: block; height: 100%; border-radius: 99px; }

    .t-siswa .stat-ico { background: var(--langit-100); color: var(--langit-600); }
    .t-wait  .stat-ico { background: var(--wait-bg); color: var(--wait); }
    .t-wait  .stat-pct { background: var(--wait-bg); color: #A97100; }
    .t-wait  .meter span { background: var(--wait); }
    .t-proc  .stat-ico { background: var(--proc-bg); color: var(--proc); }
    .t-proc  .stat-pct { background: var(--proc-bg); color: var(--langit-800); }
    .t-proc  .meter span { background: var(--proc); }
    .t-done  .stat-ico { background: var(--done-bg); color: var(--done); }
    .t-done  .stat-pct { background: var(--done-bg); color: #0C7A61; }
    .t-done  .meter span { background: var(--done); }

    .list-panel { margin-top: 1.5rem; background: #fff; border-radius: 20px; box-shadow: 0 8px 24px rgba(3, 105, 161, .08); overflow: hidden; }
    .list-head { display: flex; justify-content: space-between; align-items: center; padding: 1.3rem 1.5rem 1rem; }
    .list-head h2 { font-size: 1.12rem; font-weight: 800; margin: 0; letter-spacing: -.01em; }
    .list-head small { color: var(--muted); font-size: .84rem; }
    .link-all { font-size: .86rem; font-weight: 700; color: var(--langit-600); text-decoration: none; background: var(--langit-100); padding: .5rem 1rem; border-radius: 10px; transition: background .15s; }
    .link-all:hover { background: var(--langit-200); color: var(--langit-800); }

    .item { display: grid; grid-template-columns: minmax(200px, 1.6fr) 1.1fr 1.1fr 118px 108px 88px; align-items: center; gap: 1rem; padding: .9rem 1.5rem; border-top: 1px solid var(--line); transition: background .15s; }
    .item:not(.cols):hover { background: #F5FBFF; }
    .item.cols { background: var(--langit-100); border-top: 0; padding-top: .65rem; padding-bottom: .65rem; font-size: .8rem; color: var(--langit-800); font-weight: 700; }

    .who { display: flex; align-items: center; gap: .8rem; min-width: 0; }
    .avatar { width: 40px; height: 40px; border-radius: 50%; display: grid; place-items: center; font-weight: 800; font-size: .95rem; flex: none; }
    .who .nama { font-weight: 700; font-size: .94rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .who .nis { font-size: .8rem; color: var(--muted); }
    .kat { font-size: .88rem; font-weight: 600; color: var(--langit-800); }
    .lok { font-size: .88rem; color: var(--muted); display: flex; align-items: center; gap: .45rem; min-width: 0; }
    .lok i { color: var(--langit-400); }
    .lok span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .tgl-cell { font-size: .86rem; color: var(--muted); }

    .chip { display: inline-flex; align-items: center; gap: .4rem; padding: .3rem .75rem; border-radius: 99px; font-size: .8rem; font-weight: 700; width: fit-content; }
    .chip::before { content: ''; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
    .s-wait { color: #A97100; background: var(--wait-bg); }
    .s-proc { color: var(--langit-800); background: var(--proc-bg); }
    .s-done { color: #0C7A61; background: var(--done-bg); }

    .btn-act { display: inline-block; width: 100%; text-align: center; padding: .48rem 0; border-radius: 10px; font-size: .84rem; font-weight: 700; text-decoration: none; transition: background .15s, transform .15s; }
    .btn-act.utama { background: var(--langit-600); color: #fff; box-shadow: 0 4px 10px rgba(2, 132, 199, .3); }
    .btn-act.utama:hover { background: var(--langit-800); color: #fff; }
    .btn-act.biasa { background: var(--langit-100); color: var(--langit-600); }
    .btn-act.biasa:hover { background: var(--langit-200); color: var(--langit-800); }
    .kosong-state { text-align: center; padding: 2.8rem 1rem 2.6rem; color: var(--muted); border-top: 1px solid var(--line); }
    .kosong-state i { font-size: 2rem; color: var(--langit-400); margin-bottom: .8rem; display: block; }
    .kosong-state b { display: block; color: var(--ink); margin-bottom: .2rem; }

    @media (max-width: 991px) {
        .banner { padding: 1.8rem 1.4rem 5.6rem; }
        .banner h1 { font-size: 1.6rem; }
        .dash-inner { padding: 0 1rem; }
        .item.cols { display: none; }
        .item { grid-template-columns: 1fr auto; gap: .5rem 1rem; padding: 1rem 1.2rem; }
        .item .who { grid-column: 1; }
        .item .chip { grid-column: 2; justify-self: end; }
        .item .kat, .item .lok, .item .tgl-cell, .item .aksi { grid-column: 1 / -1; }
        .btn-act { padding: .6rem 0; }
    }
    @media (max-width: 575px) {
        .ring-wrap { display: none; }
        .stat .angka { font-size: 1.75rem; }
        .stat-ico { width: 40px; height: 40px; }
    }
</style>

<div class="dash">
    <div class="banner">
        <div class="banner-row">
            <div>
                <div class="tgl"><?= hariIni() ?></div>
                <h1><?= sapaan() ?>, admin</h1>
                <p><?= $ringkasan ?></p>
                <a href="pengaduan" class="btn-banner"><i class="fa-solid fa-inbox"></i> Lihat semua pengaduan</a>
            </div>
            <div class="ring-wrap">
                <div class="ring" style="--p: <?= $tingkatSelesai ?>;" role="img" aria-label="<?= $tingkatSelesai ?> persen pengaduan selesai">
                    <div class="ring-in"><?= $tingkatSelesai ?>%</div>
                </div>
                <div class="ring-ket"><b>Tingkat selesai</b><?= $selesai ?> dari <?= $totalAspirasi ?> pengaduan sudah beres</div>
            </div>
        </div>
        <svg class="gelombang" viewBox="0 0 1440 92" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0,48 C180,8 360,8 540,40 C720,72 900,80 1080,48 C1230,22 1350,22 1440,40 L1440,92 L0,92 Z" fill="#fff" fill-opacity=".22"/>
            <path d="M0,64 C200,28 420,34 640,60 C860,86 1060,80 1240,56 C1330,44 1390,44 1440,52 L1440,92 L0,92 Z" fill="#F0F9FF"/>
        </svg>
    </div>

    <div class="dash-inner">
        <div class="row g-3 g-lg-4 stats">
            <div class="col-6 col-lg-3">
                <div class="stat t-siswa">
                    <div class="stat-top"><div class="stat-ico"><i class="fa-solid fa-user-graduate"></i></div></div>
                    <div class="angka"><?= $totalSiswa ?></div>
                    <div class="nama">Siswa terdaftar</div>
                    <div class="meter"><span style="width: 100%; background: var(--langit-400);"></span></div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <a href="pengaduan?status=Menunggu" class="stat t-wait">
                    <div class="stat-top">
                        <div class="stat-ico"><i class="fa-solid fa-hourglass-half"></i></div>
                        <span class="stat-pct"><?= round(persen($menunggu, $totalAspirasi)) ?>%</span>
                    </div>
                    <div class="angka"><?= $menunggu ?></div>
                    <div class="nama">Menunggu</div>
                    <div class="meter"><span style="width: <?= persen($menunggu, $totalAspirasi) ?>%;"></span></div>
                </a>
            </div>
            <div class="col-6 col-lg-3">
                <a href="pengaduan?status=Diproses" class="stat t-proc">
                    <div class="stat-top">
                        <div class="stat-ico"><i class="fa-solid fa-spinner"></i></div>
                        <span class="stat-pct"><?= round(persen($diproses, $totalAspirasi)) ?>%</span>
                    </div>
                    <div class="angka"><?= $diproses ?></div>
                    <div class="nama">Diproses</div>
                    <div class="meter"><span style="width: <?= persen($diproses, $totalAspirasi) ?>%;"></span></div>
                </a>
            </div>
            <div class="col-6 col-lg-3">
                <a href="pengaduan?status=Selesai" class="stat t-done">
                    <div class="stat-top">
                        <div class="stat-ico"><i class="fa-solid fa-circle-check"></i></div>
                        <span class="stat-pct"><?= round(persen($selesai, $totalAspirasi)) ?>%</span>
                    </div>
                    <div class="angka"><?= $selesai ?></div>
                    <div class="nama">Selesai</div>
                    <div class="meter"><span style="width: <?= persen($selesai, $totalAspirasi) ?>%;"></span></div>
                </a>
            </div>
        </div>

        <div class="list-panel">
            <div class="list-head">
                <div>
                    <h2>Pengaduan terbaru</h2>
                    <small>5 pengaduan terakhir yang masuk</small>
                </div>
                <a href="pengaduan" class="link-all">Lihat semua</a>
            </div>

            <?php if (empty($recent)): ?>
                <div class="kosong-state">
                    <i class="fa-regular fa-comment-dots"></i>
                    <b>Belum ada pengaduan</b>
                    Pengaduan dari siswa akan muncul di sini.
                </div>
            <?php else: ?>
                <div class="item cols" aria-hidden="true">
                    <div>Pelapor</div><div>Kategori</div><div>Lokasi</div><div>Status</div><div>Tanggal</div><div></div>
                </div>

                <?php
                $warnaAvatar = [
                    ['#E0F2FE', '#075985'], ['#D6F3EA', '#0C7A61'], ['#FFF1CF', '#A97100'],
                    ['#E4E8FB', '#3D4FB0'], ['#DDF4F7', '#12788A'],
                ];
                foreach ($recent as $r):
                    $kelas      = $statusKelas[$r['status']] ?? 's-wait';
                    $inisial    = mb_strtoupper(mb_substr(trim($r['nama_siswa']), 0, 1));
                    $w          = $warnaAvatar[abs(crc32($r['nama_siswa'])) % count($warnaAvatar)];
                    $selesaiRow = ($r['status'] === 'Selesai');
                ?>
                    <div class="item">
                        <div class="who">
                            <div class="avatar" style="background: <?= $w[0] ?>; color: <?= $w[1] ?>;"><?= htmlspecialchars($inisial) ?></div>
                            <div style="min-width:0;">
                                <div class="nama"><?= htmlspecialchars($r['nama_siswa']) ?></div>
                                <div class="nis">NIS <?= htmlspecialchars($r['nis']) ?></div>
                            </div>
                        </div>
                        <div class="kat"><?= htmlspecialchars($r['ket_kategori']) ?></div>
                        <div class="lok"><i class="fa-solid fa-location-dot"></i><span><?= htmlspecialchars($r['lokasi']) ?></span></div>
                        <div><span class="chip <?= $kelas ?>"><?= htmlspecialchars($r['status']) ?></span></div>
                        <div class="tgl-cell"><?= tanggalIndo($r['tanggal']) ?></div>
                        <div class="aksi">
                            <a href="detail?id=<?= (int) $r['id_aspirasi'] ?>" class="btn-act <?= $selesaiRow ? 'biasa' : 'utama' ?>">
                                <?= $selesaiRow ? 'Lihat' : 'Kelola' ?>
                            </a>
                        </div>
                    </div>
                <?php endforeach; ?>
            <?php endif; ?>
        </div>
    </div>
</div>

<script>
(function () {
    var dash = document.querySelector('.dash');
    var banner = dash && dash.querySelector('.banner');
    if (!dash || !banner || !dash.parentElement) return;

    var cs = getComputedStyle(dash.parentElement);
    dash.style.marginLeft   = -(parseFloat(cs.paddingLeft)   || 0) + 'px';
    dash.style.marginRight  = -(parseFloat(cs.paddingRight)  || 0) + 'px';
    dash.style.marginBottom = -(parseFloat(cs.paddingBottom) || 0) + 'px';

    var latar = document.createElement('div');
    latar.className = 'dash-latar';
    document.body.appendChild(latar);

    document.documentElement.style.background = '#F0F9FF';
    document.body.style.background = 'transparent';
    for (var n = dash.parentElement; n && n !== document.body; n = n.parentElement) {
        n.style.backgroundColor = 'transparent';
    }
    dash.classList.add('ada-latar');

    function ukur() {
        var r = banner.getBoundingClientRect();
        latar.style.height = (r.bottom + window.pageYOffset) + 'px';
    }
    ukur();
    window.addEventListener('resize', ukur);
    window.addEventListener('load', ukur);
    if (window.ResizeObserver) new ResizeObserver(ukur).observe(banner);
})();
</script>

<?php include 'footer.php'; ?>
