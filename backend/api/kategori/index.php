<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../utils/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, "Method not allowed", null, 405);
}

$database = new Database();
$db = $database->getConnection();

$stmt = $db->prepare("SELECT * FROM kategori ORDER BY id_kategori ASC");
$stmt->execute();
$kategori = $stmt->fetchAll();

sendResponse(true, "Daftar kategori berhasil dimuat", $kategori, 200);
?>