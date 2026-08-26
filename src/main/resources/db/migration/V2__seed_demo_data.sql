INSERT INTO estado_cartera (id, codigo, descripcion) VALUES
    (1, 'PAGADO', 'Puede ingresar'),
    (2, 'PENDIENTE', 'Pago pendiente'),
    (3, 'MULTADO', 'Tiene multas'),
    (4, 'SUSPENDIDO', 'Acceso suspendido');

SELECT setval('estado_cartera_id_seq', (SELECT MAX(id) FROM estado_cartera));

INSERT INTO conjunto (id, nombre, nit, ciudad, activo) VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Conjunto Demo', '900123456', 'Bogotá', TRUE);

INSERT INTO torre (id, conjunto_id, nombre) VALUES
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'A');

INSERT INTO zona (id, conjunto_id, nombre, descripcion) VALUES
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Gimnasio', 'Zona de gimnasio');

INSERT INTO apartamento (id, conjunto_id, torre_id, numero) VALUES
    ('dddddddd-dddd-dddd-dddd-dddddddddddd', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '101');

INSERT INTO cartera (id, apartamento_id, estado_cartera_id, saldo) VALUES
    ('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', 'dddddddd-dddd-dddd-dddd-dddddddddddd', 1, 0);

INSERT INTO residente (id, conjunto_id, apartamento_id, nombre, documento, activo) VALUES
    ('ffffffff-ffff-ffff-ffff-ffffffffffff', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'dddddddd-dddd-dddd-dddd-dddddddddddd', 'Ana Pérez', 'CC1001', TRUE);

INSERT INTO credencial_nfc (id, residente_id, uid_nfc, tipo, activa) VALUES
    ('11111111-1111-1111-1111-111111111111', 'ffffffff-ffff-ffff-ffff-ffffffffffff', '04A1B2C3D4E5F6', 'TARJETA', TRUE);

INSERT INTO dispositivo (id, conjunto_id, zona_id, nombre, serial, activo) VALUES
    ('22222222-2222-2222-2222-222222222222', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'cccccccc-cccc-cccc-cccc-cccccccccccc', 'Chapa Gimnasio', 'GYM-001', TRUE);

INSERT INTO permiso_zona (zona_id, estado_cartera_id, permitido) VALUES
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 1, TRUE),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 2, FALSE),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 3, FALSE),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 4, FALSE);
