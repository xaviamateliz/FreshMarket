CREATE DATABASE IF NOT EXISTS freshmarket_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE freshmarket_db;

DROP TABLE IF EXISTS lineas_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS productos;

CREATE TABLE productos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion TEXT,
  categoria VARCHAR(50) NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  imagen_url VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE pedidos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cliente_nombre VARCHAR(100) NOT NULL,
  direccion VARCHAR(200) NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  fecha_pedido DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE lineas_pedido (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id INT NOT NULL,
  producto_id INT NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
  FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB;

-- NOTA: imágenes de ejemplo (picsum). Sustituir por URLs reales de cada producto.
INSERT INTO productos (nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
('Leche Entera Asturiana 1L','Brick de leche entera UHT de origen nacional.','Lácteos',1.15,42,'https://picsum.photos/seed/leche/400/300'),
('Yogur Natural Pack 4','Pack de 4 yogures naturales.','Lácteos',1.69,30,'https://picsum.photos/seed/yogur/400/300'),
('Queso Manchego Curado 250g','Cuña de queso manchego curado.','Lácteos',4.95,15,'https://picsum.photos/seed/queso/400/300'),
('Mantequilla 250g','Mantequilla sin sal.','Lácteos',2.35,25,'https://picsum.photos/seed/mantequilla/400/300'),
('Aguacate Hass (Malla 500g)','Aguacate maduro listo para consumir.','Frutería',2.89,18,'https://picsum.photos/seed/aguacate/400/300'),
('Manzana Golden 1kg','Manzanas Golden dulces.','Frutería',1.99,50,'https://picsum.photos/seed/manzana/400/300'),
('Plátano de Canarias 1kg','Plátano de Canarias.','Frutería',2.29,40,'https://picsum.photos/seed/platano/400/300'),
('Tomate Rama 1kg','Tomate de rama para ensalada.','Frutería',2.49,35,'https://picsum.photos/seed/tomate/400/300'),
('Barra de Pan Rústico','Pan de horno de leña.','Panadería',0.85,60,'https://picsum.photos/seed/pan/400/300'),
('Croissant Mantequilla x4','Croissants recién horneados.','Panadería',2.20,20,'https://picsum.photos/seed/croissant/400/300'),
('Pan de Molde Integral','Pan de molde integral 460g.','Panadería',1.65,28,'https://picsum.photos/seed/molde/400/300'),
('Agua Mineral 6x1,5L','Pack de 6 botellas.','Bebidas',2.70,45,'https://picsum.photos/seed/agua/400/300'),
('Zumo de Naranja 1L','Zumo exprimido.','Bebidas',2.15,33,'https://picsum.photos/seed/zumo/400/300'),
('Cerveza Lager Pack 6','Pack de 6 latas 33cl.','Bebidas',4.20,22,'https://picsum.photos/seed/cerveza/400/300'),
('Café Molido Natural 250g','Café molido mezcla natural.','Bebidas',3.45,19,'https://picsum.photos/seed/cafe/400/300');