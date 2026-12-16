<?php
require_once __DIR__ . '/../utils/response.php';

class Database {
    private $host = "localhost";
    private $db_name = "db_pengaduan_sekolah";
    private $username = "root";
    private $password = "";
    public $conn;

    public function getConnection() {
        $this->conn = null;
        try {
            $this->conn = new PDO(
                "mysql:host=" . $this->host . ";dbname=" . $this->db_name . ";charset=utf8mb4",
                $this->username,
                $this->password,
                [
                    PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                    PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                    PDO::ATTR_EMULATE_PREPARES => false,
                    PDO::ATTR_TIMEOUT => 5,
                ]
            );
        } catch (PDOException $exception) {
            // Log details on the server only, never expose credentials or
            // driver errors to the Android client.
            error_log("Database connection failed: " . $exception->getMessage());
            sendResponse(
                false,
                "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi.",
                null,
                500
            );
        }
        return $this->conn;
    }
}
?>
