<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: PUT");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

$admin = verifyAuth('admin');
$data = json_decode(file_get_contents("php://input"), true);

$id_aspirasi = $data['id_aspirasi'] ?? null;
$feedback = $data['feedback'] ?? null;

if (!$id_aspirasi || empty($feedback)) {
    sendResponse(false, "ID Aspirasi dan feedback wajib diisi", null, 400);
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
    sendResponse(false, "Pengaduan sudah Selesai, feedback tidak dapat diubah lagi", null, 400);
}

$stmt = $db->prepare("UPDATE aspirasi SET feedback = ? WHERE id_aspirasi = ?");
$updated = $stmt->execute([$feedback, $id_aspirasi]);

if ($updated) {
    sendResponse(true, "Feedback berhasil dikirim", null, 200);
} else {
    sendResponse(false, "Gagal mengirim feedback", null, 500);
}
?>