-- Esquema de Ágora UdeA. Este archivo es idempotente para desarrollo local.
DROP TABLE IF EXISTS reporte, material_archivo, material_academico, membresia, comunidad,
    comentario, publicacion, categoria, perfil_interes, perfil, sesion, usuario,
    asignatura, programa_academico CASCADE;

CREATE TABLE programa_academico (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL
);
CREATE UNIQUE INDEX uq_programa_nombre_ci ON programa_academico (LOWER(nombre));

CREATE TABLE asignatura (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    programa_id BIGINT NOT NULL REFERENCES programa_academico(id)
);

CREATE TABLE usuario (
    id UUID PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(254) NOT NULL,
    contrasena_hash VARCHAR(100) NOT NULL,
    programa_id BIGINT NOT NULL REFERENCES programa_academico(id),
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('ESTUDIANTE', 'ADMINISTRADOR')),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'SUSPENDIDO')),
    intentos_fallidos INTEGER NOT NULL DEFAULT 0 CHECK (intentos_fallidos >= 0),
    bloqueado_hasta TIMESTAMPTZ,
    fecha_registro TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX uq_usuario_correo_ci ON usuario (LOWER(correo));

CREATE TABLE sesion (
    token_hash CHAR(64) PRIMARY KEY,
    usuario_id UUID NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    expira_en TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_sesion_usuario ON sesion(usuario_id);

CREATE TABLE perfil (
    usuario_id UUID PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE,
    semestre INTEGER NOT NULL DEFAULT 1 CHECK (semestre > 0),
    descripcion VARCHAR(300) NOT NULL DEFAULT '',
    foto BYTEA,
    foto_tipo VARCHAR(50)
);

CREATE TABLE perfil_interes (
    usuario_id UUID NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    interes VARCHAR(100) NOT NULL,
    PRIMARY KEY (usuario_id, interes)
);

CREATE TABLE categoria (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE publicacion (
    id BIGSERIAL PRIMARY KEY,
    autor_id UUID NOT NULL REFERENCES usuario(id),
    categoria_id BIGINT NOT NULL REFERENCES categoria(id),
    titulo VARCHAR(100) NOT NULL,
    contenido TEXT NOT NULL,
    fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVA' CHECK (estado IN ('ACTIVA', 'ELIMINADA'))
);
CREATE INDEX idx_publicacion_fecha ON publicacion(fecha DESC);
CREATE INDEX idx_publicacion_categoria ON publicacion(categoria_id);

CREATE TABLE comentario (
    id BIGSERIAL PRIMARY KEY,
    publicacion_id BIGINT NOT NULL REFERENCES publicacion(id) ON DELETE CASCADE,
    autor_id UUID NOT NULL REFERENCES usuario(id),
    contenido VARCHAR(500) NOT NULL,
    fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_comentario_publicacion ON comentario(publicacion_id);

CREATE TABLE material_academico (
    id BIGSERIAL PRIMARY KEY,
    autor_id UUID NOT NULL REFERENCES usuario(id),
    asignatura_id BIGINT NOT NULL REFERENCES asignatura(id),
    programa_id BIGINT NOT NULL REFERENCES programa_academico(id),
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT NOT NULL DEFAULT '',
    nombre_archivo VARCHAR(255) NOT NULL,
    tipo_archivo VARCHAR(100) NOT NULL,
    tamano_bytes BIGINT NOT NULL CHECK (tamano_bytes > 0 AND tamano_bytes <= 20971520),
    fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_material_asignatura ON material_academico(asignatura_id);

CREATE TABLE material_archivo (
    material_id BIGINT PRIMARY KEY REFERENCES material_academico(id) ON DELETE CASCADE,
    contenido BYTEA NOT NULL
);

CREATE TABLE comunidad (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(300) NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('Carrera', 'Interés', 'Proyecto', 'Actividad')),
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX uq_comunidad_nombre_ci ON comunidad (LOWER(nombre));

CREATE TABLE membresia (
    comunidad_id BIGINT NOT NULL REFERENCES comunidad(id) ON DELETE CASCADE,
    usuario_id UUID NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (comunidad_id, usuario_id)
);
CREATE INDEX idx_membresia_usuario ON membresia(usuario_id);

ALTER TABLE publicacion ADD COLUMN IF NOT EXISTS atributos JSONB NOT NULL DEFAULT '{}';
ALTER TABLE publicacion ADD COLUMN IF NOT EXISTS imagen TEXT;
CREATE INDEX IF NOT EXISTS idx_publicacion_autor_fecha ON publicacion(autor_id, fecha DESC);

CREATE TABLE IF NOT EXISTS reporte (
    id BIGSERIAL PRIMARY KEY,
    publicacion_id BIGINT NOT NULL REFERENCES publicacion(id) ON DELETE CASCADE,
    reportante_id UUID NOT NULL REFERENCES usuario(id),
    motivo TEXT NOT NULL,
    comentario TEXT,
    fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado TEXT NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','RESUELTO','DESCARTADO')),
    UNIQUE(publicacion_id, reportante_id)
);
CREATE INDEX IF NOT EXISTS idx_reporte_estado ON reporte(estado, fecha);
