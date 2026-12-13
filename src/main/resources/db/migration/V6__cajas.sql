CREATE SCHEMA IF NOT EXISTS caja;

CREATE TABLE caja.caja (
    id_caja         BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    saldo           NUMERIC(19, 2) NOT NULL DEFAULT 0,
    estado          BOOLEAN DEFAULT TRUE,
    fecha_creacion  TIMESTAMP NOT NULL,
    CONSTRAINT uq_caja_nombre UNIQUE (nombre),
    CONSTRAINT ck_caja_saldo CHECK (saldo >= 0)
);

CREATE TABLE caja.movimiento (
    id_movimiento         BIGSERIAL PRIMARY KEY,
    id_caja               BIGINT NOT NULL REFERENCES caja.caja (id_caja),
    tipo                  VARCHAR(30) NOT NULL,
    monto                 NUMERIC(19, 2) NOT NULL,
    saldo_anterior        NUMERIC(19, 2) NOT NULL,
    saldo_posterior       NUMERIC(19, 2) NOT NULL,
    motivo                VARCHAR(255),
    id_cobro              BIGINT REFERENCES inmuebles.cobro (id_cobro),
    id_caja_contraparte   BIGINT REFERENCES caja.caja (id_caja),
    id_transferencia      BIGINT,
    fecha                 TIMESTAMP NOT NULL,
    CONSTRAINT ck_movimiento_tipo CHECK (tipo IN (
        'COBRO', 'INGRESO', 'EGRESO', 'GASTO', 'TRANSFERENCIA_ENTRADA', 'TRANSFERENCIA_SALIDA'
    )),
    CONSTRAINT ck_movimiento_monto CHECK (monto > 0)
);

CREATE INDEX idx_movimiento_caja_fecha
    ON caja.movimiento (id_caja, fecha DESC, id_movimiento DESC);

ALTER TABLE inmuebles.cobro
    ADD COLUMN IF NOT EXISTS id_caja BIGINT REFERENCES caja.caja (id_caja);

INSERT INTO personas.permiso (modulo, accion, descripcion) VALUES
    ('CAJAS', 'VER', 'Ver cajas'),
    ('CAJAS', 'CREAR', 'Crear cajas'),
    ('CAJAS', 'EDITAR', 'Editar cajas'),
    ('CAJAS', 'ELIMINAR', 'Eliminar cajas'),
    ('CAJAS', 'MOVER', 'Registrar movimientos de caja');

INSERT INTO personas.role_permiso (role_id, permiso_id)
SELECT r.id, p.id
FROM personas.role r
CROSS JOIN personas.permiso p
WHERE r.descripcion = 'ADMIN'
  AND p.modulo = 'CAJAS'
  AND NOT EXISTS (
      SELECT 1 FROM personas.role_permiso rp
      WHERE rp.role_id = r.id AND rp.permiso_id = p.id
  );
