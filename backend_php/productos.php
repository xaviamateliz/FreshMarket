<?php
require_once 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') responderError('Método no permitido', 405);

try {
    $pdo = getPDO();
    $sql = 'SELECT id, nombre, descripcion, categoria, precio, stock, imagen_url
            FROM productos WHERE stock > 0';
    $params = [];

    if (!empty($_GET['categoria'])) {
        $sql .= ' AND categoria = :categoria';
        $params[':categoria'] = $_GET['categoria'];
    }
    if (!empty($_GET['q'])) {
        $sql .= ' AND nombre LIKE :q';
        $params[':q'] = '%' . $_GET['q'] . '%';
    }
    $sql .= ' ORDER BY nombre';

    $st = $pdo->prepare($sql);
    $st->execute($params);
    $productos = $st->fetchAll();

    foreach ($productos as &$p) {
        $p['id']     = (int)$p['id'];
        $p['precio'] = (float)$p['precio'];
        $p['stock']  = (int)$p['stock'];
    }
    responder(['estado' => 'ok', 'productos' => $productos]);
} catch (Throwable $e) {
    responderError('Error del servidor', 500);
}