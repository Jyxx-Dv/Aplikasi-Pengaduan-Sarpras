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

include 'header.php';
?>

<div class="container-fluid py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-primary mb-1">Persetujuan Registrasi Siswa</h3>
            <p class="text-muted mb-0">Verifikasi pendaftaran akun baru siswa sebelum diberikan akses login.</p>
        </div>
        <div class="btn-group" role="group">
            <a href="registrasi?status=PENDING" class="btn btn-outline-primary <?= $statusFilter === 'PENDING' ? 'active' : '' ?>">
                Menunggu (PENDING)
            </a>
            <a href="registrasi?status=APPROVED" class="btn btn-outline-success <?= $statusFilter === 'APPROVED' ? 'active' : '' ?>">
                Disetujui
            </a>
            <a href="registrasi?status=REJECTED" class="btn btn-outline-danger <?= $statusFilter === 'REJECTED' ? 'active' : '' ?>">
                Ditolak
            </a>
        </div>
    </div>

    <?php if (!empty($msg)): ?>
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fa-solid fa-circle-check me-2"></i><?= htmlspecialchars($msg) ?>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    <?php endif; ?>

    <?php if (!empty($error)): ?>
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="fa-solid fa-circle-exclamation me-2"></i><?= htmlspecialchars($error) ?>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    <?php endif; ?>

    <div class="card shadow-sm border-0 rounded-4">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th class="ps-4">Tanggal Daftar</th>
                            <th>NIS</th>
                            <th>Nama Siswa</th>
                            <th>Kelas</th>
                            <th>Identitas Perangkat (Device Hash)</th>
                            <th>Status</th>
                            <th class="text-end pe-4">Aksi</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php if (empty($pendaftar)): ?>
                            <tr>
                                <td colspan="7" class="text-center py-5 text-muted">
                                    <i class="fa-solid fa-folder-open fs-2 mb-2 d-block"></i>
                                    Tidak ada data pendaftaran dengan status <b><?= htmlspecialchars($statusFilter) ?></b>.
                                </td>
                            </tr>
                        <?php else: ?>
                            <?php foreach ($pendaftar as $p): ?>
                                <tr>
                                    <td class="ps-4 small text-muted"><?= htmlspecialchars($p['registered_at'] ?? '-') ?></td>
                                    <td class="fw-bold"><?= htmlspecialchars($p['nis']) ?></td>
                                    <td><?= htmlspecialchars($p['nama_siswa']) ?></td>
                                    <td><span class="badge bg-secondary"><?= htmlspecialchars($p['kelas']) ?></span></td>
                                    <td>
                                        <code class="small text-break"><?= htmlspecialchars(substr($p['device_hash'] ?? 'Belum ada', 0, 16)) ?>...</code>
                                    </td>
                                    <td>
                                        <?php if ($p['status_registrasi'] === 'PENDING'): ?>
                                            <span class="badge bg-warning text-dark">Menunggu Persetujuan</span>
                                        <?php elseif ($p['status_registrasi'] === 'APPROVED'): ?>
                                            <span class="badge bg-success">Disetujui</span>
                                        <?php else: ?>
                                            <span class="badge bg-danger">Ditolak</span>
                                        <?php endif; ?>
                                    </td>
                                    <td class="text-end pe-4">
                                        <?php if ($p['status_registrasi'] === 'PENDING'): ?>
                                            <form method="POST" class="d-inline">
                                                <input type="hidden" name="action" value="approve">
                                                <input type="hidden" name="nis" value="<?= htmlspecialchars($p['nis']) ?>">
                                                <button type="submit" class="btn btn-sm btn-success rounded-3 me-1" onclick="return confirm('Setujui pendaftaran siswa ini?')">
                                                    <i class="fa-solid fa-check me-1"></i> Terima
                                                </button>
                                            </form>
                                            <button type="button" class="btn btn-sm btn-outline-danger rounded-3" data-bs-toggle="modal" data-bs-target="#rejectModal<?= $p['nis'] ?>">
                                                <i class="fa-solid fa-xmark me-1"></i> Tolak
                                            </button>

                                            <!-- Modal Penolakan -->
                                            <div class="modal fade text-start" id="rejectModal<?= $p['nis'] ?>" tabindex="-1">
                                                <div class="modal-dialog modal-dialog-centered">
                                                    <div class="modal-content">
                                                        <form method="POST">
                                                            <input type="hidden" name="action" value="reject">
                                                            <input type="hidden" name="nis" value="<?= htmlspecialchars($p['nis']) ?>">
                                                            <div class="modal-header">
                                                                <h5 class="modal-title fw-bold text-danger">Tolak Registrasi Siswa</h5>
                                                                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                                            </div>
                                                            <div class="modal-body">
                                                                <p class="small text-muted mb-2">Masukkan alasan penolakan untuk siswa <b><?= htmlspecialchars($p['nama_siswa']) ?></b> (NIS: <?= htmlspecialchars($p['nis']) ?>):</p>
                                                                <textarea name="alasan" class="form-control" rows="3" placeholder="Contoh: NIS tidak terdaftar di buku induk sekolah" required></textarea>
                                                            </div>
                                                            <div class="modal-footer">
                                                                <button type="button" class="btn btn-light" data-bs-dismiss="modal">Batal</button>
                                                                <button type="submit" class="btn btn-danger">Tolak Registrasi</button>
                                                            </div>
                                                        </form>
                                                    </div>
                                                </div>
                                            </div>
                                        <?php else: ?>
                                            <span class="small text-muted">-</span>
                                        <?php endif; ?>
                                    </td>
                                </tr>
                            <?php endforeach; ?>
                        <?php endif; ?>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<?php include 'footer.php'; ?>
