-- ===================================================================
-- Base de datos: sistemabancario
-- Rubro: Sistema bancario
-- ===================================================================

-- 1. Crear la base de datos
CREATE DATABASE IF NOT EXISTS sistemabancario
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sistemabancario;

-- 2. Crear la tabla Cliente
CREATE TABLE Cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    dni VARCHAR(20) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 3. Crear la tabla Cuenta
-- Nota: 'tasa_interes' permite valores NULL porque solo aplica a 'PLAZO_FIJO'
CREATE TABLE Cuenta (
    id_cuenta INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    saldo_actual DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    tipo_cuenta ENUM('CAJA_AHORRO', 'PLAZO_FIJO') NOT NULL,
    tasa_interes DECIMAL(5, 2) NULL,
    CONSTRAINT FK_Cuenta_Cliente FOREIGN KEY (id_cliente)
        REFERENCES Cliente(id_cliente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 4. Crear la tabla Transaccion
-- Nota: 'fecha_hora' se configura para registrar el momento exacto automaticamente
CREATE TABLE Transaccion (
    id_transaccion INT AUTO_INCREMENT PRIMARY KEY,
    id_cuenta INT NOT NULL,
    tipo_movimiento ENUM('DEPOSITO', 'RETIRO', 'INTERES') NOT NULL,
    monto DECIMAL(15, 2) NOT NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT FK_Transaccion_Cuenta FOREIGN KEY (id_cuenta)
        REFERENCES Cuenta(id_cuenta)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5. Datos de ejemplo (opcional)
INSERT INTO Cliente (nombre_completo, dni) VALUES
    ('Ana Perez', '30111222'),
    ('Luis Gomez', '28999888');

INSERT INTO Cuenta (id_cliente, saldo_actual, tipo_cuenta, tasa_interes) VALUES
    (1, 1000.00, 'CAJA_AHORRO', NULL),
    (2, 50000.00, 'PLAZO_FIJO', 45.00);
