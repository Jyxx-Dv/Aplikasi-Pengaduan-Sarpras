<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

require_once __DIR__ . '/../../utils/response.php';
require_once __DIR__ . '/../../config/database.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, "Method not allowed", null, 405);
}

$rawInput = file_get_contents('php://input');
$data = json_decode($rawInput, true);

$nis = trim($data['nis'] ?? $_POST['nis'] ?? '');
$nama = trim($data['nama_siswa'] ?? $_POST['nama_siswa'] ?? '');
$kelas = trim($data['kelas'] ?? $_POST['kelas'] ?? '');
$password = $data['password'] ?? $_POST['password'] ?? '';
$androidId = trim($data['android_id'] ?? $_POST['android_id'] ?? '');

if (empty($nis) || empty($nama) || empty($kelas) || empty($password) || empty($androidId)) {
    sendResponse(false, "NIS, Nama, Kelas, Password, dan Identitas Perangkat (Android ID) wajib diisi", null, 400);
}

$deviceHash = hash('sha256', $androidId);

$database = new Database();
$db = $database->getConnection();

try {
    $db->beginTransaction();

    // 1. Cek NIS terdaftar
    $stmtCekNis = $db->prepare("SELECT nis FROM siswa WHERE nis = ?");
    $stmtCekNis->execute([$nis]);
    if ($stmtCekNis->fetch()) {
        $db->rollBack();
        sendResponse(false, "NIS $nis sudah terdaftar dalam sistem", null, 400);
    }

    // 2. Cek 1 HP = 1 Registrasi (Device Constraint)
    $stmtCekDev = $db->prepare("SELECT nis_terdaftar FROM device_registrations WHERE device_hash = ?");
    $stmtCekDev->execute([$deviceHash]);
    $existingReg = $stmtCekDev->fetch();
    if ($existingReg) {
        $db->rollBack();
        sendResponse(false, "Perangkat HP ini sudah pernah digunakan untuk mendaftarkan akun siswa lain (NIS: {$existingReg['nis_terdaftar']}). 1 HP hanya boleh mendaftarkan 1 akun.", null, 400);
    }

    // 3. Simpan data siswa dengan status PENDING dan belum aktif
    $hashedPassword = password_hash($password, PASSWORD_DEFAULT);
    $stmtInsertSiswa = $db->prepare("INSERT INTO siswa (nis, nama_siswa, kelas, password, aktif, status_registrasi, device_hash, registered_at) VALUES (?, ?, ?, ?, 0, 'PENDING', ?, NOW())");
    $stmtInsertSiswa->execute([$nis, $nama, $kelas, $hashedPassword, $deviceHash]);

    // 4. Catat pendaftaran perangkat
    $stmtInsertDev = $db->prepare("INSERT INTO device_registrations (device_hash, nis_terdaftar) VALUES (?, ?)");
    $stmtInsertDev->execute([$deviceHash, $nis]);

    // 5. Audit Log
    $stmtLog = $db->prepare("INSERT INTO device_history_log (nis, aksi, new_device_hash, alasan) VALUES (?, 'REGISTRASI', ?, 'Siswa melakukan pendaftaran mandiri dari HP')");
    $stmtLog->execute([$nis, $deviceHash]);

    $db->commit();

    sendResponse(true, "Registrasi berhasil dikirim. Silakan tunggu persetujuan admin sebelum login.", [
        "nis" => $nis,
        "status_registrasi" => "PENDING"
    ], 201);

} catch (Exception $e) {
    if ($db->inTransaction()) {
        $db->rollBack();
    }
    error_log("Register Error: " . $e->getMessage());
    sendResponse(false, "Terjadi kesalahan saat memproses registrasi.", null, 500);
}
?>
