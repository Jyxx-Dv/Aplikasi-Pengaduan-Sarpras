<?php
require_once __DIR__ . '/config.php';
$db = getAdminDb();

$id = (int) ($_GET['id'] ?? 0);
$msg = '';
$error = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $action = $_POST['action'] ?? '';

    if ($action === 'update_status') {
        $status = $_POST['status'] ?? 'Menunggu';
        $catatan = trim($_POST['catatan'] ?? 'Status diperbarui oleh admin');
        $adminId = $_SESSION['admin_id'];

        $cek = $db->prepare("SELECT status FROM aspirasi WHERE id_aspirasi = ?");
        $cek->execute([$id]);
        $statusSekarang = $cek->fetchColumn();

        if (!in_array($status, ['Menunggu', 'Diproses', 'Selesai'], true)) {
            $error = "Status tidak valid.";
        } elseif ($statusSekarang === 'Selesai') {
            $error = "Pengaduan sudah selesai dan dikunci.";
        } else {
            try {
                $db->beginTransaction();

                $up = $db->prepare("UPDATE aspirasi SET status = ? WHERE id_aspirasi = ?");
                $up->execute([$status, $id]);

                $ins = $db->prepare("INSERT INTO riwayat_status (id_aspirasi, status, catatan, id_admin) VALUES (?, ?, ?, ?)");
                $ins->execute([$id, $status, $catatan, $adminId]);

                $db->commit();
                $msg = "Status pengaduan berhasil diperbarui!";
            } catch (Exception $e) {
                if ($db->inTransaction()) $db->rollBack();
                $error = "Gagal memperbarui status. Coba lagi.";
            }
        }
    }
}

$stmt = $db->prepare("SELECT a.*, s.nama_siswa, s.kelas, k.ket_kategori
                      FROM aspirasi a
                      JOIN siswa s ON a.nis = s.nis
                      JOIN kategori k ON a.id_kategori = k.id_kategori
                      WHERE a.id_aspirasi = ? LIMIT 1");
$stmt->execute([$id]);
$item = $stmt->fetch();

if (!$item) {
    header("Location: pengaduan");
    exit();
}

$rStmt = $db->prepare("SELECT r.*, a.username as admin_username FROM riwayat_status r LEFT JOIN admin a ON r.id_admin = a.id_admin WHERE r.id_aspirasi = ? ORDER BY r.tanggal ASC");
$rStmt->execute([$id]);
$riwayat = $rStmt->fetchAll();

/* ---------- Helper tampilan ---------- */
function tanggalIndo($tgl, $denganJam = false) {
    $ts = strtotime($tgl);
    if (!$ts) return $tgl;
    $bulan = ['', 'Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
    $out = date('j', $ts) . ' ' . $bulan[(int)date('n', $ts)] . ' ' . date('Y', $ts);
    if ($denganJam && strlen($tgl) > 10) $out .= ', ' . date('H.i', $ts);
    return $out;
}

$statusKelas = ['Menunggu' => 's-wait', 'Diproses' => 's-proc', 'Selesai' => 's-done'];
$kelasStatus = $statusKelas[$item['status']] ?? 's-wait';
$terkunci    = ($item['status'] === 'Selesai');

$warnaAvatar = [
    ['#E0F2FE', '#075985'], ['#D6F3EA', '#0C7A61'], ['#FFF1CF', '#A97100'],
    ['#E4E8FB', '#3D4FB0'], ['#DDF4F7', '#12788A'],
];
$inisial = mb_strtoupper(mb_substr(trim($item['nama_siswa']), 0, 1));
$w = $warnaAvatar[abs(crc32($item['nama_siswa'])) % count($warnaAvatar)];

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
        padding: 1.8rem 2rem 6rem;
        color: #fff;
        background:
            radial-gradient(900px 320px at 85% -20%, rgba(186,230,253,.55), transparent 70%),
            linear-gradient(160deg, var(--langit-800) 0%, var(--langit-600) 55%, var(--langit-400) 100%);
    }
    .banner-body { position: relative; z-index: 2; }
    .kembali { display: inline-flex; align-items: center; gap: .5rem; padding: .45rem 1rem; margin-bottom: 1.1rem; border-radius: 99px; font-size: .86rem; font-weight: 600; color: #fff; text-decoration: none; background: rgba(255,255,255,.14); transition: background .15s; }
    .kembali:hover { background: rgba(255,255,255,.26); color: #fff; }
    .kembali:focus-visible { outline: 3px solid var(--langit-200); outline-offset: 2px; }
    .banner h1 { font-size: 1.9rem; font-weight: 800; letter-spacing: -.025em; margin: 0 0 .35rem; }
    .banner p { margin: 0; color: #E0F2FE; font-size: 1rem; }

    .gelombang { position: absolute; left: 0; right: 0; bottom: -1px; width: 100%; height: 92px; display: block; z-index: 1; }

    /* ---------- Kartu ---------- */
    .kartu { background: #fff; border-radius: 20px; padding: 1.5rem; box-shadow: 0 8px 24px rgba(3, 105, 161, .08); }
    .kartu + .kartu { margin-top: 1.5rem; }
    .kartu.utama { position: relative; z-index: 3; margin-top: -3.2rem; box-shadow: 0 10px 28px rgba(3, 105, 161, .12); }
    .kartu h2 { font-size: 1.08rem; font-weight: 800; letter-spacing: -.01em; margin: 0 0 1rem; display: flex; align-items: center; gap: .6rem; }
    .kartu h2 i { color: var(--langit-600); font-size: .95rem; }
    .row.kolom > [class*="col-"] > .kartu:first-child { margin-top: 0; }

    .chip { display: inline-flex; align-items: center; gap: .4rem; padding: .32rem .8rem; border-radius: 99px; font-size: .82rem; font-weight: 700; width: fit-content; }
    .chip::before { content: ''; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
    .s-wait { color: #A97100; background: var(--wait-bg); }
    .s-proc { color: var(--langit-800); background: var(--proc-bg); }
    .s-done { color: #0C7A61; background: var(--done-bg); }
    .chip-kat { display: inline-block; font-size: .84rem; font-weight: 700; color: var(--langit-800); background: var(--langit-100); padding: .32rem .8rem; border-radius: 8px; }
    .chip-kat::before { display: none; }

    .atas { display: flex; justify-content: space-between; align-items: center; gap: .75rem; flex-wrap: wrap; margin-bottom: 1.1rem; }
    .lokasi { font-size: 1.35rem; font-weight: 800; letter-spacing: -.02em; display: flex; align-items: center; gap: .6rem; margin-bottom: .3rem; }
    .lokasi i { color: var(--langit-400); font-size: 1.1rem; }
    .tgl { font-size: .86rem; color: var(--muted); margin-bottom: 1.4rem; }

    .blok { border-radius: 16px; padding: 1rem 1.15rem; margin-bottom: 1.1rem; }
    .blok.ket { background: var(--bg); }
    .blok.pelapor { border: 1px solid var(--line); display: flex; align-items: center; gap: .9rem; }
    .judul-blok { font-size: .8rem; font-weight: 700; color: var(--muted); margin-bottom: .45rem; }
    .blok.ket p { margin: 0; line-height: 1.65; color: #26485E; }
    .avatar { width: 46px; height: 46px; border-radius: 50%; display: grid; place-items: center; font-weight: 800; font-size: 1.05rem; flex: none; }
    .pelapor .nama { font-weight: 700; }
    .pelapor .info { font-size: .85rem; color: var(--muted); }

    .foto-wrap { display: inline-block; position: relative; border-radius: 16px; overflow: hidden; border: 1px solid var(--line); cursor: zoom-in; }
    .foto-wrap img { display: block; max-height: 240px; max-width: 100%; }
    .foto-wrap span { position: absolute; right: .6rem; bottom: .6rem; font-size: .76rem; font-weight: 700; color: #fff; background: rgba(7, 89, 133, .78); padding: .25rem .65rem; border-radius: 99px; }
    .foto-wrap:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }

    /* ---------- Timeline ---------- */
    .tl { list-style: none; margin: 0; padding: 0 0 0 .4rem; }
    .tl li { position: relative; padding: 0 0 1.4rem 1.7rem; border-left: 2px solid var(--langit-200); }
    .tl li:last-child { border-left-color: transparent; padding-bottom: 0; }
    .tl li::before { content: ''; position: absolute; left: -7px; top: .2rem; width: 12px; height: 12px; border-radius: 50%; background: var(--langit-600); box-shadow: 0 0 0 4px #fff; }
    .tl li.t-wait::before { background: var(--wait); }
    .tl li.t-done::before { background: var(--done); }
    .tl .baris { display: flex; justify-content: space-between; align-items: center; gap: .75rem; flex-wrap: wrap; }
    .tl .waktu { font-size: .8rem; color: var(--muted); }
    .tl .cat { margin: .5rem 0 .2rem; font-size: .92rem; color: #26485E; }
    .tl .oleh { font-size: .8rem; color: var(--muted); }
    .kosong-kecil { color: var(--muted); font-size: .9rem; margin: 0; }

    /* ---------- Form ---------- */
    .dash label.lbl { display: block; font-size: .82rem; font-weight: 600; color: var(--muted); margin-bottom: .4rem; }
    .dash .form-control {
        border: 1px solid var(--line); border-radius: 12px; padding: .7rem .95rem;
        font-size: .92rem; color: var(--ink); background-color: #F7FCFF; box-shadow: none; resize: vertical;
    }
    .dash .form-control::placeholder { color: #93AEC0; }
    .dash .form-control:focus { background-color: #fff; border-color: var(--langit-400); box-shadow: 0 0 0 4px rgba(56, 189, 248, .2); }

    .seg { display: grid; grid-template-columns: repeat(3, 1fr); gap: .5rem; }
    .seg input { position: absolute; opacity: 0; pointer-events: none; }
    .seg label { margin: 0; text-align: center; padding: .6rem .3rem; border-radius: 12px; font-size: .86rem; font-weight: 700; cursor: pointer; color: var(--muted); background: var(--bg); border: 1px solid var(--line); transition: background .15s, color .15s, border-color .15s; }
    .seg label:hover { border-color: var(--langit-400); }
    .seg input:focus-visible + label { outline: 3px solid var(--langit-400); outline-offset: 2px; }
    .seg input:checked + label.m { background: var(--wait-bg); color: #A97100; border-color: var(--wait); }
    .seg input:checked + label.p { background: var(--proc-bg); color: var(--langit-800); border-color: var(--langit-600); }
    .seg input:checked + label.s { background: var(--done-bg); color: #0C7A61; border-color: var(--done); }

    .btn-utama, .btn-hijau { display: block; width: 100%; border: 0; border-radius: 12px; padding: .75rem 1rem; font-size: .93rem; font-weight: 700; color: #fff; transition: background .15s; }
    .btn-utama { background: var(--langit-600); box-shadow: 0 4px 12px rgba(2, 132, 199, .32); }
    .btn-utama:hover { background: var(--langit-800); }
    .btn-hijau { background: var(--done); box-shadow: 0 4px 12px rgba(18, 153, 122, .28); }
    .btn-hijau:hover { background: #0C7A61; }
    .btn-utama:focus-visible, .btn-hijau:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }

    .terkunci { display: flex; align-items: flex-start; gap: .8rem; background: #FFF6DC; color: #7A5600; border-radius: 14px; padding: .95rem 1.1rem; font-size: .9rem; font-weight: 600; line-height: 1.5; }
    .terkunci i { margin-top: .2rem; }

    /* ---------- Notifikasi ---------- */
    .dash .notif { position: relative; z-index: 3; margin: 0 0 1.25rem; border: 0; border-radius: 14px; padding: .85rem 1.1rem; font-size: .92rem; font-weight: 600; display: flex; align-items: center; gap: .7rem; box-shadow: 0 8px 20px rgba(3, 105, 161, .1); }
    .dash .notif.ok { background: var(--done-bg); color: #0C7A61; }
    .dash .notif.gagal { background: #FDE4E4; color: #A12626; }
    .dash .notif .btn-close { margin-left: auto; position: static; padding: .5rem; font-size: .7rem; }
    .notif-wrap { position: relative; z-index: 3; margin-top: -3.2rem; }
    .notif-wrap + .row .kartu.utama { margin-top: 0; }

    /* ---------- Responsif ---------- */
    @media (max-width: 991px) {
        .banner { padding: 1.5rem 1.4rem 5.4rem; }
        .banner h1 { font-size: 1.55rem; }
        .dash-inner { padding: 0 1rem; }
        .lokasi { font-size: 1.15rem; }
    }
    @media (prefers-reduced-motion: reduce) {
        .kembali, .seg label, .btn-utama, .btn-hijau { transition: none; }
    }
</style>

<div class="dash">

    <!-- Banner -->
    <div class="banner">
        <div class="banner-body">
            <a href="pengaduan" class="kembali"><i class="fa-solid fa-arrow-left"></i> Kembali ke daftar</a>
            <h1>Pengaduan #<?= (int) $item['id_aspirasi'] ?></h1>
            <p>Dibuat <?= tanggalIndo($item['tanggal'], true) ?> oleh <?= htmlspecialchars($item['nama_siswa']) ?></p>
        </div>

        <svg class="gelombang" viewBox="0 0 1440 92" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0,48 C180,8 360,8 540,40 C720,72 900,80 1080,48 C1230,22 1350,22 1440,40 L1440,92 L0,92 Z" fill="#fff" fill-opacity=".22"/>
            <path d="M0,64 C200,28 420,34 640,60 C860,86 1060,80 1240,56 C1330,44 1390,44 1440,52 L1440,92 L0,92 Z" fill="#F0F9FF"/>
        </svg>
    </div>

    <div class="dash-inner">

        <?php if (!empty($msg) || !empty($error)): ?>
            <div class="notif-wrap">
                <?php if (!empty($msg)): ?>
                    <div class="alert notif ok alert-dismissible fade show" role="alert">
                        <i class="fa-solid fa-circle-check"></i> <?= htmlspecialchars($msg) ?>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Tutup"></button>
                    </div>
                <?php endif; ?>
                <?php if (!empty($error)): ?>
                    <div class="alert notif gagal alert-dismissible fade show" role="alert">
                        <i class="fa-solid fa-triangle-exclamation"></i> <?= htmlspecialchars($error) ?>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Tutup"></button>
                    </div>
                <?php endif; ?>
            </div>
        <?php endif; ?>

        <div class="row g-4 kolom">

            <!-- Kolom kiri: detail dan timeline -->
            <div class="col-lg-7">
                <div class="kartu utama">
                    <div class="atas">
                        <span class="chip chip-kat"><?= htmlspecialchars($item['ket_kategori']) ?></span>
                        <span class="chip <?= $kelasStatus ?>"><?= htmlspecialchars($item['status']) ?></span>
                    </div>

                    <div class="lokasi"><i class="fa-solid fa-location-dot"></i><?= htmlspecialchars($item['lokasi']) ?></div>
                    <div class="tgl"><i class="fa-regular fa-calendar me-1"></i> <?= tanggalIndo($item['tanggal'], true) ?></div>

                    <div class="blok ket">
                        <div class="judul-blok">Keterangan kerusakan</div>
                        <p><?= nl2br(htmlspecialchars($item['keterangan'])) ?></p>
                    </div>

                    <div class="judul-blok">Pelapor</div>
                    <div class="blok pelapor">
                        <div class="avatar" style="background: <?= $w[0] ?>; color: <?= $w[1] ?>;"><?= htmlspecialchars($inisial) ?></div>
                        <div>
                            <div class="nama"><?= htmlspecialchars($item['nama_siswa']) ?></div>
                            <div class="info">NIS <?= htmlspecialchars($item['nis']) ?> &middot; Kelas <?= htmlspecialchars($item['kelas']) ?></div>
                        </div>
                    </div>

                    <?php if (!empty($item['foto'])): ?>
                        <div class="judul-blok">Bukti foto kerusakan</div>
                        <div class="foto-wrap" tabindex="0" role="button" aria-label="Perbesar foto" data-bs-toggle="modal" data-bs-target="#photoModal">
                            <img src="../<?= htmlspecialchars($item['foto']) ?>" alt="Bukti foto kerusakan">
                            <span><i class="fa-solid fa-expand me-1"></i> Perbesar</span>
                        </div>
                    <?php endif; ?>
                </div>

                <div class="kartu">
                    <h2><i class="fa-solid fa-timeline"></i> Riwayat progres</h2>
                    <?php if (empty($riwayat)): ?>
                        <p class="kosong-kecil">Belum ada riwayat status.</p>
                    <?php else: ?>
                        <ol class="tl">
                            <?php foreach ($riwayat as $rw):
                                $t = ['Menunggu' => 't-wait', 'Selesai' => 't-done'][$rw['status']] ?? '';
                                $kls = $statusKelas[$rw['status']] ?? 's-proc';
                            ?>
                                <li class="<?= $t ?>">
                                    <div class="baris">
                                        <span class="chip <?= $kls ?>"><?= htmlspecialchars($rw['status']) ?></span>
                                        <span class="waktu"><?= tanggalIndo($rw['tanggal'], true) ?></span>
                                    </div>
                                    <p class="cat"><?= htmlspecialchars($rw['catatan'] ?: '-') ?></p>
                                    <?php if (!empty($rw['admin_username'])): ?>
                                        <div class="oleh">Oleh admin <?= htmlspecialchars($rw['admin_username']) ?></div>
                                    <?php endif; ?>
                                </li>
                            <?php endforeach; ?>
                        </ol>
                    <?php endif; ?>
                </div>
            </div>

            <!-- Kolom kanan: aksi -->
            <div class="col-lg-5">
                <div class="kartu <?= (empty($msg) && empty($error)) ? 'utama' : '' ?>">
                    <h2><i class="fa-solid fa-pen-to-square"></i> Ubah status</h2>
                    <?php if ($terkunci): ?>
                        <div class="terkunci">
                            <i class="fa-solid fa-lock"></i>
                            <span>Pengaduan ini sudah selesai dan dikunci, jadi statusnya tidak bisa diubah lagi.</span>
                        </div>
                    <?php else: ?>
                        <form method="POST">
                            <input type="hidden" name="action" value="update_status">
                            <div class="mb-3">
                                <label class="lbl">Status baru</label>
                                <div class="seg" role="radiogroup" aria-label="Status baru">
                                    <input type="radio" name="status" id="st-m" value="Menunggu" required <?= $item['status'] == 'Menunggu' ? 'checked' : '' ?>>
                                    <label for="st-m" class="m">Menunggu</label>
                                    <input type="radio" name="status" id="st-p" value="Diproses" <?= $item['status'] == 'Diproses' ? 'checked' : '' ?>>
                                    <label for="st-p" class="p">Diproses</label>
                                    <input type="radio" name="status" id="st-s" value="Selesai">
                                    <label for="st-s" class="s">Selesai</label>
                                </div>
                            </div>
                            <div class="mb-3">
                                <label class="lbl" for="catatan">Catatan progres</label>
                                <textarea name="catatan" id="catatan" class="form-control" rows="3" placeholder="Contoh: Teknisi sedang menuju lokasi" required></textarea>
                            </div>
                            <button type="submit" class="btn-utama">Perbarui status</button>
                        </form>
                    <?php endif; ?>
                </div>

                <div class="kartu">
                    <h2><i class="fa-solid fa-comment-dots"></i> Umpan balik dari siswa</h2>
                    <?php if (!empty($item['feedback'])): ?>
                        <div class="p-3 bg-light rounded-3 border text-dark font-medium">
                            <?= nl2br(htmlspecialchars($item['feedback'])) ?>
                        </div>
                    <?php else: ?>
                        <p class="kosong-kecil text-muted mb-0">Siswa belum memberikan umpan balik untuk pengaduan ini.</p>
                    <?php endif; ?>
                </div>
            </div>

        </div>
    </div>
</div>

<!-- Modal zoom foto -->
<?php if (!empty($item['foto'])): ?>
<div class="modal fade" id="photoModal" tabindex="-1" aria-label="Foto bukti" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content bg-transparent border-0">
            <div class="modal-body text-center position-relative p-0">
                <button type="button" class="btn-close btn-close-white position-absolute top-0 end-0 m-3 z-3 bg-dark p-2 rounded-circle" data-bs-dismiss="modal" aria-label="Tutup"></button>
                <img src="../<?= htmlspecialchars($item['foto'] ?? '') ?>" alt="Bukti foto ukuran penuh" class="img-fluid rounded-4 shadow-lg bg-white p-2">
            </div>
        </div>
    </div>
</div>
<?php endif; ?>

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

    /* Foto bisa dibuka dengan keyboard (Enter atau Spasi) */
    var foto = document.querySelector('.foto-wrap');
    if (foto) foto.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); foto.click(); }
    });
})();
</script>

<?php include 'footer.php'; ?>
