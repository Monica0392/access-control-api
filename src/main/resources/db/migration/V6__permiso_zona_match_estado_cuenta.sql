-- Un permiso por zona + estado de cuenta
ALTER TABLE permiso_zona
    DROP CONSTRAINT IF EXISTS uk_permiso_zona_estado;

ALTER TABLE permiso_zona
    ADD CONSTRAINT uk_permiso_zona_estado UNIQUE (zona_id, estado_cartera_id);

-- Completa la matriz para zonas existentes (solo inserta faltantes)
INSERT INTO permiso_zona (zona_id, estado_cartera_id, permitido)
SELECT z.id, e.id, CASE WHEN e.id = 1 THEN TRUE ELSE FALSE END
FROM zona z
CROSS JOIN estado_cartera e
WHERE NOT EXISTS (
    SELECT 1
    FROM permiso_zona p
    WHERE p.zona_id = z.id
      AND p.estado_cartera_id = e.id
);
