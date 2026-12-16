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

$stmt = $db->prepare("SELECT a.*, k.ket_kategori FROM aspirasi a
    JOIN kategori k ON a.id_kategori = k.id_kategori
    WHERE a.nis = ? AND a.status = 'Selesai' ORDER BY a.updated_at DESC");
$stmt->execute([$nis]);
$list = $stmt->fetchAll();

sendResponse(true, "Histori pengaduan selesai berhasil dimuat", $list, 200);
?>