DROP DATABASE IF EXISTS dsaDB;
CREATE DATABASE dsaDB;
USE dsaDB;

-- =========================
-- TABLA DE JUGADORES
-- =========================
CREATE TABLE jugadores (
    id_jugador INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(50) NOT NULL,
    password VARCHAR(50) NOT NULL,
    dinero INT DEFAULT 0
) AUTO_INCREMENT=1000;

-- =========================
-- INVENTARIO PRODUCTOS USER
-- =========================
CREATE TABLE inventario (
    id_jugador INT NOT NULL,
    id_producto VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    PRIMARY KEY (id_jugador, id_producto),
    FOREIGN KEY (id_jugador) REFERENCES jugadores(id_jugador) ON DELETE CASCADE
);

-- =========================
-- TIENDA DE PRODUCTOS
-- =========================
CREATE TABLE productos (
    id_producto VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio DECIMAL(8,2) NOT NULL,
    ventas INT NOT NULL DEFAULT 0,
    imagen VARCHAR(600)
);

-- =========================
-- TABLA DE PARTIDAS
-- =========================
CREATE TABLE partidas (
    id_partida INT AUTO_INCREMENT PRIMARY KEY,
    fecha_inicio DATETIME DEFAULT CURRENT_TIMESTAMP,
    fecha_fin DATETIME,
    duracion INT COMMENT 'Duración de la partida en minutos',
    partida_terminada TINYINT(1) DEFAULT 0
);

-- =========================
-- RELACIÓN PARTIDA - JUGADORES
-- =========================
CREATE TABLE partida_jugadores (
    id_partida INT,
    id_jugador INT,
    dinero_recogido INT DEFAULT 0,

    PRIMARY KEY (id_partida, id_jugador),

    FOREIGN KEY (id_partida) REFERENCES partidas(id_partida)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    FOREIGN KEY (id_jugador) REFERENCES jugadores(id_jugador)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================
-- FORO
-- =========================
CREATE TABLE IF NOT EXISTS mensajes_foro (
    id_mensaje INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL,
    texto VARCHAR(500) NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================
-- DATOS DE PRUEBA
-- =========================

-- Jugadores
INSERT INTO jugadores (username, email, password) VALUES ('ElChavalPeca', 'chavalpeca@gmail.com', 'peca123');
INSERT INTO jugadores (username, email, password) VALUES ('Espinete34', 'espinete34@gmail.com', 'tqpepa');
INSERT INTO jugadores (username, email, password) VALUES ('ToniOllerElMejor', 'ollertoni@gmail.com', 'laianomola');
-- Partidas
INSERT INTO partidas (fecha_inicio, fecha_fin, duracion, partida_terminada)
VALUES
('2024-01-10 18:00:00', '2024-01-10 18:10:00', 10, 1),
('2024-02-15 19:00:00', '2024-02-15 19:20:00', 20, 1),
('2024-03-05 20:00:00', '2024-03-05 20:30:00', 30, 1);

-- Relación partidas - jugadores
INSERT INTO partida_jugadores VALUES (1, 1000, 500);

