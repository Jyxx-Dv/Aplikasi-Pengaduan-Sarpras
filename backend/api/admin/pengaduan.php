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

$status = $_GET['status'] ?? null;
$nis = $_GET['nis'] ?? null;
$id_kategori = $_GET['id_kategori'] ?? null;
$tanggal = $_GET['tanggal'] ?? null;

$query = "SELECT a.*, k.ket_kategori, s.nama_siswa, s.kelas FROM aspirasi a
    JOIN kategori k ON a.id_kategori = k.id_kategori
    JOIN siswa s ON a.nis = s.nis WHERE 1=1";
$params = [];

if (!empty($status)) {
    $query .= " AND a.status = ?";
    $params[] = $status;
}
if (!empty($nis)) {
    $query .= " AND a.nis LIKE ?";
    $params[] = "%$nis%";
}
if (!empty($id_kategori)) {
    $query .= " AND a.id_kategori = ?";
    $params[] = $id_kategori;
}
if (!empty($tanggal)) {
    $query .= " AND DATE(a.tanggal) = ?";
    $params[] = $tanggal;
}

$query .= " ORDER BY a.tanggal DESC";

$stmt = $db->prepare($query);
$stmt->execute($params);
$list = $stmt->fetchAll();

sendResponse(true, "Daftar pengaduan admin berhasil dimuat", $list, 200);
?>