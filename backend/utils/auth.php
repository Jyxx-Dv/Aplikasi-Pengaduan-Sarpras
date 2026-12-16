<?php
require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/response.php';

function getBearerToken() {
    $headers = null;
    if (isset($_SERVER['Authorization'])) {
        $headers = trim($_SERVER["Authorization"]);
    } else if (isset($_SERVER['HTTP_AUTHORIZATION'])) {
        $headers = trim($_SERVER["HTTP_AUTHORIZATION"]);
    } else if (function_exists('apache_request_headers')) {
        $request_headers = apache_request_headers();
        $request_headers = array_combine(array_map('ucwords', array_keys($request_headers)), array_values($request_headers));
        if (isset($request_headers['Authorization'])) {
            $headers = trim($request_headers['Authorization']);
        }
    }

    if (!empty($headers)) {
        if (preg_match('/Bearer\s(\S+)/', $headers, $matches)) {
            return $matches[1];
        }
    }
    return null;
}

function verifyAuth($requiredRole = null) {
    $token = getBearerToken();
    if (!$token) {
        sendResponse(false, "Unauthorized: Token not provided", null, 401);
    }

    // Token format: base64(id_or_nis:role:timestamp)
    $decoded = base64_decode($token);
    $parts = explode(':', $decoded);

    if (count($parts) < 2) {
        sendResponse(false, "Unauthorized: Invalid token", null, 401);
    }

    $identifier = $parts[0]; // nis or id_admin
    $role = $parts[1]; // 'siswa' or 'admin'

    if ($requiredRole && $role !== $requiredRole) {
        sendResponse(false, "Forbidden: Access denied for role '$role'", null, 403);
    }

    $database = new Database();
    $db = $database->getConnection();

    if ($role === 'siswa') {
        try {
            $stmt = $db->prepare("SELECT nis, nama_siswa, kelas, active_token FROM siswa WHERE nis = ?");
            $stmt->execute([$identifier]);
            $user = $stmt->fetch();
            if (!$user) {
                sendResponse(false, "Unauthorized: User not found", null, 401);
            }
            // Enforce Single Active Session
            if (!empty($user['active_token']) && $user['active_token'] !== $token) {
                sendResponse(false, "Sesi Anda telah berakhir karena akun ini telah login di perangkat lain", null, 401);
            }
        } catch (PDOException $e) {
            $stmt = $db->prepare("SELECT nis, nama_siswa, kelas FROM siswa WHERE nis = ?");
            $stmt->execute([$identifier]);
            $user = $stmt->fetch();
            if (!$user) {
                sendResponse(false, "Unauthorized: User not found", null, 401);
            }
        }
        $user['role'] = 'siswa';
        return $user;
    } else if ($role === 'admin') {
        try {
            $stmt = $db->prepare("SELECT id_admin, username, active_token FROM admin WHERE id_admin = ?");
            $stmt->execute([$identifier]);
            $user = $stmt->fetch();
            if (!$user) {
                sendResponse(false, "Unauthorized: Admin not found", null, 401);
            }
            // Enforce Single Active Session
            if (!empty($user['active_token']) && $user['active_token'] !== $token) {
                sendResponse(false, "Sesi Anda telah berakhir karena akun ini telah login di perangkat lain", null, 401);
            }
        } catch (PDOException $e) {
            $stmt = $db->prepare("SELECT id_admin, username FROM admin WHERE id_admin = ?");
            $stmt->execute([$identifier]);
            $user = $stmt->fetch();
            if (!$user) {
                sendResponse(false, "Unauthorized: Admin not found", null, 401);
            }
        }
        $user['role'] = 'admin';
        return $user;
    } else {
        sendResponse(false, "Unauthorized: Invalid role", null, 401);
    }
}
?>
