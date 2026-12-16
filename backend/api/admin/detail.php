<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

$admin = verifyAuth('admin');
$id_aspirasi = $_GET['id_aspirasi'] ?? null;

if (!$id_aspirasi) {
    sendResponse(false, "ID Aspirasi wajib disertakan", null, 400);
}

$database = new Database();
$db = $database->getConnection();

$stmt = $db->prepare("SELECT a.*, k.ket_kategori, s.nama_siswa, s.kelas FROM aspirasi a
    JOIN kategori k ON a.id_kategori = k.id_kategori
    JOIN siswa s ON a.nis = s.nis
    WHERE a.id_aspirasi = ?");
$stmt->execute([$id_aspirasi]);
$pengaduan = $stmt->fetch();

if (!$pengaduan) {
    sendResponse(false, "Pengaduan tidak ditemukan", null, 404);
}

$stmtHistory = $db->prepare("SELECT r.*, ad.username as admin_username FROM riwayat_status r
    LEFT JOIN admin ad ON r.id_admin = ad.id_admin
    WHERE r.id_aspirasi = ? ORDER BY r.tanggal ASC");
$stmtHistory->execute([$id_aspirasi]);
$riwayat = $stmtHistory->fetchAll();

sendResponse(true, "Detail pengaduan admin berhasil dimuat", [
    "pengaduan" => $pengaduan,
    "riwayat" => $riwayat
], 200);
?>