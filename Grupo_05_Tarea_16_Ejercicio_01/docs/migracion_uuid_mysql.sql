
USE smart_travel_sync;

START TRANSACTION;

-- 1. Turista inicial
UPDATE Turistas
SET uuid = '10000000-0000-4000-8000-000000000001'
WHERE CodigoTuristas = 1
  AND NombreTurista = 'Carlos'
  AND ApellidosTurista = 'Mendoza Quispe'
  AND uuid IS NULL;

-- 2. Estancia inicial
UPDATE Estancias
SET uuid = '20000000-0000-4000-8000-000000000001'
WHERE CodigoEstancia = 1
  AND FechaEntrada = '2026-12-10'
  AND FechaSalida = '2026-12-15'
  AND uuid IS NULL;

-- 3. Viaje contratado inicial
UPDATE ViajesContratados
SET uuid = '30000000-0000-4000-8000-000000000001'
WHERE CodigoViaje = 1
  AND Turistas_CodigoTuristas = 1
  AND Estancias_CodigoEstancia = 1
  AND uuid IS NULL;

-- 4. Reserva inicial
UPDATE VuelosTurista
SET uuid = '40000000-0000-4000-8000-000000000001'
WHERE CodigoVuelo = 1
  AND Vuelos_NumeroVuelo = 101
  AND ViajesContratados_CodigoViaje = 1
  AND uuid IS NULL;
