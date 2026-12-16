<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/auth.php';
require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

$user = verifyAuth('siswa');
$nis = $user['nis'];
$database = new Database();
$db = $database->getConnection();

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'GET') {
    $stmt = $db->prepare("SELECT a.*, k.ket_kategori FROM aspirasi a
        JOIN kategori k ON a.id_kategori = k.id_kategori
        WHERE a.nis = ? ORDER BY a.tanggal DESC");
    $stmt->execute([$nis]);
    $list = $stmt->fetchAll();
    sendResponse(true, "Daftar pengaduan berhasil dimuat", $list, 200);
}
else if ($method === 'POST') {
    $id_kategori = $_POST['id_kategori'] ?? null;
    $lokasi = $_POST['lokasi'] ?? null;
    $keterangan = $_POST['keterangan'] ?? null;

    if (empty($id_kategori) || empty($lokasi) || empty($keterangan)) {
        sendResponse(false, "Kategori, lokasi, dan keterangan wajib diisi", null, 400);
    }

    $fotoPath = null;
    if (isset($_FILES['foto']) && $_FILES['foto']['error'] !== UPLOAD_ERR_NO_FILE) {
        if ($_FILES['foto']['error'] !== UPLOAD_ERR_OK) {
            $errCode = $_FILES['foto']['error'];
            sendResponse(false, "Gagal mengunggah foto (Kode error PHP: $errCode)", null, 400);
        }

        $fileTmpPath = $_FILES['foto']['tmp_name'];
        $fileName = $_FILES['foto']['name'];
        $fileExtension = strtolower(pathinfo($fileName, PATHINFO_EXTENSION));

        $allowedExtensions = ['jpg', 'jpeg', 'png', 'webp'];
        if (!in_array($fileExtension, $allowedExtensions)) {
            sendResponse(false, "Format foto tidak valid (hanya jpg, jpeg, png, webp)", null, 400);
        }

        if ($_FILES['foto']['size'] > 40 * 1024 * 1024) {
            sendResponse(false, "Ukuran foto maksimal 40MB", null, 400);
        }

        $newFileName = md5(time() . $fileName) . '.' . $fileExtension;
        $uploadFileDir = __DIR__ . '/../../uploads/';

        if (!is_dir($uploadFileDir)) {
            @mkdir($uploadFileDir, 0777, true);
        }

        $dest_path = $uploadFileDir . $newFileName;
        if (move_uploaded_file($fileTmpPath, $dest_path)) {
            $fotoPath = 'uploads/' . $newFileName;
        } else {
            sendResponse(false, "Gagal memindahkan file yang diunggah ke server", null, 500);
        }
    }

    $stmt = $db->prepare("INSERT INTO aspirasi (nis, id_kategori, lokasi, keterangan, foto, status) VALUES (?, ?, ?, ?, ?, 'Menunggu')");
    $executed = $stmt->execute([$nis, $id_kategori, $lokasi, $keterangan, $fotoPath]);

    if ($executed) {
        $id_aspirasi = $db->lastInsertId();
        // Insert initial history
        $stmtHistory = $db->prepare("INSERT INTO riwayat_status (id_aspirasi, status, catatan) VALUES (?, 'Menunggu', 'Pengaduan berhasil dibuat dan menunggu verifikasi admin')");
        $stmtHistory->execute([$id_aspirasi]);

        sendResponse(true, "Pengaduan berhasil dikirim", ["id_aspirasi" => $id_aspirasi], 201);
    } else {
        sendResponse(false, "Gagal mengirim pengaduan", null, 500);
    }
} else {
    sendResponse(false, "Method not allowed", null, 405);
}
?>