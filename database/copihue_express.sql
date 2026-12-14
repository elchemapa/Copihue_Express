-- Generado por Oracle SQL Developer Data Modeler 19.2.0.182.1216
--   en:        2026-12-13 20:49:29 CLST
--   sitio:      Oracle Database 11g
--   tipo:      Oracle Database 11g

CREATE
    DATABASE copihue_express
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_bin;

USE
    copihue_express;

CREATE TABLE carga
(
    codigo          VARCHAR(9) NOT NULL,
    peso            INTEGER    NOT NULL,
    cantidad_bultos INTEGER    NOT NULL
);

ALTER TABLE carga
    ADD CONSTRAINT carga_pk PRIMARY KEY (codigo);

CREATE TABLE envio
(
    codigo         VARCHAR(9)  NOT NULL,
    descripcion    VARCHAR(60) NOT NULL,
    destinatario   VARCHAR(50) NOT NULL,
    ciudad_destino VARCHAR(50) NOT NULL,
    zona           VARCHAR(8)  NOT NULL,
    estado         VARCHAR(10) NOT NULL,
    remitente_rut  VARCHAR(10) NOT NULL
);

ALTER TABLE envio
    ADD CONSTRAINT envio_pk PRIMARY KEY (codigo);

CREATE TABLE paquete
(
    codigo VARCHAR(9) NOT NULL,
    peso   INTEGER    NOT NULL,
    tamano VARCHAR(7) NOT NULL
);

ALTER TABLE paquete
    ADD CONSTRAINT paquete_pk PRIMARY KEY (codigo);

CREATE TABLE remitente
(
    rut      VARCHAR(10) NOT NULL,
    nombre   VARCHAR(50) NOT NULL,
    telefono VARCHAR(9)  NOT NULL
);

ALTER TABLE remitente
    ADD CONSTRAINT remitente_pk PRIMARY KEY (rut);

CREATE TABLE sobre
(
    codigo         VARCHAR(9)  NOT NULL,
    cantidad_hojas INTEGER     NOT NULL,
    servicio       VARCHAR(11) NOT NULL
);

ALTER TABLE sobre
    ADD CONSTRAINT sobre_pk PRIMARY KEY (codigo);

ALTER TABLE sobre
    ADD CONSTRAINT sobre_cantidad_hojas_ck
        CHECK ( cantidad_hojas BETWEEN 1 AND 100);

ALTER TABLE sobre
    ADD CONSTRAINT sobre_servicio_ck
        CHECK ( servicio IN ('Normal', 'Certificado') );

ALTER TABLE carga
    ADD CONSTRAINT carga_envio_fk FOREIGN KEY (codigo)
        REFERENCES envio (codigo);

ALTER TABLE envio
    ADD CONSTRAINT envio_remitente_fk FOREIGN KEY (remitente_rut)
        REFERENCES remitente (rut);

ALTER TABLE paquete
    ADD CONSTRAINT paquete_envio_fk FOREIGN KEY (codigo)
        REFERENCES envio (codigo);

ALTER TABLE sobre
    ADD CONSTRAINT sobre_envio_fk FOREIGN KEY (codigo)
        REFERENCES envio (codigo);

ALTER TABLE paquete
    ADD CONSTRAINT paquete_peso_ck
        CHECK ( peso BETWEEN 1 AND 30);

ALTER TABLE paquete
    ADD CONSTRAINT paquete_tamano_ck
        CHECK ( tamano IN ('Pequeño', 'Mediano', 'Grande') );

ALTER TABLE carga
    ADD CONSTRAINT carga_peso_ck
        CHECK ( peso BETWEEN 31 AND 1000);

ALTER TABLE carga
    ADD CONSTRAINT carga_cantidad_bultos_ck
        CHECK (cantidad_bultos BETWEEN 1 AND 10);

ALTER TABLE envio
    ADD CONSTRAINT envio_zona_ck
        CHECK ( zona IN ('Local', 'Regional', 'Nacional') );

ALTER TABLE envio
    ADD CONSTRAINT envio_estado_ck
        CHECK ( estado IN ('Admitido', 'En bodega', 'En ruta', 'Entregado') );

ALTER TABLE remitente
    ADD CONSTRAINT remitente_telefono_ck
        CHECK ( telefono REGEXP '^[0-9]{9}$' );
ALTER TABLE remitente
    ADD CONSTRAINT remitente_rut_ck
        CHECK ( rut REGEXP '^[0-9]{7,8}-[0-9kK]$' );

ALTER TABLE remitente
    ADD CONSTRAINT remitente_nombre_ck
        CHECK ( CHAR_LENGTH(TRIM(nombre)) > 0 );

ALTER TABLE envio
    ADD CONSTRAINT envio_codigo_ck
        CHECK ( codigo REGEXP '^(SB|PQ|CG)-[0-9]{6}$' );

ALTER TABLE envio
    ADD CONSTRAINT envio_descripcion_ck
        CHECK ( CHAR_LENGTH(TRIM(descripcion)) > 0 );

ALTER TABLE envio
    ADD CONSTRAINT envio_destinatario_ck
        CHECK ( CHAR_LENGTH(TRIM(destinatario)) > 0 );

ALTER TABLE envio
    ADD CONSTRAINT envio_ciudad_destino_ck
        CHECK ( CHAR_LENGTH(TRIM(ciudad_destino)) > 0 );

ALTER TABLE sobre
    ADD CONSTRAINT sobre_codigo_ck
        CHECK ( codigo LIKE 'SB-%' );

ALTER TABLE paquete
    ADD CONSTRAINT paquete_codigo_ck
        CHECK ( codigo LIKE 'PQ-%' );

ALTER TABLE carga
    ADD CONSTRAINT carga_codigo_ck
        CHECK ( codigo LIKE 'CG-%' );

INSERT INTO remitente (rut, nombre, telefono)
VALUES ('12345678-K', 'Javier Aguayo', '123456789');

INSERT INTO remitente (rut, nombre, telefono)
VALUES ('87654321-9', 'Francisca Pinto', '912345678');

INSERT INTO remitente (rut, nombre, telefono)
VALUES ('34567890-2', 'Isidora Barriga', '132457680');

INSERT INTO envio
VALUES ('SB-000001', 'Documentos', 'Carlos Lopez',
        'Coyhaique', 'Nacional', 'Admitido', '12345678-K');

INSERT INTO envio
VALUES ('PQ-000001', 'Ropa', 'Ana Torres',
        'Concepcion', 'Local', 'En bodega', '12345678-K');

INSERT INTO envio
VALUES ('CG-000001', 'Maquinaria', 'Diego Rojas',
        'Santiago', 'Nacional', 'En ruta', '12345678-K');

INSERT INTO envio
VALUES ('SB-000002', 'Contratos', 'Luis Castro',
        'Talcahuano', 'Local', 'Entregado', '87654321-9');

INSERT INTO envio
VALUES ('PQ-000002', 'Libros', 'Camila Vera',
        'Aysen', 'Nacional', 'Admitido', '87654321-9');

INSERT INTO envio
VALUES ('CG-000002', 'Materiales', 'Pablo Diaz',
        'Los Angeles', 'Regional', 'En bodega', '34567890-2');

INSERT INTO sobre (codigo, cantidad_hojas, servicio)
VALUES ('SB-000001', 60, 'Certificado');

INSERT INTO sobre (codigo, cantidad_hojas, servicio)
VALUES ('SB-000002', 20, 'Normal');

INSERT INTO paquete (codigo, peso, tamano)
VALUES ('PQ-000001', 8, 'Mediano');

INSERT INTO paquete (codigo, peso, tamano)
VALUES ('PQ-000002', 15, 'Grande');

INSERT INTO carga (codigo, peso, cantidad_bultos)
VALUES ('CG-000001', 120, 3);

INSERT INTO carga (codigo, peso, cantidad_bultos)
VALUES ('CG-000002', 250, 5);

-- Informe de Resumen de Oracle SQL Developer Data Modeler:
--
-- CREATE TABLE                             5
-- CREATE INDEX                             0
-- ALTER TABLE                              9
-- CREATE VIEW                              0
-- ALTER VIEW                               0
-- CREATE PACKAGE                           0
-- CREATE PACKAGE BODY                      0
-- CREATE PROCEDURE                         0
-- CREATE FUNCTION     \                     0
-- CREATE TRIGGER                           0
-- ALTER TRIGGER                            0
-- CREATE COLLECTION TYPE                   0
-- CREATE STRUCTURED TYPE                   0
-- CREATE STRUCTURED TYPE BODY              0
-- CREATE CLUSTER                           0
-- CREATE CONTEXT                           0
-- CREATE DATABASE                          0
-- CREATE DIMENSION                         0
-- CREATE DIRECTORY                         0
-- CREATE DISK GROUP                        0
-- CREATE ROLE                              0
-- CREATE ROLLBACK SEGMENT                  0
-- CREATE SEQUENCE                          0
-- CREATE MATERIALIZED VIEW                 0
-- CREATE MATERIALIZED VIEW LOG             0
-- CREATE SYNONYM                           0
-- CREATE TABLESPACE                        0
-- CREATE USER                              0
--
-- DROP TABLESPACE                          0
-- DROP DATABASE                            0
--
-- REDACTION POLICY                         0
--
-- ORDS DROP SCHEMA                         0
-- ORDS ENABLE SCHEMA                       0
-- ORDS ENABLE OBJECT                       0
--
-- ERRORS                                   0
-- WARNINGS                                 0
