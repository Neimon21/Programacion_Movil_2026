-- =====================================================================
-- Smart-Travel Sync - Esquema Base de Datos Remota (MySQL)
-- Grupo 05 - Tarea 16 (Réplica exacta del diagrama ER + extensiones)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS smart_travel_sync
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smart_travel_sync;

-- 1. Sucursales (+ Geolocalización)
CREATE TABLE IF NOT EXISTS Sucursales (
    CodigoSucursal INT AUTO_INCREMENT PRIMARY KEY,
    DireccionSucursal VARCHAR(45) NOT NULL,
    TelefonoSucursal VARCHAR(10),
    latitud DOUBLE DEFAULT 0,
    longitud DOUBLE DEFAULT 0
);

-- 2. Hoteles (+ Geolocalización)
CREATE TABLE IF NOT EXISTS Hoteles (
    CodigoHotel INT AUTO_INCREMENT PRIMARY KEY,
    NombreHotel VARCHAR(45) NOT NULL,
    DireccionHotel VARCHAR(45),
    CiudadHotel VARCHAR(45),
    TelefonoHotel VARCHAR(10),
    PlazasHotel INT DEFAULT 0,
    latitud DOUBLE DEFAULT 0,
    longitud DOUBLE DEFAULT 0
);

-- 3. Estancias (+ Control de Sincronización)
CREATE TABLE IF NOT EXISTS Estancias (
    CodigoEstancia INT AUTO_INCREMENT PRIMARY KEY,
    Pension VARCHAR(45),
    FechaEntrada DATE NOT NULL,
    FechaSalida DATE NOT NULL,
    Hoteles_CodigoHotel INT NOT NULL,
    estado_sync INT DEFAULT 1,
    ultima_actualizacion DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_estancias_hotel FOREIGN KEY (Hoteles_CodigoHotel)
        REFERENCES Hoteles(CodigoHotel) ON DELETE RESTRICT
);

-- 4. Turistas (+ Control de Sincronización)
CREATE TABLE IF NOT EXISTS Turistas (
    CodigoTuristas INT AUTO_INCREMENT PRIMARY KEY,
    NombreTurista VARCHAR(45) NOT NULL,
    ApellidosTurista VARCHAR(45) NOT NULL,
    DireccionTurista VARCHAR(80),
    TelefonoTurista VARCHAR(10),
    estado_sync INT DEFAULT 1,
    ultima_actualizacion DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 5. ViajesContratados (+ Multimedia + Control de Sincronización)
CREATE TABLE IF NOT EXISTS ViajesContratados (
    CodigoViaje INT AUTO_INCREMENT PRIMARY KEY,
    Turistas_CodigoTuristas INT NOT NULL,
    Sucursales_CodigoSucursal INT NOT NULL,
    Estancias_CodigoEstancia INT NOT NULL,
    ruta_foto VARCHAR(255) NULL,
    ruta_audio VARCHAR(255) NULL,
    ruta_video VARCHAR(255) NULL,
    estado_sync INT DEFAULT 1,
    ultima_actualizacion DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_viajes_turista FOREIGN KEY (Turistas_CodigoTuristas)
        REFERENCES Turistas(CodigoTuristas) ON DELETE RESTRICT,
    CONSTRAINT fk_viajes_sucursal FOREIGN KEY (Sucursales_CodigoSucursal)
        REFERENCES Sucursales(CodigoSucursal) ON DELETE RESTRICT,
    CONSTRAINT fk_viajes_estancia FOREIGN KEY (Estancias_CodigoEstancia)
        REFERENCES Estancias(CodigoEstancia) ON DELETE RESTRICT
);

-- 6. Vuelos
CREATE TABLE IF NOT EXISTS Vuelos (
    NumeroVuelo INT AUTO_INCREMENT PRIMARY KEY,
    FechaVuelo DATE NOT NULL,
    HoraVuelo TIME NOT NULL,
    OrigenVuelo VARCHAR(45) NOT NULL,
    DestinoVuelo VARCHAR(45) NOT NULL,
    PlazasTotales INT NOT NULL,
    PlazasTurista INT NOT NULL
);

-- 7. VuelosTurista (+ Control de Sincronización)
CREATE TABLE IF NOT EXISTS VuelosTurista (
    CodigoVuelo INT AUTO_INCREMENT PRIMARY KEY,
    Clase VARCHAR(20) NOT NULL,
    Vuelos_NumeroVuelo INT NOT NULL,
    ViajesContratados_CodigoViaje INT NOT NULL,
    estado_sync INT DEFAULT 1,
    ultima_actualizacion DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_vt_vuelo FOREIGN KEY (Vuelos_NumeroVuelo)
        REFERENCES Vuelos(NumeroVuelo) ON DELETE RESTRICT,
    CONSTRAINT fk_vt_viaje FOREIGN KEY (ViajesContratados_CodigoViaje)
        REFERENCES ViajesContratados(CodigoViaje) ON DELETE CASCADE
);

-- 8. Usuarios (Extensión obligatoria para Login)
CREATE TABLE IF NOT EXISTS Usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'AGENTE',
    CodigoSucursal INT NULL,
    CONSTRAINT fk_usuarios_sucursal FOREIGN KEY (CodigoSucursal)
        REFERENCES Sucursales(CodigoSucursal) ON DELETE SET NULL
);

-- Datos semilla iniciales (mismas credenciales SHA-256 que Room local)
INSERT INTO Sucursales (CodigoSucursal, DireccionSucursal, TelefonoSucursal, latitud, longitud) VALUES
(1, 'Av. 28 de Julio 450, Huacho', '987654321', -11.1067, -77.6050),
(2, 'Av. Larco 780, Miraflores, Lima', '912345678', -12.1219, -77.0297),
(3, 'Av. El Sol 320, Cusco', '945678901', -13.5183, -71.9781);

INSERT INTO Usuarios (id_usuario, username, password_hash, rol, CodigoSucursal) VALUES
(1, 'agente1', SHA2('1234', 256), 'AGENTE', 1),
(2, 'admin', SHA2('admin123', 256), 'ADMIN', 2),
(3, 'turista1', SHA2('1234', 256), 'TURISTA', NULL);
