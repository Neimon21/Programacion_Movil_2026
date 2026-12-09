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
    uuid VARCHAR(36) NULL UNIQUE,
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
    uuid VARCHAR(36) NULL UNIQUE,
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
    uuid VARCHAR(36) NULL UNIQUE,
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
    NumeroVuelo INT PRIMARY KEY,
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
    uuid VARCHAR(36) NULL UNIQUE,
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

-- 9. Equivalencias persistentes de sincronización
CREATE TABLE IF NOT EXISTS SyncRegistro (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(100) NOT NULL,
    dispositivo_id VARCHAR(36) NOT NULL,
    tipo_entidad VARCHAR(30) NOT NULL,
    id_local INT NOT NULL,
    id_remoto INT NOT NULL,
    ultima_sincronizacion DATETIME(6) NOT NULL,
    CONSTRAINT uk_sync_registro UNIQUE (
        usuario, dispositivo_id, tipo_entidad, id_local
    )
);

-- Para una base nueva, ejecutar Spring Boot: DataInitializer carga las semillas.
-- Este script no migra tablas existentes. No borrar una base ya sincronizada.
