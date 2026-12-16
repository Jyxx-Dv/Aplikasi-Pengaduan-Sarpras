<?php
header("Content-Type: application/json; charset=UTF-8");
require_once __DIR__ . '/../config/database.php';

try {
    $database = new Database();
    $db = $database->getConnection();

    $passSiswa = password_hash('siswa123', PASSWORD_DEFAULT);
    $passAdmin = password_hash('admin123', PASSWORD_DEFAULT);

    // Update or Insert Siswa 12345
    $stmt = $db->prepare("SELECT * FROM siswa WHERE nis = '12345'");
    $stmt->execute();
    if ($stmt->fetch()) {
        $up = $db->prepare("UPDATE siswa SET password = ?, nama_siswa = 'Budi Santoso', kelas = 'XII PPLG 1', aktif = 1 WHERE nis = '12345'");
        $up->execute([$passSiswa]);
    } else {
        $in = $db->prepare("INSERT INTO siswa (nis, nama_siswa, kelas, password, aktif) VALUES ('12345', 'Budi Santoso', 'XII PPLG 1', ?, 1)");
        $in->execute([$passSiswa]);
    }

    // Update or Insert Admin admin
    $stmt = $db->prepare("SELECT * FROM admin WHERE username = 'admin'");
    $stmt->execute();
    if ($stmt->fetch()) {
        $up = $db->prepare("UPDATE admin SET password = ?, aktif = 1 WHERE username = 'admin'");
        $up->execute([$passAdmin]);
    } else {
        $in = $db->prepare("INSERT INTO admin (username, password, aktif) VALUES ('admin', ?, 1)");
        $in->execute([$passAdmin]);
    }

    echo json_encode(["status" => true, "message" => "Database seeded successfully with hashed passwords!"]);
} catch (Exception $e) {
    echo json_encode(["status" => false, "message" => $e->getMessage()]);
}
?>
