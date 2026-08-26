-- Schema aligned with current multi-tenant "conjunto" database
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE conjunto (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre      VARCHAR(150) NOT NULL,
    nit         VARCHAR(30),
    direccion   VARCHAR(200),
    ciudad      VARCHAR(80),
    telefono    VARCHAR(30),
    email       VARCHAR(150),
    activo      BOOLEAN DEFAULT TRUE,
    created_at  TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
);

CREATE TABLE torre (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conjunto_id  UUID NOT NULL REFERENCES conjunto (id),
    nombre       VARCHAR(30) NOT NULL
);

CREATE INDEX idx_torre_conjunto ON torre (conjunto_id);

CREATE TABLE estado_cartera (
    id          SMALLSERIAL PRIMARY KEY,
    codigo      VARCHAR(20)  NOT NULL UNIQUE,
    descripcion VARCHAR(100) NOT NULL
);

CREATE TABLE zona (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conjunto_id  UUID NOT NULL REFERENCES conjunto (id),
    nombre       VARCHAR(100) NOT NULL,
    descripcion  TEXT
);

CREATE INDEX idx_zona_conjunto ON zona (conjunto_id);

CREATE TABLE apartamento (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conjunto_id  UUID NOT NULL REFERENCES conjunto (id),
    torre_id     UUID REFERENCES torre (id),
    numero       VARCHAR(20) NOT NULL,
    created_at   TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW(),
    CONSTRAINT uk_apartamento UNIQUE (conjunto_id, torre_id, numero)
);

CREATE INDEX idx_apto_conjunto ON apartamento (conjunto_id);

CREATE TABLE cartera (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    apartamento_id       UUID NOT NULL UNIQUE REFERENCES apartamento (id),
    estado_cartera_id    SMALLINT NOT NULL REFERENCES estado_cartera (id),
    saldo                NUMERIC(12, 2) DEFAULT 0,
    fecha_actualizacion  TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
);

CREATE TABLE residente (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conjunto_id     UUID NOT NULL REFERENCES conjunto (id),
    apartamento_id  UUID NOT NULL REFERENCES apartamento (id),
    nombre          VARCHAR(150) NOT NULL,
    documento       VARCHAR(30),
    telefono        VARCHAR(30),
    email           VARCHAR(150),
    activo          BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_residente_apto ON residente (apartamento_id);

CREATE TABLE credencial_nfc (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    residente_id     UUID NOT NULL REFERENCES residente (id),
    uid_nfc          VARCHAR(100) NOT NULL UNIQUE,
    tipo             VARCHAR(30),
    activa           BOOLEAN DEFAULT TRUE,
    fecha_asignacion TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW(),
    fecha_expiracion TIMESTAMP WITHOUT TIME ZONE
);

CREATE INDEX idx_uid ON credencial_nfc (uid_nfc);

CREATE TABLE dispositivo (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conjunto_id  UUID NOT NULL REFERENCES conjunto (id),
    zona_id      UUID NOT NULL REFERENCES zona (id),
    nombre       VARCHAR(100),
    serial       VARCHAR(100) UNIQUE,
    ip           VARCHAR(50),
    activo       BOOLEAN DEFAULT TRUE
);

CREATE TABLE permiso_zona (
    id                 BIGSERIAL PRIMARY KEY,
    zona_id            UUID NOT NULL REFERENCES zona (id),
    estado_cartera_id  SMALLINT NOT NULL REFERENCES estado_cartera (id),
    permitido          BOOLEAN NOT NULL
);

CREATE TABLE acceso (
    id                   BIGSERIAL PRIMARY KEY,
    conjunto_id          UUID NOT NULL REFERENCES conjunto (id),
    dispositivo_id       UUID NOT NULL REFERENCES dispositivo (id),
    credencial_id        UUID NOT NULL REFERENCES credencial_nfc (id),
    autorizado           BOOLEAN,
    motivo               VARCHAR(200),
    fecha                TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW(),
    tiempo_respuesta_ms  INTEGER
);

CREATE INDEX idx_acceso_conjunto ON acceso (conjunto_id);
CREATE INDEX idx_acceso_fecha ON acceso (fecha);
