<?php
require_once __DIR__ . '/config.php';
$db = getAdminDb();

$msg = '';
$error = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $action = $_POST['action'] ?? '';
    $id = (int) ($_POST['id_kategori'] ?? 0);
    $nama = trim($_POST['ket_kategori'] ?? '');

    if (empty($nama)) {
        $error = "Nama kategori wajib diisi!";
    } else {
        if ($action === 'add') {
            try {
                $stmt = $db->prepare("INSERT INTO kategori (ket_kategori) VALUES (?)");
                $stmt->execute([$nama]);
                $msg = "Kategori berhasil ditambahkan!";
            } catch (PDOException $e) {
                $error = "Gagal menambah kategori. Coba lagi.";
            }
        } elseif ($action === 'edit') {
            try {
                $stmt = $db->prepare("UPDATE kategori SET ket_kategori = ? WHERE id_kategori = ?");
                $stmt->execute([$nama, $id]);
                $msg = "Kategori berhasil diperbarui!";
            } catch (PDOException $e) {
                $error = "Gagal memperbarui kategori. Coba lagi.";
            }
        }
    }
}

if (isset($_GET['delete'])) {
    $delId = (int) $_GET['delete'];

    $cek = $db->prepare("SELECT COUNT(*) FROM aspirasi WHERE id_kategori = ?");
    $cek->execute([$delId]);
    $dipakai = (int) $cek->fetchColumn();

    if ($dipakai > 0) {
        $error = "Kategori tidak bisa dihapus karena masih dipakai $dipakai pengaduan.";
    } else {
        try {
            $stmt = $db->prepare("DELETE FROM kategori WHERE id_kategori = ?");
            $stmt->execute([$delId]);
            $msg = "Kategori berhasil dihapus!";
        } catch (PDOException $e) {
            $error = "Gagal menghapus kategori. Coba lagi.";
        }
    }
}

$categories = $db->query("SELECT k.id_kategori, k.ket_kategori, COUNT(a.id_aspirasi) AS jml
                          FROM kategori k
                          LEFT JOIN aspirasi a ON a.id_kategori = k.id_kategori
                          GROUP BY k.id_kategori, k.ket_kategori
                          ORDER BY k.ket_kategori ASC")->fetchAll();

$totalKategori = count($categories);
$totalDipakai  = 0;
foreach ($categories as $c) { if ((int) $c['jml'] > 0) $totalDipakai++; }

$adaNotif = (!empty($msg) || !empty($error));

include 'header.php';
?>

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">

<style>
    .dash, #catModal {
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

    /* ---------- Notifikasi ---------- */
    .notif-wrap { position: relative; z-index: 3; margin-top: -3.2rem; }
    .dash .notif { margin: 0 0 1rem; border: 0; border-radius: 14px; padding: .85rem 1.1rem; font-size: .92rem; font-weight: 600; display: flex; align-items: center; gap: .7rem; box-shadow: 0 8px 20px rgba(3, 105, 161, .1); }
    .dash .notif.ok { background: var(--done-bg); color: #0C7A61; }
    .dash .notif.gagal { background: #FDE4E4; color: #A12626; }
    .dash .notif .btn-close { margin-left: auto; position: static; padding: .5rem; font-size: .7rem; }

    /* ---------- Daftar ---------- */
    .list-panel { position: relative; z-index: 3; background: #fff; border-radius: 20px; box-shadow: 0 10px 28px rgba(3, 105, 161, .12); overflow: hidden; }
    .list-panel.naik { margin-top: -3.2rem; }
    .list-head { padding: 1.3rem 1.5rem 1rem; }
    .list-head h2 { font-size: 1.12rem; font-weight: 800; margin: 0; letter-spacing: -.01em; }
    .list-head small { color: var(--muted); font-size: .84rem; }

    .item { display: grid; grid-template-columns: minmax(220px, 1.8fr) 170px 170px; align-items: center; gap: 1rem; padding: .9rem 1.5rem; border-top: 1px solid var(--line); transition: background .15s; }
    .item:not(.cols):hover { background: #F5FBFF; }
    .item.cols { background: var(--langit-100); border-top: 0; padding-top: .65rem; padding-bottom: .65rem; font-size: .8rem; color: var(--langit-800); font-weight: 700; }

    .who { display: flex; align-items: center; gap: .85rem; min-width: 0; }
    .ikon { width: 40px; height: 40px; border-radius: 12px; display: grid; place-items: center; font-size: .95rem; flex: none; }
    .who .nama { font-weight: 700; font-size: .95rem; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .who .kode { font-size: .8rem; color: var(--muted); }

    .chip { display: inline-flex; align-items: center; gap: .4rem; padding: .3rem .75rem; border-radius: 99px; font-size: .8rem; font-weight: 700; width: fit-content; }
    .chip::before { content: ''; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
    .s-dipakai { color: var(--langit-800); background: var(--langit-100); }
    .s-kosong { color: #5E6E7A; background: #E8EEF2; }

    .aksi { display: flex; gap: .45rem; }
    .btn-act { flex: 1; text-align: center; padding: .45rem 0; border: 0; border-radius: 10px; font-size: .84rem; font-weight: 700; text-decoration: none; transition: background .15s; }
    .btn-act.edit { background: var(--langit-100); color: var(--langit-600); }
    .btn-act.edit:hover { background: var(--langit-200); color: var(--langit-800); }
    .btn-act.hapus { background: #FDECEC; color: #C0392B; }
    .btn-act.hapus:hover { background: #F9D5D5; color: #A12626; }
    .btn-act.mati { background: #EEF2F5; color: #9AAAB6; cursor: not-allowed; }
    .btn-act:focus-visible { outline: 3px solid var(--langit-400); outline-offset: 2px; }

    .kosong-state { text-align: center; padding: 3rem 1rem 2.8rem; color: var(--muted); border-top: 1px solid var(--line); }
    .kosong-state i { font-size: 2rem; color: var(--langit-400); margin-bottom: .8rem; display: block; }
    .kosong-state b { display: block; color: var(--ink); margin-bottom: .2rem; }

    /* ---------- Modal ---------- */
    #catModal .modal-content { border: 0; border-radius: 22px; box-shadow: 0 24px 60px rgba(7, 89, 133, .28); }
    #catModal .modal-header { border: 0; padding: 1.5rem 1.6rem .4rem; }
    #catModal .modal-title { font-weight: 800; letter-spacing: -.01em; font-size: 1.25rem; }
    #catModal .modal-body { padding: .8rem 1.6rem .4rem; }
    #catModal .modal-footer { border: 0; padding: .8rem 1.6rem 1.5rem; gap: .5rem; }
    #catModal label.lbl { display: block; font-size: .82rem; font-weight: 600; color: var(--muted); margin-bottom: .35rem; }
    #catModal .form-control { border: 1px solid var(--line); border-radius: 12px; padding: .7rem .95rem; font-size: .92rem; color: var(--ink); background-color: #F7FCFF; box-shadow: none; }
    #catModal .form-control::placeholder { color: #93AEC0; }
    #catModal .form-control:focus { background-color: #fff; border-color: var(--langit-400); box-shadow: 0 0 0 4px rgba(56, 189, 248, .2); }
    #catModal .btn-batal { border: 0; border-radius: 12px; padding: .65rem 1.4rem; font-weight: 700; font-size: .92rem; background: var(--langit-100); color: var(--langit-600); }
    #catModal .btn-batal:hover { background: var(--langit-200); }
    #catModal .btn-simpan { border: 0; border-radius: 12px; padding: .65rem 1.6rem; font-weight: 700; font-size: .92rem; color: #fff; background: var(--langit-600); box-shadow: 0 4px 12px rgba(2, 132, 199, .32); }
    #catModal .btn-simpan:hover { background: var(--langit-800); }

    /* ---------- Responsif ---------- */
    @media (max-width: 991px) {
        .banner { padding: 1.7rem 1.4rem 5.4rem; }
        .banner h1 { font-size: 1.55rem; }
        .dash-inner { padding: 0 1rem; }
        .item.cols { display: none; }
        .item { grid-template-columns: 1fr auto; gap: .55rem 1rem; padding: 1rem 1.2rem; }
        .item .who { grid-column: 1; }
        .item .pakai { grid-column: 2; justify-self: end; }
        .item .aksi { grid-column: 1 / -1; }
        .btn-act { padding: .6rem 0; }
    }
    @media (max-width: 575px) {
        .banner-body > div:last-child { width: 100%; }
        .btn-banner { width: 100%; justify-content: center; }
    }
    @media (prefers-reduced-motion: reduce) {
        .btn-banner, .btn-act, .item { transition: none; }
        .btn-banner:hover { transform: none; }
    }
</style>

<div class="dash">

    <!-- Banner -->
    <div class="banner">
        <div class="banner-body">
            <div>
                <h1>Kategori sarpras</h1>
                <p>Atur jenis kerusakan yang bisa dipilih siswa saat membuat pengaduan.</p>
                <div class="pills">
                    <span class="pill">Total kategori <span class="n"><?= $totalKategori ?></span></span>
                    <span class="pill">Sudah dipakai <span class="n"><?= $totalDipakai ?></span></span>
                </div>
            </div>
            <div>
                <button type="button" class="btn-banner" data-bs-toggle="modal" data-bs-target="#catModal" onclick="prepareAdd()">
                    <i class="fa-solid fa-plus"></i> Tambah kategori
                </button>
            </div>
        </div>

        <svg class="gelombang" viewBox="0 0 1440 92" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0,48 C180,8 360,8 540,40 C720,72 900,80 1080,48 C1230,22 1350,22 1440,40 L1440,92 L0,92 Z" fill="#fff" fill-opacity=".22"/>
            <path d="M0,64 C200,28 420,34 640,60 C860,86 1060,80 1240,56 C1330,44 1390,44 1440,52 L1440,92 L0,92 Z" fill="#F0F9FF"/>
        </svg>
    </div>

    <div class="dash-inner">

        <?php if ($adaNotif): ?>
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

        <!-- Daftar kategori -->
        <div class="list-panel <?= $adaNotif ? '' : 'naik' ?>">
            <div class="list-head">
                <h2>Daftar kategori</h2>
                <small><?= $totalKategori ?> kategori tersedia</small>
            </div>

            <?php if (empty($categories)): ?>
                <div class="kosong-state">
                    <i class="fa-solid fa-tags"></i>
                    <b>Belum ada kategori</b>
                    Klik "Tambah kategori" untuk membuat yang pertama.
                </div>
            <?php else: ?>
                <div class="item cols" aria-hidden="true">
                    <div>Kategori</div><div>Pemakaian</div><div></div>
                </div>

                <?php
                $warnaIkon = [
                    ['#E0F2FE', '#075985'], ['#D6F3EA', '#0C7A61'], ['#FFF1CF', '#A97100'],
                    ['#E4E8FB', '#3D4FB0'], ['#DDF4F7', '#12788A'],
                ];
                foreach ($categories as $cat):
                    $jml = (int) $cat['jml'];
                    $w = $warnaIkon[abs(crc32($cat['ket_kategori'])) % count($warnaIkon)];
                ?>
                    <div class="item">
                        <div class="who">
                            <div class="ikon" style="background: <?= $w[0] ?>; color: <?= $w[1] ?>;"><i class="fa-solid fa-tag"></i></div>
                            <div style="min-width:0;">
                                <div class="nama"><?= htmlspecialchars($cat['ket_kategori']) ?></div>
                                <div class="kode">ID #<?= (int) $cat['id_kategori'] ?></div>
                            </div>
                        </div>
                        <div class="pakai">
                            <span class="chip <?= $jml > 0 ? 's-dipakai' : 's-kosong' ?>">
                                <?= $jml > 0 ? $jml . ' pengaduan' : 'Belum dipakai' ?>
                            </span>
                        </div>
                        <div class="aksi">
                            <button type="button" class="btn-act edit" data-bs-toggle="modal" data-bs-target="#catModal"
                                    data-id="<?= (int) $cat['id_kategori'] ?>"
                                    data-nama="<?= htmlspecialchars($cat['ket_kategori']) ?>"
                                    onclick="prepareEdit(this)">Edit</button>
                            <?php if ($jml > 0): ?>
                                <span class="btn-act mati" title="Tidak bisa dihapus karena masih dipakai <?= $jml ?> pengaduan" aria-disabled="true">Hapus</span>
                            <?php else: ?>
                                <a href="kategori?delete=<?= (int) $cat['id_kategori'] ?>" class="btn-act hapus"
                                   data-nama="<?= htmlspecialchars($cat['ket_kategori']) ?>"
                                   onclick="return confirm('Yakin ingin menghapus kategori ' + this.dataset.nama + '?')">Hapus</a>
                            <?php endif; ?>
                        </div>
                    </div>
                <?php endforeach; ?>
            <?php endif; ?>
        </div>

    </div>
</div>

<!-- Modal Tambah / Edit Kategori -->
<div class="modal fade" id="catModal" tabindex="-1" aria-labelledby="modalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <form method="POST">
                <div class="modal-header">
                    <h5 class="modal-title" id="modalTitle">Tambah kategori</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Tutup"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="action" id="formAction" value="add">
                    <input type="hidden" name="id_kategori" id="inputId" value="">
                    <div class="mb-3">
                        <label class="lbl" for="inputNama">Nama kategori</label>
                        <input type="text" name="ket_kategori" id="inputNama" class="form-control" required placeholder="Contoh: Fasilitas kelas">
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
    document.getElementById('modalTitle').innerText = 'Tambah kategori';
    document.getElementById('formAction').value = 'add';
    document.getElementById('inputId').value = '';
    document.getElementById('inputNama').value = '';
}

function prepareEdit(btn) {
    document.getElementById('modalTitle').innerText = 'Edit kategori';
    document.getElementById('formAction').value = 'edit';
    document.getElementById('inputId').value = btn.dataset.id;
    document.getElementById('inputNama').value = btn.dataset.nama;
}

document.getElementById('catModal').addEventListener('shown.bs.modal', function () {
    document.getElementById('inputNama').focus();
});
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
