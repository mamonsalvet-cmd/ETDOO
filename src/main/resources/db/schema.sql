SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS copihue_express
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE copihue_express;

DROP TABLE IF EXISTS envio;
DROP TABLE IF EXISTS remitente;

CREATE TABLE remitente (
                           rut VARCHAR(12) NOT NULL PRIMARY KEY,
                           nombre_completo VARCHAR(100) NOT NULL,
                           telefono VARCHAR(9) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE envio (
                       codigo_seguimiento VARCHAR(10) NOT NULL PRIMARY KEY,
                       tipo_envio VARCHAR(10) NOT NULL,
                       descripcion VARCHAR(60) NOT NULL,
                       nombre_destinatario VARCHAR(100) NOT NULL,
                       ciudad_destino VARCHAR(80) NOT NULL,
                       zona_destino VARCHAR(15) NOT NULL,
                       estado VARCHAR(15) NOT NULL,
                       remitente_rut VARCHAR(12) NOT NULL,
                       cantidad_hojas INT(11) NULL,
                       tipo_servicio VARCHAR(15) NULL,
                       peso_kilos INT(11) NULL,
                       tamano_paquete VARCHAR(15) NULL,
                       cantidad_bultos INT(11) NULL,
                       CONSTRAINT fk_envio_remitente FOREIGN KEY (remitente_rut)
                           REFERENCES remitente(rut)
                           ON UPDATE CASCADE
                           ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
