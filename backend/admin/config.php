<?php
if (session_status() === PHP_SESSION_NONE) {
    ini_set('session.use_strict_mode', '1');
    ini_set('session.cookie_httponly', '1');
    if (isset($_SERVER['HTTPS']) && $_SERVER['HTTPS'] === 'on') {
        ini_set('session.cookie_secure', '1');
    }
    ini_set('session.cookie_samesite', 'Lax');
    session_start();
}

require_once __DIR__ . '/../config/database.php';

define('NAMA_SEKOLAH', 'SMK Negeri 3 Manado');
define('LOGO_SEKOLAH', 'assets/logo_smk3.png');

function getAdminDb() {
    $database = new Database();
    $db = $database->getConnection();
    try {
        @$db->exec("ALTER TABLE siswa ADD COLUMN status_registrasi ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'APPROVED'");
        @$db->exec("ALTER TABLE siswa ADD COLUMN alasan_penolakan TEXT DEFAULT NULL");
        @$db->exec("ALTER TABLE siswa ADD COLUMN device_hash VARCHAR(64) DEFAULT NULL");
        @$db->exec("ALTER TABLE siswa ADD COLUMN registered_at DATETIME DEFAULT CURRENT_TIMESTAMP");
        @$db->exec("ALTER TABLE siswa ADD COLUMN device_bound_at DATETIME DEFAULT NULL");
        @$db->exec("ALTER TABLE siswa ADD COLUMN active_token VARCHAR(255) DEFAULT NULL");
        @$db->exec("ALTER TABLE admin ADD COLUMN active_token VARCHAR(255) DEFAULT NULL");

        @$db->exec("CREATE TABLE IF NOT EXISTS device_registrations (
            id INT AUTO_INCREMENT PRIMARY KEY,
            device_hash VARCHAR(64) NOT NULL UNIQUE,
            nis_terdaftar VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
            CONSTRAINT fk_dev_reg_siswa FOREIGN KEY (nis_terdaftar) REFERENCES siswa(nis) ON DELETE CASCADE ON UPDATE CASCADE
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci");

        @$db->exec("CREATE TABLE IF NOT EXISTS device_history_log (
            id INT AUTO_INCREMENT PRIMARY KEY,
            nis VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
            id_admin INT DEFAULT NULL,
            aksi ENUM('REGISTRASI', 'APPROVE', 'REJECT', 'BIND_DEVICE', 'RESET_DEVICE', 'TRANSFER_DEVICE') NOT NULL,
            old_device_hash VARCHAR(64) DEFAULT NULL,
            new_device_hash VARCHAR(64) DEFAULT NULL,
            alasan TEXT DEFAULT NULL,
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
            CONSTRAINT fk_dev_hist_siswa FOREIGN KEY (nis) REFERENCES siswa(nis) ON DELETE CASCADE ON UPDATE CASCADE,
            CONSTRAINT fk_dev_hist_admin FOREIGN KEY (id_admin) REFERENCES admin(id_admin) ON DELETE SET NULL ON UPDATE CASCADE
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci");
    } catch (Exception $e) {}
    return $db;
}

function checkAdminAuth() {
    if (!isset($_SESSION['admin_id'])) {
        header("Location: index");
        exit();
    }

    // Verify Single Active Session for Admin
    try {
        $db = getAdminDb();
        $stmt = $db->prepare("SELECT active_token FROM admin WHERE id_admin = ? LIMIT 1");
        $stmt->execute([$_SESSION['admin_id']]);
        $admin = $stmt->fetch();
        if ($admin && !empty($admin['active_token']) && isset($_SESSION['active_token']) && $admin['active_token'] !== $_SESSION['active_token']) {
            session_destroy();
            header("Location: index?error=session_expired");
            exit();
        }
    } catch (Exception $e) {
        // ignore if active_token column not yet migrated
    }
}

function getCsrfToken() {
    if (empty($_SESSION['csrf_token'])) {
        $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['csrf_token'];
}

function verifyCsrfToken($token) {
    return isset($_SESSION['csrf_token']) && hash_equals($_SESSION['csrf_token'], $token ?? '');
}
?>
