<?php
require_once __DIR__ . '/config.php';
$db = getAdminDb();

$msg = '';
$error = '';

// Handle Add / Edit Student
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $action = $_POST['action'] ?? '';
    $nis = trim($_POST['nis'] ?? '');

    if ($action === 'reset_device') {
        $alasan = trim($_POST['alasan'] ?? '');
        $adminId = $_SESSION['admin_id'] ?? null;
        if (empty($nis)) {
            $error = "NIS siswa tidak valid.";
        } elseif (empty($alasan)) {
            $error = "Alasan reset ikatan perangkat wajib diisi!";
        } else {
            try {
                $db->beginTransaction();
                $sStmt = $db->prepare("SELECT device_hash FROM siswa WHERE nis = ?");
                $sStmt->execute([$nis]);
                $oldHash = $sStmt->fetchColumn();

                $stmt = $db->prepare("UPDATE siswa SET device_hash = NULL, device_bound_at = NULL WHERE nis = ?");
                $stmt->execute([$nis]);

                $log = $db->prepare("INSERT INTO device_history_log (nis, id_admin, aksi, old_device_hash, alasan) VALUES (?, ?, 'RESET_DEVICE', ?, ?)");
                $log->execute([$nis, $adminId, $oldHash, $alasan]);

                $db->commit();
                $msg = "Ikatan perangkat untuk siswa (NIS: $nis) berhasil direset!";
            } catch (Exception $e) {
                if ($db->inTransaction()) $db->rollBack();
                $error = "Gagal mereset ikatan perangkat: " . $e->getMessage();
            }
        }
    } else {
        $nama = trim($_POST['nama_siswa'] ?? '');
        $kelas = trim($_POST['kelas'] ?? '');
        $password = $_POST['password'] ?? '';
        $aktif = isset($_POST['aktif']) ? 1 : 0;

        if (empty($nis) || empty($nama) || empty($kelas)) {
            $error = "NIS, Nama, dan Kelas wajib diisi!";
        } else {
            if ($action === 'add') {
                if (empty($password)) {
                    $error = "Password wajib diisi untuk akun baru!";
                } else {
                    try {
                        $hashed = password_hash($password, PASSWORD_DEFAULT);
                        $stmt = $db->prepare("INSERT INTO siswa (nis, nama_siswa, kelas, password, aktif) VALUES (?, ?, ?, ?, ?)");
                        $stmt->execute([$nis, $nama, $kelas, $hashed, $aktif]);
                        $msg = "Akun siswa berhasil ditambahkan!";
                    } catch (PDOException $e) {
                        $error = "Gagal menambah siswa. NIS mungkin sudah terdaftar.";
                    }
                }
            } elseif ($action === 'edit') {
                try {
                    if (!empty($password)) {
                        $hashed = password_hash($password, PASSWORD_DEFAULT);
                        $stmt = $db->prepare("UPDATE siswa SET nama_siswa = ?, kelas = ?, password = ?, aktif = ? WHERE nis = ?");
                        $stmt->execute([$nama, $kelas, $hashed, $aktif, $nis]);
                    } else {
                        $stmt = $db->prepare("UPDATE siswa SET nama_siswa = ?, kelas = ?, aktif = ? WHERE nis = ?");
                        $stmt->execute([$nama, $kelas, $aktif, $nis]);
                    }
                    $msg = "Data siswa berhasil diperbarui!";
                } catch (PDOException $e) {
                    $error = "Gagal memperbarui data siswa.";
                }
            }
        }
    }
}

// Handle Delete
if (isset($_GET['delete'])) {
    $delNis = $_GET['delete'];
    $cek = $db->prepare("SELECT COUNT(*) FROM aspirasi WHERE nis = ?");
    $cek->execute([$delNis]);
    if ($cek->fetchColumn() > 0) {
        $error = "Akun siswa ini tidak dapat dihapus karena masih memiliki data pengaduan.";
    } else {
        try {
            $stmt = $db->prepare("DELETE FROM siswa WHERE nis = ?");
            $stmt->execute([$delNis]);
            $msg = "Akun siswa berhasil dihapus!";
        } catch (PDOException $e) {
            $error = "Gagal menghapus siswa.";
        }
    }
}

$search = trim($_GET['search'] ?? '');
$query = "SELECT s.*, COUNT(a.id_aspirasi) AS total_pengaduan
          FROM siswa s
          LEFT JOIN aspirasi a ON s.nis = a.nis";
$params = [];
if (!empty($search)) {
    $query .= " WHERE s.nis LIKE ? OR s.nama_siswa LIKE ? OR s.kelas LIKE ?";
    $params = ["%$search%", "%$search%", "%$search%"];
}
$query .= " GROUP BY s.nis ORDER BY s.nama_siswa ASC";
$stmt = $db->prepare($query);
$stmt->execute($params);
$students = $stmt->fetchAll();

/* Ringkasan untuk banner */
$ringkas = $db->query("SELECT COUNT(*) AS total, COALESCE(SUM(aktif = 1), 0) AS aktif FROM siswa")->fetch();
$totalSiswa = (int) $ringkas['total'];
$totalAktif = (int) $ringkas['aktif'];
$totalNonaktif = $totalSiswa - $totalAktif;

$warnaAvatar = [
    ['#E0F2FE', '#075985'], ['#D6F3EA', '#0C7A61'], ['#FFF1CF', '#A97100'],
    ['#E4E8FB', '#3D4FB0'], ['#DDF4F7', '#12788A'],
];

include 'header.php';
?>

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">

<style>
    .dash, .app-modal {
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
        --done: #12997A;  --done-bg: #D6F3EA;
        font-family: 'Plus Jakarta Sans', system-ui, sans-serif;
        color: var(--ink);
    }
    .dash {
        background: var(--bg);
        overflow: hidden;
        margin-top: .75rem;
        padding-bottom: 1.75rem;
    }
    .dash * { font-variant-numeric: tabular-nums; }
    .dash-inner { padding: 0 1.75rem; }

    /* Latar biru yang naik sampai atas halaman (dipasang lewat skrip di bawah) */
    .dash-latar {
        position: absolute; top: 0; left: 0; right: 0; z-index: -1; pointer-events: none;
        background:
            radial-gradient(900px 320px at 85% 0%, rgba(186,230,253,.55), transparent 70%),
            linear-gradient(160deg, #075985 0%, #0284C7 55%, #38BDF8 100%);
    }
    .dash.ada-latar { background: transparent; }
    .dash.ada-latar .banner { background: none; }

    /* ---------- Banner ---------- */
    .banner {
        position: relative;
        padding: 2rem 2rem 6rem;
        color: #fff;
        background:
            radial-gradient(900px 320px at 85% -20%, rgba(186,230,253,.55), transparent 70%),
            linear-gradient(160deg, var(--langit-800) 0%, var(--langit-600) 55%, var(--langit-400) 100%);
    }
    .banner-body { position: relative; z-index: 2; display: flex; justify-content: space-between; align-items: flex-end; gap: 1.5rem; flex-wrap: wrap; }
    .banner h1 { font-size: 1.9rem; font-weight: 800; letter-spacing: -.025em; margin: 0 0 .35rem; }
    .banner p { margin: 0 0 1.4rem; color: #E0F2FE; font-size: 1rem; max-width: 560px; }

    .pills { display: flex; gap: .5rem; flex-wrap: wrap; }
    .pill { display: inline-flex; align-items: center; gap: .55rem; padding: .45rem .5rem .45rem 1rem; border-radius: 99px; font-size: .88rem; font-weight: 600; color: #fff; background: rgba(255,255,255,.14); }
    .pill .n { min-width: 26px; text-align: center; padding: .12rem .5rem; border-radius: 99px; font-size: .78rem; font-weight: 700; background: rgba(255,255,255,.2); }

    .btn-banner {
        display: inline-flex; align-items: center; gap: .55rem; border: 0;
        background: #fff; color: var(--langit-800); font-weight: 700; font-size: .92rem;
        padding: .75rem 1.3rem; border-radius: 12px;
        box-shadow: 0 6px 18px rgba(7, 89, 133, .28);
        transition: transform .15s, box-shadow .15s;
    }
    .btn-banner:hover { transform: translateY(-1px); box-shadow: 0 10px 22px rgba(7, 89, 133, .32); }
    .btn-banner:focus-visible { outline: 3px solid var(--langit-200); outline-offset: 3px; }

    .gelombang { position: absolute; left: 0; right: 0; bottom: -1px; width: 100%; height: 92px; display: block; z-index: 1; }

    /* ---------- Kartu cari ---------- */
    .filter-card {
        position: relative; z-index: 3; margin-top: -3.2rem;
        background: #fff; border-radius: 20px; padding: 1.15rem 1.4rem;
        box-shadow: 0 10px 28px rgba(3, 105, 161, .12);
    }
    .dash .form-control, .app-modal .form-control {
        border: 1px solid var(--line); border-radius: 12px; padding: .65rem .9rem;
        font-size: .92rem; color: var(--ink); background-color: #F7FCFF; box-shadow: none;
    }
    .dash .form-control::placeholder, .app-modal .form-control::placeholder { color: #93AEC0; }
    .dash .form-control:focus, .app-modal .form-control:focus {
        background-color: #fff; border-color: var(--langit-400);
        box-shadow: 0 0 0 4px rgba(56, 189, 248, .2);
    }
    .cari { position: relative; flex: 1; }
    .cari i { position: absolute; left: .95rem; top: 50%; transform: translateY(-50%); color: var(--langit-400); font-size: .9rem; pointer-events: none; }
    .cari .form-control { padding-left: 2.5rem; }

    .btn-terapkan {
        border: 0; border-radius: 12px; padding: .66rem 1.5rem; font-size: .92rem; font-weight: 700;
        color: #fff; background: var(--langit-600); box-shadow: 0 4px 12px rgba(2, 132, 199, .32);
        transition: background .15s;
    }
    .btn-terapkan:hover { background: var(--langit-800); }
    .btn-terapkan:focus-visible, .btn-reset:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }
    .btn-reset { padding: 0 1rem; display: grid; place-items: center; border-radius: 12px; text-decoration: none; font-size: .88rem; font-weight: 700; color: var(--langit-600); background: var(--langit-100); transition: background .15s; }
    .btn-reset:hover { background: var(--langit-200); color: var(--langit-800); }

    /* ---------- Notifikasi ---------- */
    .dash .notif { margin: 1.25rem 0 0; border: 0; border-radius: 14px; padding: .85rem 1.1rem; font-size: .92rem; font-weight: 600; display: flex; align-items: center; gap: .7rem; }
    .dash .notif i.ikon { font-size: 1.05rem; }
    .dash .notif.ok { background: var(--done-bg); color: #0C7A61; }
    .dash .notif.gagal { background: #FDE4E4; color: #A12626; }
    .dash .notif .btn-close { margin-left: auto; position: static; padding: .5rem; font-size: .7rem; }

    /* ---------- Daftar ---------- */
    .list-panel { margin-top: 1.5rem; background: #fff; border-radius: 20px; box-shadow: 0 8px 24px rgba(3, 105, 161, .08); overflow: hidden; }
    .list-head { display: flex; justify-content: space-between; align-items: center; gap: 1rem; padding: 1.3rem 1.5rem 1rem; }
    .list-head h2 { font-size: 1.12rem; font-weight: 800; margin: 0; letter-spacing: -.01em; }
    .list-head small { color: var(--muted); font-size: .84rem; }

    .item { display: grid; grid-template-columns: minmax(220px, 1.6fr) 1fr 110px 280px; align-items: center; gap: 1rem; padding: .9rem 1.5rem; border-top: 1px solid var(--line); transition: background .15s; }
    .item:not(.cols):hover { background: #F5FBFF; }
    .item.cols { background: var(--langit-100); border-top: 0; padding-top: .65rem; padding-bottom: .65rem; font-size: .8rem; color: var(--langit-800); font-weight: 700; }

    .who { display: flex; align-items: center; gap: .8rem; min-width: 0; }
    .avatar { width: 40px; height: 40px; border-radius: 50%; display: grid; place-items: center; font-weight: 800; font-size: .95rem; flex: none; }
    .who .nama { font-weight: 700; font-size: .94rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .who .nis { font-size: .8rem; color: var(--muted); }
    .kelas { display: inline-block; font-size: .84rem; font-weight: 600; color: var(--langit-800); background: var(--langit-100); padding: .28rem .7rem; border-radius: 8px; width: fit-content; }

    .chip { display: inline-flex; align-items: center; gap: .4rem; padding: .3rem .75rem; border-radius: 99px; font-size: .8rem; font-weight: 700; width: fit-content; }
    .chip::before { content: ''; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
    .s-on  { color: #0C7A61; background: var(--done-bg); }
    .s-off { color: #5E6E7A; background: #E8EEF2; }

    /* Tombol aksi: sama dengan tombol Kelola/Lihat di dashboard */
    .aksi { display: flex; gap: .45rem; }
    .btn-act { flex: 1; display: inline-block; text-align: center; padding: .48rem 0; border: 0; border-radius: 10px; font: inherit; font-size: .84rem; font-weight: 700; text-decoration: none; white-space: nowrap; cursor: pointer; transition: background .15s; }
    .btn-act.utama { background: var(--langit-600); color: #fff; box-shadow: 0 4px 10px rgba(2, 132, 199, .3); }
    .btn-act.utama:hover { background: var(--langit-800); color: #fff; }
    .btn-act.biasa { background: var(--langit-100); color: var(--langit-600); }
    .btn-act.biasa:hover { background: var(--langit-200); color: var(--langit-800); }
    .btn-act.hapus { background: #FDECEC; color: #C0392B; }
    .btn-act.hapus:hover { background: #F9D5D5; color: #A12626; }
    .btn-act.mati { background: #EEF2F5; color: #9AAAB6; cursor: not-allowed; }
    .btn-act:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }

    .kosong-state { text-align: center; padding: 3rem 1rem 2.8rem; color: var(--muted); border-top: 1px solid var(--line); }
    .kosong-state i { font-size: 2rem; color: var(--langit-400); margin-bottom: .8rem; display: block; }
    .kosong-state b { display: block; color: var(--ink); margin-bottom: .2rem; }

    /* ---------- Modal (tambah/edit dan reset HP) ---------- */
    .app-modal .modal-content { border: 0; border-radius: 22px; box-shadow: 0 24px 60px rgba(7, 89, 133, .28); }
    .app-modal .modal-header { border: 0; padding: 1.5rem 1.6rem .4rem; }
    .app-modal .modal-title { font-weight: 800; letter-spacing: -.01em; font-size: 1.25rem; }
    .app-modal .modal-body { padding: .8rem 1.6rem .4rem; }
    .app-modal .modal-footer { border: 0; padding: .8rem 1.6rem 1.5rem; gap: .5rem; }
    .app-modal .teks { color: var(--muted); font-size: .9rem; line-height: 1.6; margin-bottom: 1rem; }
    .app-modal label.lbl, .app-modal .lbl { display: block; font-size: .82rem; font-weight: 600; color: var(--muted); margin-bottom: .35rem; }
    .app-modal label.lbl small { font-weight: 500; }
    .app-modal .form-control[readonly] { background-color: #EAF3F9; color: #5B7B91; }
    .app-modal .form-check-input:checked { background-color: var(--langit-600); border-color: var(--langit-600); }
    .app-modal .form-check-input:focus { box-shadow: 0 0 0 4px rgba(56, 189, 248, .25); border-color: var(--langit-400); }
    .app-modal .hash-box { display: block; padding: .6rem .8rem; border-radius: 12px; background: #F4F9FC; border: 1px solid var(--line); color: var(--muted); font-family: ui-monospace, SFMono-Regular, Menlo, monospace; font-size: .8rem; word-break: break-all; }
    .app-modal .btn-batal { border: 0; border-radius: 12px; padding: .65rem 1.4rem; font-weight: 700; font-size: .92rem; background: var(--langit-100); color: var(--langit-600); }
    .app-modal .btn-batal:hover { background: var(--langit-200); }
    .app-modal .btn-simpan { border: 0; border-radius: 12px; padding: .65rem 1.6rem; font-weight: 700; font-size: .92rem; color: #fff; background: var(--langit-600); box-shadow: 0 4px 12px rgba(2, 132, 199, .32); }
    .app-modal .btn-simpan:hover { background: var(--langit-800); }

    /* ---------- Responsif ---------- */
    @media (max-width: 1199px) {
        .item { grid-template-columns: minmax(200px, 1.4fr) 1fr 100px 250px; }
    }
    @media (max-width: 991px) {
        .banner { padding: 1.7rem 1.4rem 5.4rem; }
        .banner h1 { font-size: 1.55rem; }
        .dash-inner { padding: 0 1rem; }
        .item.cols { display: none; }
        .item { grid-template-columns: 1fr auto; gap: .55rem 1rem; padding: 1rem 1.2rem; }
        .item .who { grid-column: 1; }
        .item .st { grid-column: 2; justify-self: end; }
        .item .kelas-wrap, .item .aksi { grid-column: 1 / -1; }
        .btn-act { padding: .6rem 0; }
    }
    @media (max-width: 575px) {
        .banner-body > div:last-child { width: 100%; }
        .btn-banner { width: 100%; justify-content: center; }
        .filter-card form { flex-wrap: wrap; }
        .aksi { flex-wrap: wrap; }
        .aksi .btn-act { flex: 1 1 30%; }
    }
    @media (prefers-reduced-motion: reduce) {
        .btn-banner, .btn-act, .btn-terapkan, .btn-reset, .item { transition: none; }
        .btn-banner:hover { transform: none; }
    }
</style>

<div class="dash">

    <!-- Banner -->
    <div class="banner">
        <div class="banner-body">
            <div>
                <h1>Akun siswa</h1>
                <p>Tambah, ubah, atau nonaktifkan akun siswa yang bisa mengirim pengaduan.</p>
                <div class="pills">
                    <span class="pill">Total siswa <span class="n"><?= $totalSiswa ?></span></span>
                    <span class="pill">Aktif <span class="n"><?= $totalAktif ?></span></span>
                    <span class="pill">Nonaktif <span class="n"><?= $totalNonaktif ?></span></span>
                </div>
            </div>
            <div>
                <button type="button" class="btn-banner" data-bs-toggle="modal" data-bs-target="#studentModal" onclick="prepareAdd()">
                    <i class="fa-solid fa-user-plus"></i> Tambah siswa
                </button>
            </div>
        </div>

        <svg class="gelombang" viewBox="0 0 1440 92" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0,48 C180,8 360,8 540,40 C720,72 900,80 1080,48 C1230,22 1350,22 1440,40 L1440,92 L0,92 Z" fill="#fff" fill-opacity=".22"/>
            <path d="M0,64 C200,28 420,34 640,60 C860,86 1060,80 1240,56 C1330,44 1390,44 1440,52 L1440,92 L0,92 Z" fill="#F0F9FF"/>
        </svg>
    </div>

    <div class="dash-inner">

        <!-- Cari -->
        <div class="filter-card">
            <form method="GET" class="d-flex gap-2 align-items-stretch">
                <div class="cari">
                    <i class="fa-solid fa-magnifying-glass"></i>
                    <input type="text" name="search" class="form-control" placeholder="Cari berdasarkan NIS, nama, atau kelas" aria-label="Cari siswa" value="<?= htmlspecialchars($search) ?>">
                </div>
                <button type="submit" class="btn-terapkan">Cari</button>
                <?php if ($search !== ''): ?>
                    <a href="siswa" class="btn-reset">Hapus</a>
                <?php endif; ?>
            </form>
        </div>

        <!-- Notifikasi -->
        <?php if (!empty($msg)): ?>
            <div class="alert notif ok alert-dismissible fade show" role="alert">
                <i class="fa-solid fa-circle-check ikon"></i> <?= htmlspecialchars($msg) ?>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Tutup"></button>
            </div>
        <?php endif; ?>
        <?php if (!empty($error)): ?>
            <div class="alert notif gagal alert-dismissible fade show" role="alert">
                <i class="fa-solid fa-triangle-exclamation ikon"></i> <?= htmlspecialchars($error) ?>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Tutup"></button>
            </div>
        <?php endif; ?>

        <!-- Daftar siswa -->
        <div class="list-panel" style="margin-top: <?= (!empty($msg) || !empty($error)) ? '1rem' : '1.5rem' ?>;">
            <div class="list-head">
                <div>
                    <h2>Daftar siswa</h2>
                    <small><?= count($students) ?> siswa <?= $search !== '' ? 'sesuai pencarian' : 'terdaftar' ?></small>
                </div>
            </div>

            <?php if (empty($students)): ?>
                <div class="kosong-state">
                    <i class="fa-regular fa-user"></i>
                    <b>Tidak ada data siswa</b>
                    <?= $search !== '' ? 'Coba kata kunci lain.' : 'Klik "Tambah siswa" untuk membuat akun pertama.' ?>
                </div>
            <?php else: ?>
                <div class="item cols" aria-hidden="true">
                    <div>Siswa</div><div>Kelas</div><div>Status</div><div></div>
                </div>

                <?php
                foreach ($students as $s):
                    $inisial  = mb_strtoupper(mb_substr(trim($s['nama_siswa']), 0, 1));
                    $w        = $warnaAvatar[abs(crc32($s['nama_siswa'])) % count($warnaAvatar)];
                    $aktifRow = ((int) $s['aktif'] === 1);
                    $jmlAduan = (int) ($s['total_pengaduan'] ?? 0);
                    $resetId  = 'resetDevModal' . preg_replace('/[^A-Za-z0-9_-]/', '', (string) $s['nis']);
                ?>
                    <div class="item">
                        <div class="who">
                            <div class="avatar" style="background: <?= $w[0] ?>; color: <?= $w[1] ?>;"><?= htmlspecialchars($inisial) ?></div>
                            <div style="min-width:0;">
                                <div class="nama"><?= htmlspecialchars($s['nama_siswa']) ?></div>
                                <div class="nis">NIS <?= htmlspecialchars($s['nis']) ?></div>
                            </div>
                        </div>
                        <div class="kelas-wrap"><span class="kelas"><?= htmlspecialchars($s['kelas']) ?></span></div>
                        <div class="st"><span class="chip <?= $aktifRow ? 's-on' : 's-off' ?>"><?= $aktifRow ? 'Aktif' : 'Nonaktif' ?></span></div>
                        <div class="aksi">
                            <button type="button" class="btn-act utama" data-bs-toggle="modal" data-bs-target="#studentModal"
                                    data-nis="<?= htmlspecialchars($s['nis']) ?>"
                                    data-nama="<?= htmlspecialchars($s['nama_siswa']) ?>"
                                    data-kelas="<?= htmlspecialchars($s['kelas']) ?>"
                                    data-aktif="<?= $aktifRow ? 1 : 0 ?>"
                                    onclick="prepareEdit(this)">Edit</button>
                            <button type="button" class="btn-act biasa" data-bs-toggle="modal" data-bs-target="#<?= $resetId ?>" title="Reset ikatan HP siswa">Reset HP</button>
                            <?php if ($jmlAduan > 0): ?>
                                <span class="btn-act mati" title="Tidak dapat dihapus karena siswa ini masih memiliki <?= $jmlAduan ?> pengaduan" aria-disabled="true">Hapus</span>
                            <?php else: ?>
                                <a href="siswa?delete=<?= urlencode($s['nis']) ?>" class="btn-act hapus"
                                   data-nama="<?= htmlspecialchars($s['nama_siswa']) ?>"
                                   onclick="return confirm('Yakin ingin menghapus akun ' + this.dataset.nama + '?')">Hapus</a>
                            <?php endif; ?>
                        </div>
                    </div>
                <?php endforeach; ?>
            <?php endif; ?>
        </div>

    </div>
</div>

<!-- Modal Reset HP (satu per siswa, di luar daftar supaya tidak terpotong) -->
<?php foreach ($students as $s):
    $resetId = 'resetDevModal' . preg_replace('/[^A-Za-z0-9_-]/', '', (string) $s['nis']);
?>
    <div class="modal fade app-modal text-start" id="<?= $resetId ?>" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <form method="POST">
                    <input type="hidden" name="action" value="reset_device">
                    <input type="hidden" name="nis" value="<?= htmlspecialchars($s['nis']) ?>">
                    <div class="modal-header">
                        <h5 class="modal-title">Reset ikatan perangkat</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Tutup"></button>
                    </div>
                    <div class="modal-body">
                        <p class="teks">Pakai ini jika siswa mengganti HP atau perangkatnya rusak. Masukkan alasan reset untuk <b><?= htmlspecialchars($s['nama_siswa']) ?></b> (NIS: <?= htmlspecialchars($s['nis']) ?>).</p>
                        <div class="mb-3">
                            <span class="lbl">Perangkat terikat saat ini</span>
                            <code class="hash-box"><?= htmlspecialchars($s['device_hash'] ?? 'Belum ada perangkat terikat') ?></code>
                        </div>
                        <div class="mb-3">
                            <label class="lbl" for="alasan<?= htmlspecialchars($resetId) ?>">Alasan reset</label>
                            <textarea name="alasan" id="alasan<?= htmlspecialchars($resetId) ?>" class="form-control" rows="3" placeholder="Contoh: Siswa mengganti HP baru / HP lama hilang" required></textarea>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn-batal" data-bs-dismiss="modal">Batal</button>
                        <button type="submit" class="btn-simpan">Reset perangkat</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
<?php endforeach; ?>

<!-- Modal Tambah / Edit Siswa -->
<div class="modal fade app-modal" id="studentModal" tabindex="-1" aria-labelledby="modalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <form method="POST">
                <div class="modal-header">
                    <h5 class="modal-title" id="modalTitle">Tambah siswa</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Tutup"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="action" id="formAction" value="add">
                    <div class="mb-3">
                        <label class="lbl" for="inputNis">NIS</label>
                        <input type="text" name="nis" id="inputNis" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="lbl" for="inputNama">Nama siswa</label>
                        <input type="text" name="nama_siswa" id="inputNama" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="lbl" for="inputKelas">Kelas</label>
                        <input type="text" name="kelas" id="inputKelas" class="form-control" required placeholder="Contoh: XII PPLG 1">
                    </div>
                    <div class="mb-3">
                        <label class="lbl" for="inputPassword">Password <small id="passHint"></small></label>
                        <input type="password" name="password" id="inputPassword" class="form-control" autocomplete="new-password">
                    </div>
                    <div class="form-check form-switch mb-2">
                        <input class="form-check-input" type="checkbox" name="aktif" id="inputAktif" value="1" checked>
                        <label class="form-check-label" for="inputAktif" style="font-weight:600; font-size:.9rem;">Akun aktif</label>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn-batal" data-bs-dismiss="modal">Batal</button>
                    <button type="submit" class="btn-simpan">Simpan</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function prepareAdd() {
    document.getElementById('modalTitle').innerText = 'Tambah siswa';
    document.getElementById('formAction').value = 'add';
    document.getElementById('inputNis').value = '';
    document.getElementById('inputNis').readOnly = false;
    document.getElementById('inputNama').value = '';
    document.getElementById('inputKelas').value = '';
    document.getElementById('inputAktif').checked = true;
    var pw = document.getElementById('inputPassword');
    pw.value = '';
    pw.required = true;
    pw.placeholder = 'Wajib diisi untuk akun baru';
    document.getElementById('passHint').innerText = '';
}

function prepareEdit(btn) {
    document.getElementById('modalTitle').innerText = 'Edit siswa';
    document.getElementById('formAction').value = 'edit';
    document.getElementById('inputNis').value = btn.dataset.nis;
    document.getElementById('inputNis').readOnly = true;
    document.getElementById('inputNama').value = btn.dataset.nama;
    document.getElementById('inputKelas').value = btn.dataset.kelas;
    document.getElementById('inputAktif').checked = (btn.dataset.aktif === '1');
    var pw = document.getElementById('inputPassword');
    pw.value = '';
    pw.required = false;
    pw.placeholder = 'Kosongkan jika tidak diubah';
    document.getElementById('passHint').innerText = '(opsional)';
}
</script>

<script>
(function () {
    var dash = document.querySelector('.dash');
    var banner = dash && dash.querySelector('.banner');
    if (!dash || !banner || !dash.parentElement) return;

    /* 1. Lebarkan sampai tepi kiri-kanan area konten */
    var cs = getComputedStyle(dash.parentElement);
    dash.style.marginLeft   = -(parseFloat(cs.paddingLeft)   || 0) + 'px';
    dash.style.marginRight  = -(parseFloat(cs.paddingRight)  || 0) + 'px';
    dash.style.marginBottom = -(parseFloat(cs.paddingBottom) || 0) + 'px';

    /* 2. Latar biru dari paling atas halaman, di belakang kartu header */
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
