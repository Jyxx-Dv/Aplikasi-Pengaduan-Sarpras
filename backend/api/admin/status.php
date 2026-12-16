<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: PUT");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

$admin = verifyAuth('admin');
$id_admin = $admin['id_admin'];

$data = json_decode(file_get_contents("php://input"), true);
$id_aspirasi = $data['id_aspirasi'] ?? null;
$status = $data['status'] ?? null;
$catatan = $data['catatan'] ?? "Status pengaduan diperbarui menjadi $status";

if (!$id_aspirasi || !$status) {
    sendResponse(false, "ID Aspirasi dan status wajib diisi", null, 400);
}

$validStatuses = ['Menunggu', 'Diproses', 'Selesai'];
if (!in_array($status, $validStatuses)) {
    sendResponse(false, "Status tidak valid", null, 400);
}

$database = new Database();
$db = $database->getConnection();

// Check current status
$stmtCheck = $db->prepare("SELECT status FROM aspirasi WHERE id_aspirasi = ?");
$stmtCheck->execute([$id_aspirasi]);
$current = $stmtCheck->fetch();

if (!$current) {
    sendResponse(false, "Pengaduan tidak ditemukan", null, 404);
}

if ($current['status'] === 'Selesai') {
    sendResponse(false, "Pengaduan sudah berstatus Selesai dan tidak dapat diubah lagi", null, 400);
}

$stmt = $db->prepare("UPDATE aspirasi SET status = ? WHERE id_aspirasi = ?");
$updated = $stmt->execute([$status, $id_aspirasi]);

if ($updated) {
    // Insert history
    $stmtHistory = $db->prepare("INSERT INTO riwayat_status (id_aspirasi, status, catatan, id_admin) VALUES (?, ?, ?, ?)");
    $stmtHistory->execute([$id_aspirasi, $status, $catatan, $id_admin]);

    sendResponse(true, "Status pengaduan berhasil diperbarui", null, 200);
} else {
    sendResponse(false, "Gagal memperbarui status pengaduan", null, 500);
}
?>