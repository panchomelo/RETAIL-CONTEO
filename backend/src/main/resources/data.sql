INSERT IGNORE INTO roles (id, rol) VALUES
    (1, 'Operador'),
    (2, 'Supervisor');

INSERT IGNORE INTO accesos (id, nombre) VALUES
    (1, 'Acceso 1'),
    (2, 'Acceso 2'),
    (3, 'Acceso 3'),
    (4, 'Acceso 4');

INSERT IGNORE INTO users (name, email, password, profile_image_uri, rol_id, activo)
VALUES ('Ana Rojas Pérez', 'ana.rojas@rinconsur.cl', 'Admin1234', NULL, 2, TRUE);
