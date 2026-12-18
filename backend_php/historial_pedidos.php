<?php
require_once 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') responderError('Método no permitido', 405);

try {
    $pdo = getPDO();
    $sql = 'SELECT id, cliente_nombre, direccion, total, fecha_pedido FROM pedidos';
    $params = [];
    if (!empty($_GET['cliente'])) {
        $sql .= ' WHERE cliente_nombre = :c';
        $params[':c'] = $_GET['cliente'];
    }
    $sql .= ' ORDER BY fecha_pedido DESC, id DESC';
    $st = $pdo->prepare($sql);
    $st->execute($params);
    $pedidos = $st->fetchAll();

    $stLin = $pdo->prepare('SELECT lp.producto_id, p.nombre, lp.cantidad, lp.precio_unitario
                            FROM lineas_pedido lp JOIN productos p ON p.id = lp.producto_id
                            WHERE lp.pedido_id = :id');
    foreach ($pedidos as &$ped) {
        $stLin->execute([':id' => $ped['id']]);
        $lineas = $stLin->fetchAll();
        $n = 0;
        foreach ($lineas as &$l) {
            $l['producto_id']     = (int)$l['producto_id'];
            $l['cantidad']        = (int)$l['cantidad'];
            $l['precio_unitario'] = (float)$l['precio_unitario'];
            $n += $l['cantidad'];
        }
        unset($l);
        $ped['id']            = (int)$ped['id'];
        $ped['total']         = (float)$ped['total'];
        $ped['num_articulos'] = $n;
        $ped['lineas']        = $lineas;
    }
    responder(['estado' => 'ok', 'pedidos' => $pedidos]);
} catch (Throwable $e) {
    responderError('Error del servidor', 500);
}