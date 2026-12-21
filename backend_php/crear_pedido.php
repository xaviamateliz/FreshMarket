<?php
require_once 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') responderError('Método no permitido', 405);

$in = json_decode(file_get_contents('php://input'), true);
if (!is_array($in)) responderError('JSON inválido');

$cliente   = trim($in['cliente_nombre'] ?? '');
$direccion = trim($in['direccion'] ?? '');
$lineas    = $in['lineas'] ?? [];

if ($cliente === '' || $direccion === '') responderError('Faltan datos del cliente');
if (!is_array($lineas) || count($lineas) === 0) responderError('El pedido no tiene líneas');

$pdo = getPDO();
try {
    $pdo->beginTransaction();

    $total = 0.0;
    $validadas = [];

    $selProd = $pdo->prepare('SELECT precio, stock, nombre FROM productos WHERE id = :id FOR UPDATE');
    foreach ($lineas as $l) {
        $pid  = (int)($l['producto_id'] ?? 0);
        $cant = (int)($l['cantidad'] ?? 0);
        if ($pid <= 0 || $cant <= 0) throw new InvalidArgumentException('Línea inválida');

        $selProd->execute([':id' => $pid]);
        $p = $selProd->fetch();
        if (!$p) throw new InvalidArgumentException("Producto $pid no existe");
        if ($p['stock'] < $cant) {
            throw new RuntimeException("Stock insuficiente de {$p['nombre']} (quedan {$p['stock']})");
        }
        $precio = (float)$p['precio'];          // el precio manda el servidor, no el cliente
        $total += $precio * $cant;
        $validadas[] = [$pid, $cant, $precio];
    }

    $insPed = $pdo->prepare('INSERT INTO pedidos (cliente_nombre, direccion, total) VALUES (:c, :d, :t)');
    $insPed->execute([':c' => $cliente, ':d' => $direccion, ':t' => round($total, 2)]);
    $pedidoId = (int)$pdo->lastInsertId();

    $insLin = $pdo->prepare('INSERT INTO lineas_pedido (pedido_id, producto_id, cantidad, precio_unitario)
                             VALUES (:p, :pr, :c, :u)');
    $updStock = $pdo->prepare('UPDATE productos SET stock = stock - :c WHERE id = :id');
    foreach ($validadas as [$pid, $cant, $precio]) {
        $insLin->execute([':p' => $pedidoId, ':pr' => $pid, ':c' => $cant, ':u' => $precio]);
        $updStock->execute([':c' => $cant, ':id' => $pid]);
    }

    $pdo->commit();
    responder(['estado' => 'ok', 'pedido_id' => $pedidoId], 201);
} catch (InvalidArgumentException $e) {
    if ($pdo->inTransaction()) $pdo->rollBack();
    responderError($e->getMessage(), 400);
} catch (RuntimeException $e) {
    if ($pdo->inTransaction()) $pdo->rollBack();
    responderError($e->getMessage(), 409);
} catch (Throwable $e) {
    if ($pdo->inTransaction()) $pdo->rollBack();
    responderError('Error del servidor', 500);
}