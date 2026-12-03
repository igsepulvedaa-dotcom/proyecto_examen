CREATE DATABASE IF NOT EXISTS verdeurbano;
USE verdeurbano;

DROP TABLE IF EXISTS solicitud;
CREATE TABLE solicitud (
  codigo    VARCHAR(10)  PRIMARY KEY,
  tipo      ENUM('PODA','RIEGO') NOT NULL,
  cliente   VARCHAR(100) NOT NULL,
  direccion VARCHAR(150) NOT NULL,
  fecha     DATE         NOT NULL,
  estado    VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
  cantidad  INT          NOT NULL,
  factor    DOUBLE       NOT NULL,
  valor     DOUBLE       NOT NULL
);

INSERT INTO solicitud (codigo,tipo,cliente,direccion,fecha,estado,cantidad,factor,valor) VALUES
('PO-001','PODA','María González','Av. Providencia 1234, Providencia','2026-11-20','PENDIENTE',3,2.5,36000),
('PO-002','PODA','Jorge Contreras','Los Leones 450, Ñuñoa','2026-11-22','EN PROCESO',2,4.0,34000),
('RI-001','RIEGO','Comunidad Los Aromos','Gran Avenida 8890, San Miguel','2026-11-25','PENDIENTE',80,2,24000),
('RI-002','RIEGO','Paula Soto','Irarrázaval 2100, Ñuñoa','2026-11-28','FINALIZADA',150,3,43500);
