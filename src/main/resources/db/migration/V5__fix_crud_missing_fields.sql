-- Zona: horarios y estado
ALTER TABLE zona
    ADD COLUMN IF NOT EXISTS horario_apertura VARCHAR(10),
    ADD COLUMN IF NOT EXISTS horario_cierre VARCHAR(10),
    ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;

-- Residente: fotografía
ALTER TABLE residente
    ADD COLUMN IF NOT EXISTS fotografia VARCHAR(500);

-- Dispositivo: última conexión
ALTER TABLE dispositivo
    ADD COLUMN IF NOT EXISTS ultima_conexion TIMESTAMP WITHOUT TIME ZONE;

-- Usuario: teléfono (tabla puede existir fuera de V1)
ALTER TABLE IF EXISTS usuario
    ADD COLUMN IF NOT EXISTS telefono VARCHAR(30);
