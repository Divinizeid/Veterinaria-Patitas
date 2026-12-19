-- =====================================================================
-- Clínica Veterinaria Patitas - Base de datos (MySQL 8 / MariaDB de XAMPP)
-- Crea la base de datos veterinaria_patitas, sus tablas y datos de prueba.
-- Herencia en una sola tabla (atencion) con columna id_tipo.
-- Todos los datos son ficticios.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS veterinaria_patitas;
CREATE DATABASE veterinaria_patitas CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE veterinaria_patitas;

-- Catálogo de tipos de atención
CREATE TABLE tipo_atencion (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    prefijo      CHAR(2)      NOT NULL,
    CONSTRAINT pk_tipo_atencion PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_atencion_descripcion UNIQUE (descripcion),
    CONSTRAINT uq_tipo_atencion_prefijo UNIQUE (prefijo)
);

-- Mascotas con los datos de su tutor (entidad relacionada).
CREATE TABLE mascota (
    id              INT          NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(40)  NOT NULL,
    especie         VARCHAR(10)  NOT NULL,
    edad            INT          NOT NULL,
    nombre_tutor    VARCHAR(60)  NOT NULL,
    telefono_tutor  CHAR(12)     NOT NULL,
    CONSTRAINT pk_mascota PRIMARY KEY (id),
    CONSTRAINT ck_mascota_especie CHECK (especie IN ('Perro', 'Gato', 'Otro')),
    CONSTRAINT ck_mascota_edad CHECK (edad BETWEEN 0 AND 30)
);

-- Atenciones. Una mascota puede tener muchas atenciones (FK mascota_id).
-- motivo y duracion_min se usan solo para consultas;
-- vacuna y numero_dosis solo para vacunaciones;
-- tipo_cirugia y peso_kg solo para cirugías.
CREATE TABLE atencion (
    codigo        CHAR(7)       NOT NULL,
    id_tipo       INT           NOT NULL,
    fecha         DATE          NOT NULL,
    veterinario   VARCHAR(60)   NOT NULL,
    mascota_id    INT           NOT NULL,
    observacion   VARCHAR(200)  NULL,
    estado        VARCHAR(15)   NOT NULL DEFAULT 'Agendada',
    motivo        VARCHAR(20)   NULL,
    duracion_min  INT           NULL,
    vacuna        VARCHAR(20)   NULL,
    numero_dosis  INT           NULL,
    tipo_cirugia  VARCHAR(30)   NULL,
    peso_kg       DECIMAL(5,2)  NULL,
    CONSTRAINT pk_atencion PRIMARY KEY (codigo),
    CONSTRAINT fk_atencion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_atencion (id_tipo),
    CONSTRAINT fk_atencion_mascota FOREIGN KEY (mascota_id) REFERENCES mascota (id),
    CONSTRAINT ck_atencion_estado CHECK (estado IN ('Agendada', 'En atención', 'Atendida', 'Pagada')),
    CONSTRAINT ck_atencion_duracion CHECK (duracion_min IS NULL OR duracion_min BETWEEN 15 AND 60),
    CONSTRAINT ck_atencion_dosis CHECK (numero_dosis IS NULL OR numero_dosis BETWEEN 1 AND 3),
    CONSTRAINT ck_atencion_peso CHECK (peso_kg IS NULL OR peso_kg BETWEEN 0.5 AND 80.0)
);

-- Datos iniciales del catálogo
INSERT INTO tipo_atencion (id_tipo, descripcion, prefijo) VALUES (1, 'Consulta', 'CO');
INSERT INTO tipo_atencion (id_tipo, descripcion, prefijo) VALUES (2, 'Vacunación', 'VA');
INSERT INTO tipo_atencion (id_tipo, descripcion, prefijo) VALUES (3, 'Cirugía', 'CI');

-- Datos de prueba (ficticios)
INSERT INTO mascota (nombre, especie, edad, nombre_tutor, telefono_tutor) VALUES
    ('Kira',   'Perro', 4, 'Camila Fuentes',  '+56987654321'),
    ('Michi',  'Gato',  2, 'Tomás Aravena',   '+56912345678'),
    ('Rocky',  'Perro', 9, 'Valentina Soto',  '+56955511122');

-- Consulta General de 45 min: 15.000 + 15 x 300 = 19.500
INSERT INTO atencion (codigo, id_tipo, fecha, veterinario, mascota_id, observacion, estado, motivo, duracion_min)
VALUES ('CO-1001', 1, '2026-12-10', 'Dra. Paula Rojas', 1, 'Revisión general anual', 'Agendada', 'General', 45);

-- Vacunación Óctuple, dosis 2: 16.000 + 3.000 = 19.000
INSERT INTO atencion (codigo, id_tipo, fecha, veterinario, mascota_id, observacion, estado, vacuna, numero_dosis)
VALUES ('VA-2457', 2, '2026-12-10', 'Dr. Martín Lagos', 1, NULL, 'En atención', 'Óctuple', 2);

-- Vacunación Triple felina, dosis 3: 14.000 + 3.000 = 17.000
INSERT INTO atencion (codigo, id_tipo, fecha, veterinario, mascota_id, observacion, estado, vacuna, numero_dosis)
VALUES ('VA-2458', 2, '2026-12-11', 'Dr. Martín Lagos', 2, 'Última dosis del esquema', 'Atendida', 'Triple felina', 3);

-- Cirugía Esterilización, 4,5 kg: 90.000 + 4,5 x 1.500 = 96.750
INSERT INTO atencion (codigo, id_tipo, fecha, veterinario, mascota_id, observacion, estado, tipo_cirugia, peso_kg)
VALUES ('CI-3001', 3, '2026-12-14', 'Dra. Paula Rojas', 2, 'Ayuno de 12 horas', 'Agendada', 'Esterilización', 4.5);

-- Consulta Urgencia de 20 min, ya pagada: 25.000
INSERT INTO atencion (codigo, id_tipo, fecha, veterinario, mascota_id, observacion, estado, motivo, duracion_min)
VALUES ('CO-1002', 1, '2026-12-09', 'Dr. Martín Lagos', 3, 'Ingirió un objeto extraño', 'Pagada', 'Urgencia', 20);

-- Consultas útiles para comprobar la persistencia:
-- SELECT * FROM mascota;
-- SELECT a.codigo, t.descripcion AS tipo, m.nombre AS mascota, a.estado
-- FROM atencion a JOIN tipo_atencion t ON t.id_tipo = a.id_tipo JOIN mascota m ON m.id = a.mascota_id;
