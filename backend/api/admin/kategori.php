<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

$admin = verifyAuth('admin');
$database = new Database();
$db = $database->getConnection();

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'GET') {
    $stmt = $db->prepare("SELECT * FROM kategori ORDER BY id_kategori ASC");
    $stmt->execute();
    $list = $stmt->fetchAll();
    sendResponse(true, "Daftar kategori berhasil dimuat", $list, 200);
}
else if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $ket_kategori = $data['ket_kategori'] ?? null;

    if (empty($ket_kategori)) {
        sendResponse(false, "Nama kategori wajib diisi", null, 400);
    }

    $stmt = $db->prepare("INSERT INTO kategori (ket_kategori) VALUES (?)");
    if ($stmt->execute([$ket_kategori])) {
        sendResponse(true, "Kategori berhasil ditambahkan", ["id_kategori" => $db->lastInsertId()], 201);
    } else {
        sendResponse(false, "Gagal menambahkan kategori", null, 500);
    }
}
else if ($method === 'PUT') {
    $data = json_decode(file_get_contents("php://input"), true);
    $id_kategori = $data['id_kategori'] ?? null;
    $ket_kategori = $data['ket_kategori'] ?? null;

    if (!$id_kategori || empty($ket_kategori)) {
        sendResponse(false, "ID Kategori dan nama kategori wajib diisi", null, 400);
    }

    $stmt = $db->prepare("UPDATE kategori SET ket_kategori = ? WHERE id_kategori = ?");
    if ($stmt->execute([$ket_kategori, $id_kategori])) {
        sendResponse(true, "Kategori berhasil diperbarui", null, 200);
    } else {
        sendResponse(false, "Gagal memperbarui kategori", null, 500);
    }
}
else if ($method === 'DELETE') {
    $id_kategori = $_GET['id_kategori'] ?? null;

    if (!$id_kategori) {
        sendResponse(false, "ID Kategori wajib disertakan", null, 400);
    }

    try {
        $stmt = $db->prepare("DELETE FROM kategori WHERE id_kategori = ?");
        if ($stmt->execute([$id_kategori])) {
            sendResponse(true, "Kategori berhasil dihapus", null, 200);
        } else {
            sendResponse(false, "Gagal menghapus kategori", null, 500);
        }
    } catch (PDOException $e) {
        sendResponse(false, "Kategori tidak dapat dihapus karena masih digunakan dalam pengaduan", null, 400);
    }
} else {
    sendResponse(false, "Method not allowed", null, 405);
}
?>