<?php
require_once __DIR__ . '/config.php';
$db = getAdminDb();

$status     = $_GET['status'] ?? '';
$kategori   = $_GET['kategori'] ?? '';
$tglMulai   = $_GET['tanggal_mulai'] ?? '';
$tglSelesai = $_GET['tanggal_selesai'] ?? '';
$search     = trim($_GET['search'] ?? '');

$query = "SELECT a.*, s.nama_siswa, s.kelas, k.ket_kategori
          FROM aspirasi a
          JOIN siswa s ON a.nis = s.nis
          JOIN kategori k ON a.id_kategori = k.id_kategori
          WHERE 1=1";
$params = [];

if (!empty($status)) {
    $query .= " AND a.status = ?";
    $params[] = $status;
}
if (!empty($kategori)) {
    $query .= " AND a.id_kategori = ?";
    $params[] = $kategori;
}
if (!empty($tglMulai) && !empty($tglSelesai)) {
    $query .= " AND DATE(a.tanggal) BETWEEN ? AND ?";
    $params[] = $tglMulai;
    $params[] = $tglSelesai;
} elseif (!empty($tglMulai)) {
    $query .= " AND DATE(a.tanggal) >= ?";
    $params[] = $tglMulai;
} elseif (!empty($tglSelesai)) {
    $query .= " AND DATE(a.tanggal) <= ?";
    $params[] = $tglSelesai;
}
if (!empty($search)) {
    $query .= " AND (s.nama_siswa LIKE ? OR s.nis LIKE ? OR a.lokasi LIKE ? OR a.keterangan LIKE ?)";
    $params[] = "%$search%";
    $params[] = "%$search%";
    $params[] = "%$search%";
    $params[] = "%$search%";
}

$query .= " ORDER BY a.tanggal DESC";
$stmt = $db->prepare($query);
$stmt->execute($params);
$list = $stmt->fetchAll();

$categories = $db->query("SELECT * FROM kategori ORDER BY ket_kategori ASC")->fetchAll();

/* Jumlah per status untuk tab di banner */
$hitung = ['Menunggu' => 0, 'Diproses' => 0, 'Selesai' => 0];
foreach ($db->query("SELECT status, COUNT(*) AS c FROM aspirasi GROUP BY status")->fetchAll() as $row) {
    if (isset($hitung[$row['status']])) $hitung[$row['status']] = (int) $row['c'];
}
$hitungSemua = array_sum($hitung);

/* ---------- Helper tampilan ---------- */
function tanggalIndo($tgl) {
    $ts = strtotime($tgl);
    if (!$ts) return $tgl;
    $bulan = ['', 'Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
    return date('j', $ts) . ' ' . $bulan[(int)date('n', $ts)] . ' ' . date('Y', $ts);
}

function urlStatus($st) {
    $q = $_GET;
    if ($st === '') unset($q['status']); else $q['status'] = $st;
    return 'pengaduan' . ($q ? '?' . http_build_query($q) : '');
}

$statusKelas = ['Menunggu' => 's-wait', 'Diproses' => 's-proc', 'Selesai' => 's-done'];
$tabs = [
    ''         => ['Semua',    $hitungSemua],
    'Menunggu' => ['Menunggu', $hitung['Menunggu']],
    'Diproses' => ['Diproses', $hitung['Diproses']],
    'Selesai'  => ['Selesai',  $hitung['Selesai']],
];
$adaFilter = ($status !== '' || $kategori !== '' || $tglMulai !== '' || $tglSelesai !== '' || $search !== '');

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

    /* Latar biru yang naik sampai atas halaman */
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
    .banner-body { position: relative; z-index: 2; }
    .banner h1 { font-size: 1.9rem; font-weight: 800; letter-spacing: -.025em; margin: 0 0 .35rem; }
    .banner p { margin: 0 0 1.4rem; color: #E0F2FE; font-size: 1rem; max-width: 560px; }

    .tabs { display: flex; gap: .5rem; flex-wrap: wrap; }
    .tab {
        display: inline-flex; align-items: center; gap: .55rem;
        padding: .5rem .55rem .5rem 1rem; border-radius: 99px;
        font-size: .88rem; font-weight: 600; text-decoration: none;
        color: #fff; background: rgba(255,255,255,.14);
        transition: background .15s;
    }
    .tab:hover { background: rgba(255,255,255,.26); color: #fff; }
    .tab:focus-visible { outline: 3px solid var(--langit-200); outline-offset: 2px; }
    .tab .n { min-width: 26px; text-align: center; padding: .12rem .5rem; border-radius: 99px; font-size: .78rem; font-weight: 700; background: rgba(255,255,255,.2); }
    .tab.aktif { background: #fff; color: var(--langit-800); box-shadow: 0 6px 16px rgba(7, 89, 133, .28); }
    .tab.aktif .n { background: var(--langit-100); color: var(--langit-800); }

    .gelombang { position: absolute; left: 0; right: 0; bottom: -1px; width: 100%; height: 92px; display: block; z-index: 1; }

    /* ---------- Kartu filter ---------- */
    .filter-card {
        position: relative; z-index: 3; margin-top: -3.2rem;
        background: #fff; border-radius: 20px; padding: 1.3rem 1.5rem 1.4rem;
        box-shadow: 0 10px 28px rgba(3, 105, 161, .12);
    }
    .filter-card label { display: block; font-size: .8rem; font-weight: 600; color: var(--muted); margin-bottom: .35rem; }
    .dash .form-control, .dash .form-select {
        border: 1px solid var(--line); border-radius: 12px; padding: .62rem .9rem;
        font-size: .92rem; color: var(--ink); background-color: #F7FCFF; box-shadow: none;
    }
    .dash .form-control::placeholder { color: #93AEC0; }
    .dash .form-control:focus, .dash .form-select:focus {
        background-color: #fff; border-color: var(--langit-400);
        box-shadow: 0 0 0 4px rgba(56, 189, 248, .2);
    }
    .cari { position: relative; }
    .cari i { position: absolute; left: .95rem; top: 50%; transform: translateY(-50%); color: var(--langit-400); font-size: .9rem; pointer-events: none; }
    .cari .form-control { padding-left: 2.5rem; }

    .btn-terapkan {
        flex: 1; border: 0; border-radius: 12px; padding: .66rem 1rem; font-size: .92rem; font-weight: 700;
        color: #fff; background: var(--langit-600); box-shadow: 0 4px 12px rgba(2, 132, 199, .32);
        transition: background .15s;
    }
    .btn-terapkan:hover { background: var(--langit-800); }
    .btn-terapkan:focus-visible, .btn-reset:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }
    .btn-reset {
        width: 44px; display: grid; place-items: center; border-radius: 12px; text-decoration: none;
        color: var(--langit-600); background: var(--langit-100); transition: background .15s;
    }
    .btn-reset:hover { background: var(--langit-200); color: var(--langit-800); }

    /* ---------- Daftar ---------- */
    .list-panel { margin-top: 1.5rem; background: #fff; border-radius: 20px; box-shadow: 0 8px 24px rgba(3, 105, 161, .08); overflow: hidden; }
    .list-head { display: flex; justify-content: space-between; align-items: center; gap: 1rem; padding: 1.3rem 1.5rem 1rem; }
    .list-head h2 { font-size: 1.12rem; font-weight: 800; margin: 0; letter-spacing: -.01em; }
    .list-head small { color: var(--muted); font-size: .84rem; }
    .hapus-filter { font-size: .84rem; font-weight: 700; color: var(--langit-600); text-decoration: none; background: var(--langit-100); padding: .5rem 1rem; border-radius: 10px; white-space: nowrap; transition: background .15s; }
    .hapus-filter:hover { background: var(--langit-200); color: var(--langit-800); }

    .item { display: grid; grid-template-columns: minmax(190px, 1.3fr) 1.2fr 1.4fr 118px 104px 88px; align-items: center; gap: 1rem; padding: .9rem 1.5rem; border-top: 1px solid var(--line); transition: background .15s; }
    .item:not(.cols):hover { background: #F5FBFF; }
    .item.cols { background: var(--langit-100); border-top: 0; padding-top: .65rem; padding-bottom: .65rem; font-size: .8rem; color: var(--langit-800); font-weight: 700; }

    .who { display: flex; align-items: center; gap: .8rem; min-width: 0; }
    .avatar { width: 40px; height: 40px; border-radius: 50%; display: grid; place-items: center; font-weight: 800; font-size: .95rem; flex: none; }
    .who .nama { font-weight: 700; font-size: .94rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .who .nis { font-size: .8rem; color: var(--muted); }
    .kat { font-size: .88rem; font-weight: 600; color: var(--langit-800); margin-bottom: .15rem; }
    .lok { font-size: .84rem; color: var(--muted); display: flex; align-items: center; gap: .45rem; min-width: 0; }
    .lok i { color: var(--langit-400); }
    .lok span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .ket { font-size: .88rem; color: #3E5C70; line-height: 1.45; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
    .tgl-cell { font-size: .86rem; color: var(--muted); }

    .chip { display: inline-flex; align-items: center; gap: .4rem; padding: .3rem .75rem; border-radius: 99px; font-size: .8rem; font-weight: 700; width: fit-content; }
    .chip::before { content: ''; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
    .s-wait { color: #A97100; background: var(--wait-bg); }
    .s-proc { color: var(--langit-800); background: var(--proc-bg); }
    .s-done { color: #0C7A61; background: var(--done-bg); }

    .btn-act { display: inline-block; width: 100%; text-align: center; padding: .48rem 0; border-radius: 10px; font-size: .84rem; font-weight: 700; text-decoration: none; transition: background .15s; }
    .btn-act.utama { background: var(--langit-600); color: #fff; box-shadow: 0 4px 10px rgba(2, 132, 199, .3); }
    .btn-act.utama:hover { background: var(--langit-800); color: #fff; }
    .btn-act.biasa { background: var(--langit-100); color: var(--langit-600); }
    .btn-act.biasa:hover { background: var(--langit-200); color: var(--langit-800); }
    .btn-act:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }

    .kosong-state { text-align: center; padding: 3rem 1rem 2.8rem; color: var(--muted); border-top: 1px solid var(--line); }
    .kosong-state i { font-size: 2rem; color: var(--langit-400); margin-bottom: .8rem; display: block; }
    .kosong-state b { display: block; color: var(--ink); margin-bottom: .2rem; }
    .kosong-state a { display: inline-block; margin-top: .9rem; font-weight: 700; font-size: .88rem; color: var(--langit-600); text-decoration: none; }
    .kosong-state a:hover { text-decoration: underline; }

    @media (max-width: 991px) {
        .banner { padding: 1.7rem 1.4rem 5.4rem; }
        .banner h1 { font-size: 1.55rem; }
        .dash-inner { padding: 0 1rem; }
        .item.cols { display: none; }
        .item { grid-template-columns: 1fr auto; gap: .55rem 1rem; padding: 1rem 1.2rem; }
        .item .who { grid-column: 1; }
        .item .chip { grid-column: 2; justify-self: end; }
        .item .kat-lok, .item .ket, .item .tgl-cell, .item .aksi { grid-column: 1 / -1; }
        .btn-act { padding: .6rem 0; }
    }
    @media (max-width: 575px) {
        .tabs { flex-wrap: nowrap; overflow-x: auto; padding-bottom: .3rem; margin-right: -1.4rem; padding-right: 1.4rem; }
        .tab { flex: none; }
        .list-head { flex-wrap: wrap; }
    }
    @media (prefers-reduced-motion: reduce) {
        .tab, .btn-act, .btn-terapkan, .btn-reset, .item { transition: none; }
    }
</style>

<div class="dash">

    <!-- Banner -->
    <div class="banner">
        <div class="banner-body">
            <h1>Pengaduan sarpras</h1>
            <p>Pantau dan tindaklanjuti pengaduan sarana dan prasarana dari siswa.</p>

            <nav class="tabs" aria-label="Filter status">
                <?php foreach ($tabs as $nilai => [$label, $jumlah]): ?>
                    <a href="<?= htmlspecialchars(urlStatus($nilai)) ?>" class="tab <?= $status === $nilai ? 'aktif' : '' ?>" <?= $status === $nilai ? 'aria-current="page"' : '' ?>>
                        <?= $label ?> <span class="n"><?= $jumlah ?></span>
                    </a>
                <?php endforeach; ?>
            </nav>
        </div>

        <svg class="gelombang" viewBox="0 0 1440 92" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0,48 C180,8 360,8 540,40 C720,72 900,80 1080,48 C1230,22 1350,22 1440,40 L1440,92 L0,92 Z" fill="#fff" fill-opacity=".22"/>
            <path d="M0,64 C200,28 420,34 640,60 C860,86 1060,80 1240,56 C1330,44 1390,44 1440,52 L1440,92 L0,92 Z" fill="#F0F9FF"/>
        </svg>
    </div>

    <div class="dash-inner">

        <!-- Filter -->
        <div class="filter-card">
            <form method="GET" class="row g-3 align-items-end">
                <?php if ($status !== ''): ?>
                    <input type="hidden" name="status" value="<?= htmlspecialchars($status) ?>">
                <?php endif; ?>

                <div class="col-lg-3">
                    <label for="f-cari">Cari pengaduan</label>
                    <div class="cari">
                        <i class="fa-solid fa-magnifying-glass"></i>
                        <input type="text" id="f-cari" name="search" class="form-control" placeholder="Nama, NIS, lokasi" value="<?= htmlspecialchars($search) ?>">
                    </div>
                </div>
                <div class="col-md-6 col-lg-2">
                    <label for="f-kategori">Kategori</label>
                    <select id="f-kategori" name="kategori" class="form-select">
                        <option value="">Semua</option>
                        <?php foreach ($categories as $cat): ?>
                            <option value="<?= (int) $cat['id_kategori'] ?>" <?= $kategori == $cat['id_kategori'] ? 'selected' : '' ?>><?= htmlspecialchars($cat['ket_kategori']) ?></option>
                        <?php endforeach; ?>
                    </select>
                </div>
                <div class="col-md-6 col-lg-2">
                    <label for="f-mulai">Dari Tanggal</label>
                    <input type="date" id="f-mulai" name="tanggal_mulai" class="form-control" value="<?= htmlspecialchars($tglMulai) ?>">
                </div>
                <div class="col-md-6 col-lg-2">
                    <label for="f-selesai">Sampai Tanggal</label>
                    <input type="date" id="f-selesai" name="tanggal_selesai" class="form-control" value="<?= htmlspecialchars($tglSelesai) ?>">
                </div>
                <div class="col-lg-3 d-flex gap-2">
                    <button type="submit" class="btn-terapkan"><i class="fa-solid fa-sliders me-2"></i>Filter</button>
                    <a href="pengaduan" class="btn-reset" title="Reset filter"><i class="fa-solid fa-rotate-left"></i></a>
                </div>
            </form>
        </div>

        <!-- Daftar pengaduan -->
        <div class="list-panel">
            <div class="list-head">
                <div>
                    <h2>Daftar pengaduan</h2>
                    <small><?= count($list) ?> pengaduan <?= $adaFilter ? 'sesuai filter' : 'ditemukan' ?></small>
                </div>
                <?php if ($adaFilter): ?>
                    <a href="pengaduan" class="hapus-filter"><i class="fa-solid fa-xmark me-1"></i> Hapus filter</a>
                <?php endif; ?>
            </div>

            <?php if (empty($list)): ?>
                <div class="kosong-state">
                    <i class="fa-regular fa-folder-open"></i>
                    <b>Tidak ada pengaduan ditemukan</b>
                    <?= $adaFilter ? 'Coba ubah kata kunci atau longgarkan filter.' : 'Pengaduan dari siswa akan muncul di sini.' ?>
                    <?php if ($adaFilter): ?><br><a href="pengaduan">Hapus semua filter</a><?php endif; ?>
                </div>
            <?php else: ?>
                <div class="item cols" aria-hidden="true">
                    <div>Pelapor</div><div>Kategori dan lokasi</div><div>Keterangan</div><div>Status</div><div>Tanggal</div><div></div>
                </div>

                <?php
                $warnaAvatar = [
                    ['#E0F2FE', '#075985'], ['#D6F3EA', '#0C7A61'], ['#FFF1CF', '#A97100'],
                    ['#E4E8FB', '#3D4FB0'], ['#DDF4F7', '#12788A'],
                ];
                foreach ($list as $item):
                    $kelas      = $statusKelas[$item['status']] ?? 's-wait';
                    $inisial    = mb_strtoupper(mb_substr(trim($item['nama_siswa']), 0, 1));
                    $w          = $warnaAvatar[abs(crc32($item['nama_siswa'])) % count($warnaAvatar)];
                    $selesaiRow = ($item['status'] === 'Selesai');
                ?>
                    <div class="item">
                        <div class="who">
                            <div class="avatar" style="background: <?= $w[0] ?>; color: <?= $w[1] ?>;"><?= htmlspecialchars($inisial) ?></div>
                            <div style="min-width:0;">
                                <div class="nama"><?= htmlspecialchars($item['nama_siswa']) ?></div>
                                <div class="nis">Kelas <?= htmlspecialchars($item['kelas']) ?> &middot; NIS <?= htmlspecialchars($item['nis']) ?></div>
                            </div>
                        </div>
                        <div class="kat-lok" style="min-width:0;">
                            <div class="kat"><?= htmlspecialchars($item['ket_kategori']) ?></div>
                            <div class="lok"><i class="fa-solid fa-location-dot"></i><span><?= htmlspecialchars($item['lokasi']) ?></span></div>
                        </div>
                        <div class="ket"><?= htmlspecialchars($item['keterangan']) ?></div>
                        <div><span class="chip <?= $kelas ?>"><?= htmlspecialchars($item['status']) ?></span></div>
                        <div class="tgl-cell"><?= tanggalIndo($item['tanggal']) ?></div>
                        <div class="aksi">
                            <a href="detail?id=<?= (int) $item['id_aspirasi'] ?>" class="btn-act <?= $selesaiRow ? 'biasa' : 'utama' ?>">
                                <?= $selesaiRow ? 'Lihat' : 'Kelola' ?>
                            </a>
                        </div>
                    </div>
                <?php endforeach; ?>
            <?php endif; ?>
        </div>

    </div>
</div>

<?php include 'footer.php'; ?>
