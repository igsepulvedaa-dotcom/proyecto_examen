-- CASO 19 - VERDEURBANO (R2 / I2)
-- Instalación NO destructiva en una base NUEVA llamada verdeurbano_caso19.
-- No elimina ni modifica la base antigua llamada verdeurbano.
-- Se puede ejecutar dos veces: INSERT IGNORE evita duplicar los datos de ejemplo.
CREATE DATABASE IF NOT EXISTS verdeurbano_caso19 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE verdeurbano_caso19;

CREATE TABLE IF NOT EXISTS solicitante (
    codigo VARCHAR(8) NOT NULL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS estado (
    id TINYINT NOT NULL PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS solicitud (
    codigo VARCHAR(8) NOT NULL PRIMARY KEY,
    tipo ENUM('PODA','RIEGO') NOT NULL,
    solicitante_codigo VARCHAR(8) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    visitas INT NOT NULL CHECK (visitas BETWEEN 1 AND 100),
    estado_id TINYINT NOT NULL DEFAULT 1,
    CONSTRAINT fk_solicitud_solicitante FOREIGN KEY (solicitante_codigo)
        REFERENCES solicitante(codigo),
    CONSTRAINT fk_solicitud_estado FOREIGN KEY (estado_id)
        REFERENCES estado(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS poda (
    solicitud_codigo VARCHAR(8) NOT NULL PRIMARY KEY,
    plantas INT NOT NULL CHECK (plantas BETWEEN 1 AND 500),
    altura ENUM('BAJA','ALTA') NOT NULL,
    CONSTRAINT fk_poda_solicitud FOREIGN KEY (solicitud_codigo)
        REFERENCES solicitud(codigo) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS riego (
    solicitud_codigo VARCHAR(8) NOT NULL PRIMARY KEY,
    sistema ENUM('Goteo','Aspersión') NOT NULL,
    sector ENUM('Interior','Exterior') NOT NULL,
    CONSTRAINT fk_riego_solicitud FOREIGN KEY (solicitud_codigo)
        REFERENCES solicitud(codigo) ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT IGNORE INTO estado (id,nombre) VALUES
    (1,'PENDIENTE'), (2,'EN PROCESO'), (3,'FINALIZADA');

-- Todos los datos son ficticios.
INSERT IGNORE INTO solicitante (codigo,nombre,correo) VALUES
    ('ENT-0001','María Jardines','maria@ejemplo.cl'),
    ('ENT-0002','Pedro Flores','pedro@ejemplo.cl'),
    ('ENT-0003','Comunidad Verde','contacto@ejemplo.cl');

-- Los estados 2 y 3 representan solicitudes que fueron actualizadas previamente.
INSERT IGNORE INTO solicitud (codigo,tipo,solicitante_codigo,descripcion,visitas,estado_id) VALUES
    ('JAR-0001','PODA','ENT-0001','Poda de diez plantas altas',2,1),
    ('JAR-0002','RIEGO','ENT-0002','Riego por aspersión en exterior',3,1),
    ('JAR-0003','PODA','ENT-0003','Mantenimiento de plantas bajas',1,2),
    ('JAR-0004','RIEGO','ENT-0001','Riego por goteo en interior',2,3);

INSERT IGNORE INTO poda (solicitud_codigo,plantas,altura) VALUES
    ('JAR-0001',10,'ALTA'),
    ('JAR-0003',40,'BAJA');

INSERT IGNORE INTO riego (solicitud_codigo,sistema,sector) VALUES
    ('JAR-0002','Aspersión','Exterior'),
    ('JAR-0004','Goteo','Interior');
