<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, "Method not allowed", null, 405);
}

$user = verifyAuth('siswa');
$nis = $user['nis'];

$database = new Database();
$db = $database->getConnection();

// Count total, menunggu, diproses, selesai
$stmt = $db->prepare("SELECT
    COUNT(*) as total,
    SUM(CASE WHEN status = 'Menunggu' THEN 1 ELSE 0 END) as menunggu,
    SUM(CASE WHEN status = 'Diproses' THEN 1 ELSE 0 END) as diproses,
    SUM(CASE WHEN status = 'Selesai' THEN 1 ELSE 0 END) as selesai
    FROM aspirasi WHERE nis = ?");
$stmt->execute([$nis]);
$stats = $stmt->fetch();

// Get recent pengaduan
$stmt = $db->prepare("SELECT a.*, k.ket_kategori FROM aspirasi a
    JOIN kategori k ON a.id_kategori = k.id_kategori
    WHERE a.nis = ? ORDER BY a.tanggal DESC LIMIT 5");
$stmt->execute([$nis]);
$recent = $stmt->fetchAll();

sendResponse(true, "Dashboard siswa berhasil dimuat", [
    "siswa" => $user,
    "statistik" => [
        "total" => intval($stats['total'] ?? 0),
        "menunggu" => intval($stats['menunggu'] ?? 0),
        "diproses" => intval($stats['diproses'] ?? 0),
        "selesai" => intval($stats['selesai'] ?? 0)
    ],
    "pengaduan_terbaru" => $recent
], 200);
?>