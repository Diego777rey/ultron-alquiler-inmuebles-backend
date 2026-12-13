INSERT INTO personas.permiso (modulo, accion, descripcion) VALUES
    ('CLIENTES', 'VER', 'Ver clientes'),
    ('CLIENTES', 'CREAR', 'Crear clientes'),
    ('CLIENTES', 'EDITAR', 'Editar clientes'),
    ('CLIENTES', 'ELIMINAR', 'Eliminar clientes'),
    ('FUNCIONARIOS', 'VER', 'Ver funcionarios'),
    ('FUNCIONARIOS', 'CREAR', 'Crear funcionarios'),
    ('FUNCIONARIOS', 'EDITAR', 'Editar funcionarios'),
    ('FUNCIONARIOS', 'ELIMINAR', 'Eliminar funcionarios'),
    ('PROPIETARIOS', 'VER', 'Ver propietarios'),
    ('PROPIETARIOS', 'CREAR', 'Crear propietarios'),
    ('PROPIETARIOS', 'EDITAR', 'Editar propietarios'),
    ('PROPIETARIOS', 'ELIMINAR', 'Eliminar propietarios'),
    ('PROVEEDORES', 'VER', 'Ver proveedores'),
    ('PROVEEDORES', 'CREAR', 'Crear proveedores'),
    ('PROVEEDORES', 'EDITAR', 'Editar proveedores'),
    ('PROVEEDORES', 'ELIMINAR', 'Eliminar proveedores'),
    ('USUARIOS', 'VER', 'Ver usuarios'),
    ('USUARIOS', 'CREAR', 'Crear usuarios'),
    ('USUARIOS', 'EDITAR', 'Editar usuarios'),
    ('USUARIOS', 'ELIMINAR', 'Eliminar usuarios'),
    ('ROLES', 'VER', 'Ver roles'),
    ('ROLES', 'CREAR', 'Crear roles'),
    ('ROLES', 'EDITAR', 'Editar roles'),
    ('ROLES', 'ELIMINAR', 'Eliminar roles');

INSERT INTO personas.role (descripcion, activo) VALUES
    ('ADMIN', 'ACTIVO'),
    ('OPERADOR', 'ACTIVO');

INSERT INTO personas.role_permiso (role_id, permiso_id)
SELECT r.id, p.id
FROM personas.role r
CROSS JOIN personas.permiso p
WHERE r.descripcion = 'ADMIN';

INSERT INTO personas.role_permiso (role_id, permiso_id)
SELECT r.id, p.id
FROM personas.role r
JOIN personas.permiso p ON p.accion = 'VER'
WHERE r.descripcion = 'OPERADOR';

INSERT INTO personas.persona (nombre, apellido, documento, email, telefono, direccion, estado)
VALUES ('ADMINISTRADOR', 'SISTEMA', '0000000', 'admin@ultron.local', '000000', 'ASUNCION', 'ACTIVO');

INSERT INTO personas.funcionario (id_persona, sueldo, sector, fecha_ingreso, face_prueba, estado)
SELECT id_persona, 0, 'ADMINISTRACION', CURRENT_DATE, FALSE, TRUE
FROM personas.persona
WHERE documento = '0000000';

INSERT INTO personas.cliente (id_persona, ruc, tipo_cliente, fecha_registro, estado)
SELECT id_persona, '0000000', 'PERSONA FISICA', CURRENT_DATE, TRUE
FROM personas.persona
WHERE documento = '0000000';

-- Contraseña inicial: Admin123!
INSERT INTO personas.usuario (username, password, email, activo, id_funcionario)
SELECT 'ADMIN', '$2b$10$YrXmU4RB1kwLLTL09rkOsu18Dzdk.CYxPD8/TqN06ZHCzpI7o5Equ', 'admin@ultron.local', TRUE, f.id_funcionario
FROM personas.funcionario f
JOIN personas.persona p ON p.id_persona = f.id_persona
WHERE p.documento = '0000000';

INSERT INTO personas.usuario_role (usuario_id, role_id)
SELECT u.id, r.id
FROM personas.usuario u
JOIN personas.role r ON r.descripcion = 'ADMIN'
WHERE u.username = 'ADMIN';
