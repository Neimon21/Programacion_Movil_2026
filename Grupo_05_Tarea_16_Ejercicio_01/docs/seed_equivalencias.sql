USE smart_travel_sync;

SET @usuario = 'admin';
-- Reemplazar NULL por el UUID real entre comillas.
-- Solo para una instalación con las semillas originales verificadas.
SET @dispositivo = NULL;

START TRANSACTION;

INSERT INTO SyncRegistro
(usuario, dispositivo_id, tipo_entidad,
 id_local, id_remoto, ultima_sincronizacion)
SELECT @usuario, @dispositivo, 'TURISTA',
       1, CodigoTuristas, NOW()
FROM Turistas
WHERE uuid = '10000000-0000-4000-8000-000000000001'
  AND @dispositivo IS NOT NULL
  AND @dispositivo REGEXP '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
  AND NOT EXISTS (SELECT 1 FROM SyncRegistro sr
      WHERE sr.usuario = @usuario AND sr.dispositivo_id = @dispositivo
        AND sr.tipo_entidad = 'TURISTA' AND sr.id_local = 1);

INSERT INTO SyncRegistro
(usuario, dispositivo_id, tipo_entidad,
 id_local, id_remoto, ultima_sincronizacion)
SELECT @usuario, @dispositivo, 'ESTANCIA',
       1, CodigoEstancia, NOW()
FROM Estancias
WHERE uuid = '20000000-0000-4000-8000-000000000001'
  AND @dispositivo IS NOT NULL
  AND @dispositivo REGEXP '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
  AND NOT EXISTS (SELECT 1 FROM SyncRegistro sr
      WHERE sr.usuario = @usuario AND sr.dispositivo_id = @dispositivo
        AND sr.tipo_entidad = 'ESTANCIA' AND sr.id_local = 1);

INSERT INTO SyncRegistro
(usuario, dispositivo_id, tipo_entidad,
 id_local, id_remoto, ultima_sincronizacion)
SELECT @usuario, @dispositivo, 'VIAJE',
       1, CodigoViaje, NOW()
FROM ViajesContratados
WHERE uuid = '30000000-0000-4000-8000-000000000001'
  AND @dispositivo IS NOT NULL
  AND @dispositivo REGEXP '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
  AND NOT EXISTS (SELECT 1 FROM SyncRegistro sr
      WHERE sr.usuario = @usuario AND sr.dispositivo_id = @dispositivo
        AND sr.tipo_entidad = 'VIAJE' AND sr.id_local = 1);

INSERT INTO SyncRegistro
(usuario, dispositivo_id, tipo_entidad,
 id_local, id_remoto, ultima_sincronizacion)
SELECT @usuario, @dispositivo, 'RESERVA',
       1, CodigoVuelo, NOW()
FROM VuelosTurista
WHERE uuid = '40000000-0000-4000-8000-000000000001'
  AND @dispositivo IS NOT NULL
  AND @dispositivo REGEXP '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
  AND NOT EXISTS (SELECT 1 FROM SyncRegistro sr
      WHERE sr.usuario = @usuario AND sr.dispositivo_id = @dispositivo
        AND sr.tipo_entidad = 'RESERVA' AND sr.id_local = 1);

SELECT * FROM SyncRegistro
WHERE usuario = @usuario
  AND dispositivo_id = @dispositivo;

-- Revisar las cuatro correspondencias y los registros remotos antes de COMMIT.
-- Si no coinciden, ROLLBACK. No reemplazar equivalencias existentes.
