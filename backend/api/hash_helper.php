<?php
header("Content-Type: application/json; charset=UTF-8");
$pass = $_GET['pass'] ?? 'siswa123';
$hash = password_hash($pass, PASSWORD_DEFAULT);
echo json_encode([
    "input_password" => $pass,
    "secure_random_hash" => $hash,
    "instructions" => "Salin nilai secure_random_hash ini ke kolom password di tabel database phpMyAdmin."
], JSON_PRETTY_PRINT);
?>
