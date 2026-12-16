<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

require_once __DIR__ . '/utils/response.php';

// Simple fallback router
$requestUri = $_SERVER['REQUEST_URI'];
if (str_contains($requestUri, '/admin')) {
    include __DIR__ . '/admin/index.php';
    exit();
}

sendResponse(true, "API Pengaduan Sarpras SMKN 3 Manado is running", [
    "version" => "1.0.0",
    "admin_panel" => "http://localhost/pengaduan_api/admin/"
], 200);
?>
