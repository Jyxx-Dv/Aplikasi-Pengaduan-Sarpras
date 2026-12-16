<?php
function sendResponse($status, $message, $data = null, $code = 200) {
    if (!headers_sent()) {
        http_response_code($code);
        header("Content-Type: application/json; charset=UTF-8");
        header("Cache-Control: no-store, no-cache, must-revalidate, max-age=0");
        header("Pragma: no-cache");
        header("X-Content-Type-Options: nosniff");
    }

    $response = [
        "status" => (bool) $status,
        "message" => (string) $message
    ];
    if ($data !== null) {
        $response["data"] = $data;
    }

    echo json_encode($response, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit();
}

if (!class_exists('Response')) {
    class Response {
        public static function json($status, $message, $data = null, $code = 200) {
            sendResponse($status, $message, $data, $code);
        }
    }
}
?>
