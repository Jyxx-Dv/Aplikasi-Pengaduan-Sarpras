<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

$admin = verifyAuth('admin');
$database = new Database();
$db = $database->getConnection();

$stmt = $db->prepare("SELECT
    (SELECT COUNT(*) FROM aspirasi) as total_aspirasi,
    (SELECT COUNT(*) FROM aspirasi WHERE status = 'Menunggu') as menunggu,
    (SELECT COUNT(*) FROM aspirasi WHERE status = 'Diproses') as diproses,
    (SELECT COUNT(*) FROM aspirasi WHERE status = 'Selesai') as selesai,
    (SELECT COUNT(*) FROM siswa) as total_siswa,
    (SELECT COUNT(*) FROM kategori) as total_kategori");
$stmt->execute();
$stats = $stmt->fetch();

$stmtRecent = $db->prepare("SELECT a.*, k.ket_kategori, s.nama_siswa, s.kelas FROM aspirasi a
    JOIN kategori k ON a.id_kategori = k.id_kategori
    JOIN siswa s ON a.nis = s.nis
    ORDER BY a.tanggal DESC LIMIT 10");
$stmtRecent->execute();
$recent = $stmtRecent->fetchAll();

sendResponse(true, "Dashboard admin berhasil dimuat", [
    "admin" => $admin,
    "statistik" => [
        "total_aspirasi" => intval($stats['total_aspirasi'] ?? 0),
        "menunggu" => intval($stats['menunggu'] ?? 0),
        "diproses" => intval($stats['diproses'] ?? 0),
        "selesai" => intval($stats['selesai'] ?? 0),
        "total_siswa" => intval($stats['total_siswa'] ?? 0),
        "total_kategori" => intval($stats['total_kategori'] ?? 0)
    ],
    "pengaduan_terbaru" => $recent
], 200);
?>