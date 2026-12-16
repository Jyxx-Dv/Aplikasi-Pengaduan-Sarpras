<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, PUT");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

$user = verifyAuth('siswa');
$nis = $user['nis'];

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST' || $method === 'PUT') {
    $rawInput = file_get_contents('php://input');
    $data = json_decode($rawInput, true);

    $id_aspirasi = $data['id_aspirasi'] ?? $_POST['id_aspirasi'] ?? null;
    $feedback = trim($data['feedback'] ?? $_POST['feedback'] ?? '');

    if (!$id_aspirasi || empty($feedback)) {
        sendResponse(false, "ID Pengaduan dan Umpan Balik wajib diisi", null, 400);
    }

    $database = new Database();
    $db = $database->getConnection();

    // Cek pengaduan milik siswa ini
    $stmtCheck = $db->prepare("SELECT status FROM aspirasi WHERE id_aspirasi = ? AND nis = ?");
    $stmtCheck->execute([$id_aspirasi, $nis]);
    $aspirasi = $stmtCheck->fetch();

    if (!$aspirasi) {
        sendResponse(false, "Pengaduan tidak ditemukan atau bukan milik Anda", null, 404);
    }

    if ($aspirasi['status'] !== 'Selesai') {
        sendResponse(false, "Umpan balik hanya dapat diberikan untuk pengaduan yang berstatus 'Selesai'", null, 400);
    }

    $stmtUpdate = $db->prepare("UPDATE aspirasi SET feedback = ? WHERE id_aspirasi = ?");
    $executed = $stmtUpdate->execute([$feedback, $id_aspirasi]);

    if ($executed) {
        sendResponse(true, "Terima kasih! Umpan balik Anda berhasil disimpan.", null, 200);
    } else {
        sendResponse(false, "Gagal menyimpan umpan balik.", null, 500);
    }
} else {
    sendResponse(false, "Method not allowed", null, 405);
}
?>
