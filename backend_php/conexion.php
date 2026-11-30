<?php
// Conexión PDO + utilidades comunes
header('Content-Type: application/json; charset=UTF-8');

function getPDO(): PDO {
    $pdo = new PDO(
        'mysql:host=localhost;dbname=freshmarket_db;charset=utf8mb4',
        'root', '',
        [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES   => false,
        ]
    );
    return $pdo;
}

function responder(array $data, int $codigo = 200): void {
    http_response_code($codigo);
    echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function responderError(string $mensaje, int $codigo = 400): void {
    responder(['estado' => 'error', 'mensaje' => $mensaje], $codigo);
}