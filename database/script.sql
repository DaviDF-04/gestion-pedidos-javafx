CREATE DATABASE IF NOT EXISTS gestion_pedidos_db;
USE gestion_pedidos_db;


CREATE TABLE item_menu (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio INT NOT NULL CHECK (precio > 0),
    disponible BOOLEAN NOT NULL DEFAULT TRUE
);


CREATE TABLE pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    cliente VARCHAR(100) NOT NULL,
    tipo ENUM('LOCAL', 'RETIRO', 'DELIVERY') NOT NULL,
    direccion VARCHAR(200) NULL,
    recargo_delivery INT NOT NULL DEFAULT 0,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE pedido_item (
    id_pedido INT NOT NULL,
    id_item INT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario INT NOT NULL,
    PRIMARY KEY (id_pedido, id_item),
    CONSTRAINT fk_pedido_item_pedido
        FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido)
        ON DELETE CASCADE,
    CONSTRAINT fk_pedido_item_menu
        FOREIGN KEY (id_item) REFERENCES item_menu(id_item)
        ON DELETE RESTRICT
);


INSERT INTO item_menu (nombre, precio) VALUES
('Hamburguesa Clásica', 6500),
('Papas Fritas Medianas', 2500),
('Bebida Lata 350ml', 1500),
('Pizza Individual', 7900);
