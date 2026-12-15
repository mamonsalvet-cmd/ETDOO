SET NAMES utf8mb4;
USE copihue_express;

INSERT INTO remitente (rut, nombre_completo, telefono)
VALUES ('15432876-5', 'Ignacio Maldonado', '987654321');

INSERT INTO remitente (rut, nombre_completo, telefono)
VALUES ('18765432-K', 'Matías Fuentes', '912345678');

INSERT INTO remitente (rut, nombre_completo, telefono)
VALUES ('12987654-3', 'Valentina Soprano', '941223344');

INSERT INTO envio (codigo_seguimiento, tipo_envio, descripcion, nombre_destinatario, ciudad_destino, zona_destino, estado, remitente_rut, cantidad_hojas, tipo_servicio, peso_kilos, tamano_paquete, cantidad_bultos)
VALUES ('SB-000101', 'Sobre', 'Contrato arriendo firmado', 'Andrea Morales', 'Concepción', 'Local', 'Admitido', '15432876-5', 15, 'Certificado', NULL, NULL, NULL);

INSERT INTO envio (codigo_seguimiento, tipo_envio, descripcion, nombre_destinatario, ciudad_destino, zona_destino, estado, remitente_rut, cantidad_hojas, tipo_servicio, peso_kilos, tamano_paquete, cantidad_bultos)
VALUES ('PQ-100201', 'Paquete', 'Repuestos electrónicos', 'Rodrigo Silva', 'Los Ángeles', 'Regional', 'En bodega', '15432876-5', NULL, NULL, 8, 'Mediano', NULL);

INSERT INTO envio (codigo_seguimiento, tipo_envio, descripcion, nombre_destinatario, ciudad_destino, zona_destino, estado, remitente_rut, cantidad_hojas, tipo_servicio, peso_kilos, tamano_paquete, cantidad_bultos)
VALUES ('CG-200301', 'Carga', 'Cajas con insumos agrícolas', 'Agrícola Ñuble', 'Chillán', 'Nacional', 'En ruta', '15432876-5', NULL, NULL, 120, NULL, 3);

INSERT INTO envio (codigo_seguimiento, tipo_envio, descripcion, nombre_destinatario, ciudad_destino, zona_destino, estado, remitente_rut, cantidad_hojas, tipo_servicio, peso_kilos, tamano_paquete, cantidad_bultos)
VALUES ('PQ-100202', 'Paquete', 'Libros universitarios', 'Diego Muñoz', 'Talcahuano', 'Local', 'Entregado', '18765432-K', NULL, NULL, 4, 'Pequeño', NULL);
