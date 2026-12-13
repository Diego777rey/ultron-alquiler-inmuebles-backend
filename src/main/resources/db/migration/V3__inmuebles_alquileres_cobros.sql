ALTER TABLE personas.cliente
    ADD COLUMN IF NOT EXISTS es_inquilino BOOLEAN DEFAULT FALSE;

CREATE SCHEMA IF NOT EXISTS inmuebles;

CREATE TABLE inmuebles.categoria (
    id_categoria BIGSERIAL PRIMARY KEY,
    nombre       VARCHAR(120) NOT NULL,
    tipo         VARCHAR(20)  NOT NULL,
    estado       BOOLEAN DEFAULT TRUE,
    CONSTRAINT uq_categoria_tipo_nombre UNIQUE (tipo, nombre),
    CONSTRAINT ck_categoria_tipo CHECK (tipo IN ('CASA', 'PASTURA', 'BOSQUE'))
);

CREATE TABLE inmuebles.inmueble (
    id_inmueble           BIGSERIAL PRIMARY KEY,
    nombre                VARCHAR(200) NOT NULL,
    ubicacion             VARCHAR(255),
    tipo                  VARCHAR(20) NOT NULL,
    tiene_casa            BOOLEAN DEFAULT FALSE,
    id_categoria_casa     BIGINT REFERENCES inmuebles.categoria (id_categoria),
    precio_casa           NUMERIC(19, 2),
    hectareas_totales     NUMERIC(12, 4),
    hectareas_mecanizada  NUMERIC(12, 4),
    precio_mecanizada     NUMERIC(19, 2),
    id_categoria_pastura  BIGINT REFERENCES inmuebles.categoria (id_categoria),
    hectareas_pastura     NUMERIC(12, 4),
    precio_pastura        NUMERIC(19, 2),
    id_categoria_bosque   BIGINT REFERENCES inmuebles.categoria (id_categoria),
    hectareas_bosque      NUMERIC(12, 4),
    observaciones         VARCHAR(500),
    estado                BOOLEAN DEFAULT TRUE,
    CONSTRAINT ck_inmueble_tipo CHECK (tipo IN ('TERRENO', 'LOTE'))
);

CREATE TABLE inmuebles.alquiler (
    id_alquiler          BIGSERIAL PRIMARY KEY,
    id_inmueble          BIGINT NOT NULL REFERENCES inmuebles.inmueble (id_inmueble),
    parte                VARCHAR(20) NOT NULL,
    id_cliente           BIGINT NOT NULL REFERENCES personas.cliente (id_cliente),
    fecha_inicio         DATE NOT NULL,
    precio               NUMERIC(19, 2) NOT NULL,
    periodicidad         VARCHAR(20) NOT NULL,
    cantidad_inquilinos  INTEGER DEFAULT 0,
    estado               VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_fin            DATE,
    CONSTRAINT ck_alquiler_parte CHECK (parte IN ('CASA', 'PASTURA', 'MECANIZADA')),
    CONSTRAINT ck_alquiler_periodicidad CHECK (periodicidad IN ('MENSUAL', 'SEMESTRAL', 'ANUAL')),
    CONSTRAINT ck_alquiler_estado CHECK (estado IN ('ACTIVO', 'FINALIZADO'))
);

CREATE UNIQUE INDEX uq_alquiler_parte_activa
    ON inmuebles.alquiler (id_inmueble, parte)
    WHERE estado = 'ACTIVO';

CREATE TABLE inmuebles.inquilino (
    id_inquilino BIGSERIAL PRIMARY KEY,
    id_alquiler  BIGINT NOT NULL REFERENCES inmuebles.alquiler (id_alquiler),
    id_cliente   BIGINT NOT NULL REFERENCES personas.cliente (id_cliente),
    CONSTRAINT uq_inquilino_alquiler_cliente UNIQUE (id_alquiler, id_cliente)
);

CREATE TABLE inmuebles.cobro (
    id_cobro   BIGSERIAL PRIMARY KEY,
    id_cliente BIGINT NOT NULL REFERENCES personas.cliente (id_cliente),
    fecha      TIMESTAMP NOT NULL,
    monto      NUMERIC(19, 2) NOT NULL
);

CREATE TABLE inmuebles.deuda (
    id_deuda     BIGSERIAL PRIMARY KEY,
    id_alquiler  BIGINT NOT NULL REFERENCES inmuebles.alquiler (id_alquiler),
    periodo      DATE NOT NULL,
    monto        NUMERIC(19, 2) NOT NULL,
    estado       VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_cobro  TIMESTAMP,
    id_cobro     BIGINT REFERENCES inmuebles.cobro (id_cobro),
    CONSTRAINT uq_deuda_alquiler_periodo UNIQUE (id_alquiler, periodo),
    CONSTRAINT ck_deuda_estado CHECK (estado IN ('PENDIENTE', 'COBRADA'))
);

INSERT INTO personas.permiso (modulo, accion, descripcion) VALUES
    ('INMUEBLES', 'VER', 'Ver inmuebles'),
    ('INMUEBLES', 'CREAR', 'Crear inmuebles'),
    ('INMUEBLES', 'EDITAR', 'Editar inmuebles'),
    ('INMUEBLES', 'ELIMINAR', 'Eliminar inmuebles'),
    ('CATEGORIAS', 'VER', 'Ver categorías'),
    ('CATEGORIAS', 'CREAR', 'Crear categorías'),
    ('CATEGORIAS', 'EDITAR', 'Editar categorías'),
    ('CATEGORIAS', 'ELIMINAR', 'Eliminar categorías'),
    ('ALQUILERES', 'VER', 'Ver alquileres'),
    ('ALQUILERES', 'CREAR', 'Crear alquileres'),
    ('ALQUILERES', 'EDITAR', 'Editar alquileres'),
    ('INQUILINOS', 'VER', 'Ver inquilinos'),
    ('INQUILINOS', 'CREAR', 'Asignar inquilinos'),
    ('INQUILINOS', 'ELIMINAR', 'Quitar inquilinos'),
    ('COBROS', 'VER', 'Ver cobros'),
    ('COBROS', 'CREAR', 'Registrar cobros');

INSERT INTO personas.role_permiso (role_id, permiso_id)
SELECT r.id, p.id
FROM personas.role r
CROSS JOIN personas.permiso p
WHERE r.descripcion = 'ADMIN'
  AND p.modulo IN ('INMUEBLES', 'CATEGORIAS', 'ALQUILERES', 'INQUILINOS', 'COBROS')
  AND NOT EXISTS (
      SELECT 1 FROM personas.role_permiso rp
      WHERE rp.role_id = r.id AND rp.permiso_id = p.id
  );
