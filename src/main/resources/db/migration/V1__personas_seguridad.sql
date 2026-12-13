CREATE SCHEMA IF NOT EXISTS personas;
CREATE SCHEMA IF NOT EXISTS compras;

CREATE TABLE personas.persona (
    id_persona BIGSERIAL PRIMARY KEY,
    nombre       VARCHAR(255),
    apellido     VARCHAR(255),
    documento    VARCHAR(255),
    email        VARCHAR(255),
    telefono     VARCHAR(255),
    direccion    VARCHAR(255),
    estado       VARCHAR(255)
);

CREATE TABLE personas.funcionario (
    id_funcionario BIGSERIAL PRIMARY KEY,
    id_persona     BIGINT NOT NULL UNIQUE REFERENCES personas.persona (id_persona),
    sueldo         NUMERIC(19, 2),
    sector         VARCHAR(255),
    fecha_ingreso  DATE,
    face_prueba    BOOLEAN DEFAULT FALSE,
    estado         BOOLEAN DEFAULT TRUE
);

CREATE TABLE personas.cliente (
    id_cliente        BIGSERIAL PRIMARY KEY,
    id_persona        BIGINT NOT NULL UNIQUE REFERENCES personas.persona (id_persona),
    ruc               VARCHAR(50),
    tipo_cliente      VARCHAR(50),
    limite_credito    NUMERIC(19, 2),
    fecha_registro    DATE,
    observaciones     VARCHAR(500),
    estado            BOOLEAN DEFAULT TRUE
);

CREATE TABLE personas.propietario (
    id_propietario    BIGSERIAL PRIMARY KEY,
    id_persona        BIGINT NOT NULL UNIQUE REFERENCES personas.persona (id_persona),
    ruc               VARCHAR(50),
    tipo_propietario  VARCHAR(50),
    observaciones     VARCHAR(500),
    estado            BOOLEAN DEFAULT TRUE
);

CREATE TABLE personas.usuario (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(255),
    password        VARCHAR(255),
    email           VARCHAR(255),
    activo          BOOLEAN,
    id_funcionario  BIGINT UNIQUE REFERENCES personas.funcionario (id_funcionario),
    id_propietario  BIGINT UNIQUE REFERENCES personas.propietario (id_propietario),
    CONSTRAINT usuario_titular_unico CHECK (
        (id_funcionario IS NOT NULL AND id_propietario IS NULL)
        OR (id_funcionario IS NULL AND id_propietario IS NOT NULL)
    )
);

CREATE UNIQUE INDEX uq_usuario_username ON personas.usuario (username);

CREATE TABLE personas.role (
    id           BIGSERIAL PRIMARY KEY,
    descripcion  VARCHAR(255),
    activo       VARCHAR(255)
);

CREATE TABLE personas.permiso (
    id           BIGSERIAL PRIMARY KEY,
    modulo       VARCHAR(255),
    accion       VARCHAR(255),
    descripcion  VARCHAR(255)
);

CREATE TABLE personas.usuario_role (
    usuario_id BIGINT NOT NULL REFERENCES personas.usuario (id),
    role_id    BIGINT NOT NULL REFERENCES personas.role (id),
    PRIMARY KEY (usuario_id, role_id)
);

CREATE TABLE personas.role_permiso (
    role_id    BIGINT NOT NULL REFERENCES personas.role (id),
    permiso_id BIGINT NOT NULL REFERENCES personas.permiso (id),
    PRIMARY KEY (role_id, permiso_id)
);

CREATE TABLE personas.resetear_contrasenha (
    id          BIGSERIAL PRIMARY KEY,
    token       VARCHAR(255),
    expiracion  TIMESTAMP,
    usado       BOOLEAN,
    usuario_id  BIGINT REFERENCES personas.usuario (id)
);

CREATE TABLE compras.proveedor (
    id_proveedor              BIGSERIAL PRIMARY KEY,
    id_persona                BIGINT UNIQUE REFERENCES personas.persona (id_persona),
    tipo_persona              VARCHAR(20) NOT NULL,
    nombre                    VARCHAR(255),
    apellido                  VARCHAR(255),
    razon_social              VARCHAR(255),
    nombre_comercial          VARCHAR(255),
    nombre_fantasia           VARCHAR(255),
    ruc                       VARCHAR(50) NOT NULL UNIQUE,
    documento                 VARCHAR(50),
    direccion                 VARCHAR(255),
    telefono                  VARCHAR(255),
    email                     VARCHAR(255),
    ciudad                    VARCHAR(255),
    pais                      VARCHAR(255),
    codigo_postal             VARCHAR(50),
    sitio_web                 VARCHAR(255),
    observaciones             TEXT,
    activo                    BOOLEAN DEFAULT TRUE,
    fecha_registro            TIMESTAMP,
    fecha_ultima_modificacion TIMESTAMP
);
