
-- =========================================================
-- SMART-TRAVEL SYNC
-- Grupo 05 - Tarea N.° 16
-- Migración de claves foráneas
-- Ejecutar una sola vez sobre la base existente.
-- Verificar previamente que no existan registros huérfanos.
-- =========================================================

USE smart_travel_sync;

-- 1. ESTANCIAS -> HOTELES

ALTER TABLE Estancias
    ADD CONSTRAINT fk_estancias_hotel
        FOREIGN KEY (Hoteles_CodigoHotel)
            REFERENCES Hoteles(CodigoHotel)
            ON DELETE RESTRICT;


-- 2. VIAJES CONTRATADOS -> TURISTAS

ALTER TABLE ViajesContratados
    ADD CONSTRAINT fk_viajes_turista
        FOREIGN KEY (Turistas_CodigoTuristas)
            REFERENCES Turistas(CodigoTuristas)
            ON DELETE RESTRICT;


-- 3. VIAJES CONTRATADOS -> SUCURSALES

ALTER TABLE ViajesContratados
    ADD CONSTRAINT fk_viajes_sucursal
        FOREIGN KEY (Sucursales_CodigoSucursal)
            REFERENCES Sucursales(CodigoSucursal)
            ON DELETE RESTRICT;


-- 4. VIAJES CONTRATADOS -> ESTANCIAS

ALTER TABLE ViajesContratados
    ADD CONSTRAINT fk_viajes_estancia
        FOREIGN KEY (Estancias_CodigoEstancia)
            REFERENCES Estancias(CodigoEstancia)
            ON DELETE RESTRICT;


-- 5. VUELOS TURISTA -> VUELOS

ALTER TABLE VuelosTurista
    ADD CONSTRAINT fk_vt_vuelo
        FOREIGN KEY (Vuelos_NumeroVuelo)
            REFERENCES Vuelos(NumeroVuelo)
            ON DELETE RESTRICT;


-- 6. VUELOS TURISTA -> VIAJES CONTRATADOS

ALTER TABLE VuelosTurista
    ADD CONSTRAINT fk_vt_viaje
        FOREIGN KEY (ViajesContratados_CodigoViaje)
            REFERENCES ViajesContratados(CodigoViaje)
            ON DELETE CASCADE;


-- 7. USUARIOS -> SUCURSALES

ALTER TABLE Usuarios
    ADD CONSTRAINT fk_usuarios_sucursal
        FOREIGN KEY (CodigoSucursal)
            REFERENCES Sucursales(CodigoSucursal)
            ON DELETE SET NULL;
