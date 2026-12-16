<?php
require_once __DIR__ . '/config.php';
$db = getAdminDb();

$msg = '';
$error = '';

// Handle Approval / Rejection Action
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $action = $_POST['action'] ?? '';
    $nis = trim($_POST['nis'] ?? '');
    $alasan = trim($_POST['alasan'] ?? '');
    $adminId = $_SESSION['admin_id'] ?? null;

    if (!empty($nis)) {
        if ($action === 'approve') {
            try {
                $db->beginTransaction();
                $stmt = $db->prepare("UPDATE siswa SET status_registrasi = 'APPROVED', aktif = 1, alasan_penolakan = NULL WHERE nis = ?");
                $stmt->execute([$nis]);

                $log = $db->prepare("INSERT INTO device_history_log (nis, id_admin, aksi, alasan) VALUES (?, ?, 'APPROVE', 'Registrasi disetujui oleh admin')");
                $log->execute([$nis, $adminId]);

                $db->commit();
                $msg = "Registrasi siswa (NIS: $nis) berhasil disetujui!";
            } catch (Exception $e) {
                if ($db->inTransaction()) $db->rollBack();
                $error = "Gagal menyetujui registrasi.";
            }
        } elseif ($action === 'reject') {
            if (empty($alasan)) {
                $error = "Alasan penolakan wajib diisi!";
            } else {
                try {
                    $db->beginTransaction();
                    $stmt = $db->prepare("UPDATE siswa SET status_registrasi = 'REJECTED', aktif = 0, alasan_penolakan = ? WHERE nis = ?");
                    $stmt->execute([$alasan, $nis]);

                    $log = $db->prepare("INSERT INTO device_history_log (nis, id_admin, aksi, alasan) VALUES (?, ?, 'REJECT', ?)");
                    $log->execute([$nis, $adminId, $alasan]);

                    $db->commit();
                    $msg = "Registrasi siswa (NIS: $nis) telah ditolak.";
                } catch (Exception $e) {
                    if ($db->inTransaction()) $db->rollBack();
                    $error = "Gagal menolak registrasi.";
                }
            }
        }
    }
}

$statusFilter = $_GET['status'] ?? 'PENDING';
$query = "SELECT * FROM siswa WHERE status_registrasi = ? ORDER BY registered_at DESC";
$stmt = $db->prepare($query);
$stmt->execute([$statusFilter]);
$pendaftar = $stmt->fetchAll();

/* Jumlah per status untuk tab di banner (dihitung setelah aksi, jadi selalu terbaru) */
$hitung = ['PENDING' => 0, 'APPROVED' => 0, 'REJECTED' => 0];
foreach ($db->query("SELECT status_registrasi AS st, COUNT(*) AS c FROM siswa GROUP BY status_registrasi")->fetchAll() as $row) {
    if (isset($hitung[$row['st']])) $hitung[$row['st']] = (int) $row['c'];
}
$tabs = [
    'PENDING'  => 'Menunggu',
    'APPROVED' => 'Disetujui',
    'REJECTED' => 'Ditolak',
];
$labelStatus = [
    'PENDING'  => ['Menunggu persetujuan', 's-wait'],
    'APPROVED' => ['Disetujui', 's-done'],
    'REJECTED' => ['Ditolak', 's-rej'],
];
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
        --wait: #E09A06;  --wait-bg: #FFF1CF;
        --done: #12997A;  --done-bg: #D6F3EA;
        --rej: #B4233A;   --rej-bg: #FDE3E7;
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

    /* ---------- Notifikasi ---------- */
    .dash .notif { position: relative; z-index: 3; margin: -3.2rem 0 0; border: 0; border-radius: 14px; padding: .85rem 1.1rem; font-size: .92rem; font-weight: 600; display: flex; align-items: center; gap: .7rem; box-shadow: 0 10px 28px rgba(3, 105, 161, .12); }
    .dash .notif i.ikon { font-size: 1.05rem; }
    .dash .notif.ok { background: var(--done-bg); color: #0C7A61; }
    .dash .notif.gagal { background: var(--rej-bg); color: var(--rej); }
    .dash .notif .btn-close { margin-left: auto; position: static; padding: .5rem; font-size: .7rem; }

    /* ---------- Daftar ---------- */
    .list-panel { position: relative; z-index: 3; margin-top: -3.2rem; background: #fff; border-radius: 20px; box-shadow: 0 10px 28px rgba(3, 105, 161, .12); overflow: hidden; }
    .notif + .list-panel { margin-top: 1rem; }
    .list-head { display: flex; justify-content: space-between; align-items: center; gap: 1rem; padding: 1.3rem 1.5rem 1rem; }
    .list-head h2 { font-size: 1.12rem; font-weight: 800; margin: 0; letter-spacing: -.01em; }
    .list-head small { color: var(--muted); font-size: .84rem; }

    .item { display: grid; grid-template-columns: 125px minmax(210px, 1.5fr) 90px minmax(140px, 1.1fr) 165px 190px; align-items: center; gap: 1rem; padding: .9rem 1.5rem; border-top: 1px solid var(--line); transition: background .15s; }
    .item:not(.cols):hover { background: #F5FBFF; }
    .item.cols { background: var(--langit-100); border-top: 0; padding-top: .65rem; padding-bottom: .65rem; font-size: .8rem; color: var(--langit-800); font-weight: 700; }

    .tgl-cell { font-size: .84rem; color: var(--muted); }
    .who { display: flex; align-items: center; gap: .8rem; min-width: 0; }
    .avatar { width: 40px; height: 40px; border-radius: 50%; display: grid; place-items: center; font-weight: 800; font-size: .95rem; flex: none; }
    .who .nama { font-weight: 700; font-size: .94rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .who .nis { font-size: .8rem; color: var(--muted); }
    .kelas { display: inline-block; font-size: .82rem; font-weight: 600; color: var(--langit-800); background: var(--langit-100); padding: .28rem .7rem; border-radius: 8px; width: fit-content; }
    .hash { display: block; font-family: ui-monospace, SFMono-Regular, Menlo, monospace; font-size: .78rem; color: var(--muted); background: #F4F9FC; border: 1px solid var(--line); padding: .25rem .55rem; border-radius: 8px; width: fit-content; max-width: 100%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

    .chip { display: inline-flex; align-items: center; gap: .4rem; padding: .3rem .75rem; border-radius: 99px; font-size: .8rem; font-weight: 700; width: fit-content; }
    .chip::before { content: ''; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
    .s-wait { color: #A97100; background: var(--wait-bg); }
    .s-done { color: #0C7A61; background: var(--done-bg); }
    .s-rej  { color: var(--rej); background: var(--rej-bg); }

    /* Tombol aksi: sama dengan tombol Kelola/Lihat di dashboard */
    .aksi { display: flex; gap: .5rem; }
    .aksi form { flex: 1; margin: 0; display: flex; }
    .btn-act { flex: 1; display: inline-block; text-align: center; padding: .48rem 0; border: 0; border-radius: 10px; font: inherit; font-size: .84rem; font-weight: 700; text-decoration: none; white-space: nowrap; cursor: pointer; transition: background .15s; }
    .btn-act.utama { background: var(--langit-600); color: #fff; box-shadow: 0 4px 10px rgba(2, 132, 199, .3); }
    .btn-act.utama:hover { background: var(--langit-800); color: #fff; }
    .btn-act.biasa { background: var(--langit-100); color: var(--langit-600); }
    .btn-act.biasa:hover { background: var(--langit-200); color: var(--langit-800); }
    .btn-act:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }
    .strip { color: var(--muted); }

    .kosong-state { text-align: center; padding: 3rem 1rem 2.8rem; color: var(--muted); border-top: 1px solid var(--line); }
    .kosong-state i { font-size: 2rem; color: var(--langit-400); margin-bottom: .8rem; display: block; }
    .kosong-state b { display: block; color: var(--ink); margin-bottom: .2rem; }

    /* ---------- Modal penolakan ---------- */
    .app-modal .modal-content { border: 0; border-radius: 22px; box-shadow: 0 24px 60px rgba(7, 89, 133, .28); }
    .app-modal .modal-header { border: 0; padding: 1.5rem 1.6rem .4rem; }
    .app-modal .modal-title { font-weight: 800; letter-spacing: -.01em; font-size: 1.25rem; }
    .app-modal .modal-body { padding: .8rem 1.6rem .4rem; }
    .app-modal .modal-footer { border: 0; padding: .8rem 1.6rem 1.5rem; gap: .5rem; }
    .app-modal .teks { color: var(--muted); font-size: .9rem; line-height: 1.6; margin-bottom: 1rem; }
    .app-modal .lbl { display: block; font-size: .82rem; font-weight: 600; color: var(--muted); margin-bottom: .35rem; }
    .app-modal .form-control { border: 1px solid var(--line); border-radius: 12px; padding: .65rem .9rem; font-size: .92rem; color: var(--ink); background-color: #F7FCFF; box-shadow: none; }
    .app-modal .form-control::placeholder { color: #93AEC0; }
    .app-modal .form-control:focus { background-color: #fff; border-color: var(--langit-400); box-shadow: 0 0 0 4px rgba(56, 189, 248, .2); }
    .app-modal .btn-batal { border: 0; border-radius: 12px; padding: .65rem 1.4rem; font-weight: 700; font-size: .92rem; background: var(--langit-100); color: var(--langit-600); }
    .app-modal .btn-batal:hover { background: var(--langit-200); }
    .app-modal .btn-simpan { border: 0; border-radius: 12px; padding: .65rem 1.6rem; font-weight: 700; font-size: .92rem; color: #fff; background: var(--langit-600); box-shadow: 0 4px 12px rgba(2, 132, 199, .32); }
    .app-modal .btn-simpan:hover { background: var(--langit-800); }

    /* ---------- Responsif ---------- */
    @media (max-width: 1199px) {
        .item { grid-template-columns: 110px minmax(180px, 1.4fr) 80px minmax(120px, 1fr) 150px 170px; }
    }
    @media (max-width: 991px) {
        .banner { padding: 1.7rem 1.4rem 5.4rem; }
        .banner h1 { font-size: 1.55rem; }
        .dash-inner { padding: 0 1rem; }
        .item.cols { display: none; }
        .item { grid-template-columns: 1fr auto; gap: .55rem 1rem; padding: 1rem 1.2rem; }
        .item .who { grid-column: 1; }
        .item .st { grid-column: 2; justify-self: end; }
        .item .tgl-cell, .item .kelas-wrap, .item .hash-wrap, .item .aksi, .item .strip { grid-column: 1 / -1; }
        .btn-act { padding: .6rem 0; }
    }
    @media (max-width: 575px) {
        .tabs { flex-wrap: nowrap; overflow-x: auto; padding-bottom: .3rem; margin-right: -1.4rem; padding-right: 1.4rem; }
        .tab { flex: none; }
    }
    @media (prefers-reduced-motion: reduce) {
        .tab, .btn-act, .item { transition: none; }
    }
</style>

<div class="dash">

    <!-- Banner -->
    <div class="banner">
        <div class="banner-body">
            <h1>Persetujuan registrasi</h1>
            <p>Verifikasi pendaftaran akun baru siswa sebelum diberikan akses login.</p>

            <nav class="tabs" aria-label="Filter status registrasi">
                <?php foreach ($tabs as $nilai => $label): ?>
                    <a href="registrasi?status=<?= $nilai ?>" class="tab <?= $statusFilter === $nilai ? 'aktif' : '' ?>" <?= $statusFilter === $nilai ? 'aria-current="page"' : '' ?>>
                        <?= $label ?> <span class="n"><?= $hitung[$nilai] ?></span>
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

        <!-- Daftar pendaftar -->
        <div class="list-panel">
            <div class="list-head">
                <div>
                    <h2>Daftar pendaftar</h2>
                    <small><?= count($pendaftar) ?> siswa dengan status <?= htmlspecialchars(strtolower($labelStatus[$statusFilter][0] ?? $statusFilter)) ?></small>
                </div>
            </div>

            <?php if (empty($pendaftar)): ?>
                <div class="kosong-state">
                    <i class="fa-regular fa-folder-open"></i>
                    <b>Tidak ada data pendaftaran</b>
                    Tidak ada pendaftaran dengan status <?= htmlspecialchars($statusFilter) ?>.
                </div>
            <?php else: ?>
                <div class="item cols" aria-hidden="true">
                    <div>Tanggal daftar</div><div>Siswa</div><div>Kelas</div><div>Perangkat (device hash)</div><div>Status</div><div></div>
                </div>

                <?php foreach ($pendaftar as $p):
                    $inisial = mb_strtoupper(mb_substr(trim($p['nama_siswa']), 0, 1));
                    $w       = $warnaAvatar[abs(crc32($p['nama_siswa'])) % count($warnaAvatar)];
                    $st      = $labelStatus[$p['status_registrasi']] ?? [$p['status_registrasi'], 's-rej'];
                    $pending = ($p['status_registrasi'] === 'PENDING');
                ?>
                    <div class="item">
                        <div class="tgl-cell"><?= htmlspecialchars($p['registered_at'] ?? '-') ?></div>
                        <div class="who">
                            <div class="avatar" style="background: <?= $w[0] ?>; color: <?= $w[1] ?>;"><?= htmlspecialchars($inisial) ?></div>
                            <div style="min-width:0;">
                                <div class="nama"><?= htmlspecialchars($p['nama_siswa']) ?></div>
                                <div class="nis">NIS <?= htmlspecialchars($p['nis']) ?></div>
                            </div>
                        </div>
                        <div class="kelas-wrap"><span class="kelas"><?= htmlspecialchars($p['kelas']) ?></span></div>
                        <div class="hash-wrap"><span class="hash" title="Device hash"><?= htmlspecialchars(substr($p['device_hash'] ?? 'Belum ada', 0, 16)) ?>...</span></div>
                        <div class="st"><span class="chip <?= $st[1] ?>"><?= htmlspecialchars($st[0]) ?></span></div>
                        <?php if ($pending): ?>
                            <div class="aksi">
                                <form method="POST">
                                    <input type="hidden" name="action" value="approve">
                                    <input type="hidden" name="nis" value="<?= htmlspecialchars($p['nis']) ?>">
                                    <button type="submit" class="btn-act utama" onclick="return confirm('Setujui pendaftaran siswa ini?')">Terima</button>
                                </form>
                                <button type="button" class="btn-act biasa" data-bs-toggle="modal" data-bs-target="#<?= 'rejectModal' . preg_replace('/[^A-Za-z0-9_-]/', '', (string) $p['nis']) ?>">Tolak</button>
                            </div>
                        <?php else: ?>
                            <div class="strip">-</div>
                        <?php endif; ?>
                    </div>
                <?php endforeach; ?>
            <?php endif; ?>
        </div>

    </div>
</div>

<!-- Modal Penolakan (satu per pendaftar, di luar daftar supaya tidak terpotong) -->
<?php foreach ($pendaftar as $p):
    if ($p['status_registrasi'] !== 'PENDING') continue;
    $modalId = 'rejectModal' . preg_replace('/[^A-Za-z0-9_-]/', '', (string) $p['nis']);
?>
    <div class="modal fade app-modal text-start" id="<?= $modalId ?>" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <form method="POST">
                    <input type="hidden" name="action" value="reject">
                    <input type="hidden" name="nis" value="<?= htmlspecialchars($p['nis']) ?>">
                    <div class="modal-header">
                        <h5 class="modal-title">Tolak registrasi siswa</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Tutup"></button>
                    </div>
                    <div class="modal-body">
                        <p class="teks">Masukkan alasan penolakan untuk <b><?= htmlspecialchars($p['nama_siswa']) ?></b> (NIS: <?= htmlspecialchars($p['nis']) ?>).</p>
                        <label class="lbl" for="alasan<?= $modalId ?>">Alasan penolakan</label>
                        <textarea name="alasan" id="alasan<?= $modalId ?>" class="form-control" rows="3" placeholder="Contoh: NIS tidak terdaftar di buku induk sekolah" required></textarea>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn-batal" data-bs-dismiss="modal">Batal</button>
                        <button type="submit" class="btn-simpan">Tolak registrasi</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
<?php endforeach; ?>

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
