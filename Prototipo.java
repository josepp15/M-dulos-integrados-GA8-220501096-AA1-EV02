//tengo por el moneto esto dime como lo vez -//
//-- SISTEMA DE GESTIÓN DE RESTAURANTE - BD//
public class Prototipo {

    public static mian (String)

-- TABLA DE USUARIOS
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'MESERO', 'COCINA', 'CAJA', 'BAR') NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- TABLA DE TURNOS DE TRABAJO
CREATE TABLE work_shifts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    login_time TIMESTAMP NOT NULL,
    logout_time TIMESTAMP,
    total_hours DECIMAL(5,2),
    shift_date DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- TABLA DE MESAS
CREATE TABLE tables (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_number INT UNIQUE NOT NULL,
    capacity INT NOT NULL DEFAULT 4,
    status ENUM('DISPONIBLE', 'OCUPADA', 'RESERVADA') DEFAULT 'DISPONIBLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- TABLA DE CATEGORÍAS
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    type ENUM('PLATO', 'BEBIDA') NOT NULL
);

-- TABLA DE PRODUCTOS DEL MENÚ
CREATE TABLE menu_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    category_id BIGINT,
    is_available BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- TABLA DE INGREDIENTES/PRODUCTOS DE INVENTARIO
CREATE TABLE inventory_products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    unit_type ENUM('GRAMO', 'PORCION', 'UNIDAD', 'LITRO') NOT NULL,
    current_stock DECIMAL(10,2) NOT NULL DEFAULT 0,
    min_stock DECIMAL(10,2) NOT NULL DEFAULT 0,
    unit_cost DECIMAL(10,2),
    category ENUM('GRANO', 'PROTEINA', 'BEBIDA', 'CONDIMENTO', 'VERDURA') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- TABLA DE RECETAS (ingredientes por plato)
CREATE TABLE recipes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    menu_item_id BIGINT NOT NULL,
    inventory_product_id BIGINT NOT NULL,
    quantity DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id),
    FOREIGN KEY (inventory_product_id) REFERENCES inventory_products(id)
);

-- TABLA DE ÓRDENES/PEDIDOS
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number VARCHAR(20) UNIQUE NOT NULL,
    table_id BIGINT,
    waiter_id BIGINT NOT NULL,
    order_type ENUM('MESA', 'DOMICILIO') NOT NULL,
    status ENUM('PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO', 'PAGADO', 'CANCELADO') DEFAULT 'PENDIENTE',
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0,
    tip_percentage DECIMAL(5,2) DEFAULT 10.00,
    tip_amount DECIMAL(10,2) DEFAULT 0,
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    customer_name VARCHAR(100),
    customer_phone VARCHAR(20),
    delivery_address TEXT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (table_id) REFERENCES tables(id),
    FOREIGN KEY (waiter_id) REFERENCES users(id)
);

-- TABLA DE ITEMS DE ORDEN
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    menu_item_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    special_instructions TEXT,
    status ENUM('PENDIENTE', 'EN_PREPARACION', 'LISTO') DEFAULT 'PENDIENTE',
    assigned_to ENUM('COCINA', 'BAR') NOT NULL,
    prepared_by BIGINT,
    prepared_at TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id),
    FOREIGN KEY (prepared_by) REFERENCES users(id)
);

-- TABLA DE PAGOS
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    payment_method ENUM('EFECTIVO', 'TARJETA', 'PSE') NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    tip_amount DECIMAL(10,2) DEFAULT 0,
    total_amount DECIMAL(10,2) NOT NULL,
    cashier_id BIGINT NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (cashier_id) REFERENCES users(id)
);

-- TABLA DE MOVIMIENTOS DE INVENTARIO
CREATE TABLE inventory_movements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inventory_product_id BIGINT NOT NULL,
    movement_type ENUM('ENTRADA', 'SALIDA', 'AJUSTE') NOT NULL,
    quantity DECIMAL(10,2) NOT NULL,
    previous_stock DECIMAL(10,2) NOT NULL,
    new_stock DECIMAL(10,2) NOT NULL,
    reference_type VARCHAR(50),
    reference_id BIGINT,
    user_id BIGINT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (inventory_product_id) REFERENCES inventory_products(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- TABLA DE NOTIFICACIONES
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    order_id BIGINT,
    message TEXT NOT NULL,
    type ENUM('PEDIDO_LISTO', 'INVENTARIO_BAJO', 'TURNO', 'GENERAL') NOT NULL,
    is_read BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- ÍNDICES PARA OPTIMIZACIÓN
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_date ON orders(created_at);
CREATE INDEX idx_order_items_status ON order_items(status);
CREATE INDEX idx_work_shifts_date ON work_shifts(shift_date);
CREATE INDEX idx_payments_date ON payments(payment_date);
CREATE INDEX idx_inventory_stock ON inventory_products(current_stock);

-- DATOS INICIALES: MESAS (50 mesas)
INSERT INTO tables (table_number, capacity) VALUES
(1, 4), (2, 4), (3, 4), (4, 4), (5, 4),
(6, 4), (7, 4), (8, 4), (9, 4), (10, 4),
(11, 4), (12, 4), (13, 4), (14, 4), (15, 4),
(16, 4), (17, 4), (18, 4), (19, 4), (20, 4),
(21, 4), (22, 4), (23, 4), (24, 4), (25, 4),
(26, 6), (27, 6), (28, 6), (29, 6), (30, 6),
(31, 6), (32, 6), (33, 6), (34, 6), (35, 6),
(36, 2), (37, 2), (38, 2), (39, 2), (40, 2),
(41, 2), (42, 2), (43, 2), (44, 2), (45, 2),
(46, 8), (47, 8), (48, 8), (49, 8), (50, 8);

-- CATEGORÍAS
INSERT INTO categories (name, type) VALUES
('Platos Fuertes', 'PLATO'),
('Sopas', 'PLATO'),
('Gaseosas', 'BEBIDA'),
('Cervezas', 'BEBIDA'),
('Jugos', 'BEBIDA');

-- MENÚ DE PLATOS
INSERT INTO menu_items (name, price, category_id) VALUES
('Churrasco', 32000, 1),
('Chuleta Valluna', 32000, 1),
('Cachama', 28000, 1),
('Mojarra', 28000, 1),
('Bagre en Salsa', 28000, 1),
('Arroz con Pollo', 24000, 1),
('Sancocho de Gallina', 30000, 2),
('Plato del Día', 15000, 1),
('Lomo de Cerdo', 24000, 1),
('Gaseosa 350ml', 3000, 3),
('Gaseosa 1.5L', 7000, 3),
('Cerveza', 3500, 4),
('Jugo en Leche', 6000, 5),
('Jugo en Agua', 4500, 5);

-- PRODUCTOS DE INVENTARIO
INSERT INTO inventory_products (name, unit_type, current_stock, min_stock, category) VALUES
('Arroz', 'GRAMO', 50000, 5000, 'GRANO'),
('Papa', 'GRAMO', 30000, 3000, 'VERDURA'),
('Lentejas', 'GRAMO', 20000, 2000, 'GRANO'),
('Frijol', 'GRAMO', 20000, 2000, 'GRANO'),
('Plátano', 'UNIDAD', 100, 10, 'VERDURA'),
('Ahuyama', 'GRAMO', 15000, 1500, 'VERDURA'),
('Arracacha', 'GRAMO', 10000, 1000, 'VERDURA'),
('Habichuela', 'GRAMO', 8000, 800, 'VERDURA'),
('Arveja', 'GRAMO', 8000, 800, 'GRANO'),
('Espagueti', 'GRAMO', 15000, 1500, 'GRANO'),
('Calabacín', 'GRAMO', 10000, 1000, 'VERDURA'),
('Azúcar', 'GRAMO', 10000, 1000, 'CONDIMENTO'),
('Sal', 'GRAMO', 5000, 500, 'CONDIMENTO'),
('Pimienta', 'GRAMO', 2000, 200, 'CONDIMENTO'),
('Mostaza', 'GRAMO', 3000, 300, 'CONDIMENTO'),
('Salsa de Tomate', 'GRAMO', 5000, 500, 'CONDIMENTO'),
('Salsa BBQ', 'GRAMO', 4000, 400, 'CONDIMENTO'),
('Carne de Res', 'PORCION', 100, 10, 'PROTEINA'),
('Pollo', 'PORCION', 150, 15, 'PROTEINA'),
('Cerdo', 'PORCION', 80, 8, 'PROTEINA'),
('Pescado Cachama', 'PORCION', 50, 5, 'PROTEINA'),
('Pescado Mojarra', 'PORCION', 50, 5, 'PROTEINA'),
('Pescado Bagre', 'PORCION', 40, 4, 'PROTEINA'),
('Gallina', 'PORCION', 30, 3, 'PROTEINA'),
('Gaseosa 350ml', 'UNIDAD', 200, 20, 'BEBIDA'),
('Gaseosa 1.5L', 'UNIDAD', 100, 10, 'BEBIDA'),
('Cerveza', 'UNIDAD', 300, 30, 'BEBIDA');

-- USUARIO ADMIN POR DEFECTO (password: admin123)
INSERT INTO users (username, password, full_name, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrador', 'ADMIN');
}