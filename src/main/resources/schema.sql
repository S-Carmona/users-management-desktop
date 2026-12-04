-- ============================================================================
-- DDL & DML - CEA 8: EDUCANDO S.A. (Compras, Presupuesto, Proveedores e Inventario)
-- Alineado con el DER (Chen) y Modelo Relacional oficial
-- ============================================================================

DROP TABLE IF EXISTS orden_compra;
DROP TABLE IF EXISTS cotizacion;
DROP TABLE IF EXISTS item_solicitud;
DROP TABLE IF EXISTS solicitud_compra;
DROP TABLE IF EXISTS bien;
DROP TABLE IF EXISTS unidad_medida;
DROP TABLE IF EXISTS categoria_bien;
DROP TABLE IF EXISTS proveedor;
DROP TABLE IF EXISTS rubro_presupuestal;
DROP TABLE IF EXISTS centro_costos;
DROP TABLE IF EXISTS empleado;
DROP TABLE IF EXISTS area;

CREATE TABLE area (
    id_area INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    cedula_jefe VARCHAR(20) NULL
);

CREATE TABLE empleado (
    cedula VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    cargo VARCHAR(80) NOT NULL,
    id_area INT NOT NULL,
    CONSTRAINT fk_empleado_area FOREIGN KEY (id_area) REFERENCES area(id_area)
);

CREATE TABLE centro_costos (
    id_cc INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    id_area INT NOT NULL,
    CONSTRAINT fk_cc_area FOREIGN KEY (id_area) REFERENCES area(id_area)
);

CREATE TABLE rubro_presupuestal (
    id_rubro INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    anio INT NOT NULL,
    presupuesto_asignado DECIMAL(15,2) NOT NULL
);

CREATE TABLE proveedor (
    nit VARCHAR(25) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL
);

CREATE TABLE categoria_bien (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL
);

CREATE TABLE unidad_medida (
    id_unidad INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);

CREATE TABLE bien (
    codigo_universal VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    tipo_bien VARCHAR(30) NOT NULL,
    stock_minimo INT NOT NULL,
    nivel_reorden INT NOT NULL,
    id_categoria INT NOT NULL,
    id_unidad INT NOT NULL,
    CONSTRAINT fk_bien_categoria FOREIGN KEY (id_categoria) REFERENCES categoria_bien(id_categoria),
    CONSTRAINT fk_bien_unidad FOREIGN KEY (id_unidad) REFERENCES unidad_medida(id_unidad)
);

CREATE TABLE solicitud_compra (
    nro_consecutivo INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    total DECIMAL(15,2) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    cedula_empleado VARCHAR(20) NOT NULL,
    id_cc INT NOT NULL,
    id_rubro INT NOT NULL,
    CONSTRAINT fk_sol_empleado FOREIGN KEY (cedula_empleado) REFERENCES empleado(cedula),
    CONSTRAINT fk_sol_cc FOREIGN KEY (id_cc) REFERENCES centro_costos(id_cc),
    CONSTRAINT fk_sol_rubro FOREIGN KEY (id_rubro) REFERENCES rubro_presupuestal(id_rubro)
);

CREATE TABLE item_solicitud (
    id_item_sol INT AUTO_INCREMENT PRIMARY KEY,
    nro_consecutivo INT NOT NULL,
    codigo_universal VARCHAR(30) NOT NULL,
    cantidad INT NOT NULL,
    valor_unitario DECIMAL(15,2) NOT NULL,
    valor_total DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_itemsol_sol FOREIGN KEY (nro_consecutivo) REFERENCES solicitud_compra(nro_consecutivo),
    CONSTRAINT fk_itemsol_bien FOREIGN KEY (codigo_universal) REFERENCES bien(codigo_universal)
);

CREATE TABLE cotizacion (
    id_cotizacion INT AUTO_INCREMENT PRIMARY KEY,
    nro_consecutivo INT NOT NULL,
    nit VARCHAR(25) NOT NULL,
    fecha_solicitud DATE NOT NULL,
    fecha_respuesta DATE NULL,
    CONSTRAINT fk_cot_sol FOREIGN KEY (nro_consecutivo) REFERENCES solicitud_compra(nro_consecutivo),
    CONSTRAINT fk_cot_prov FOREIGN KEY (nit) REFERENCES proveedor(nit)
);

CREATE TABLE orden_compra (
    nro_orden INT AUTO_INCREMENT PRIMARY KEY,
    nit VARCHAR(25) NOT NULL,
    id_cotizacion INT NOT NULL,
    fecha_orden DATE NOT NULL,
    fecha_entrega DATE NULL,
    monto_total DECIMAL(15,2) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    cedula_aprobador VARCHAR(20) NOT NULL,
    fecha_aprobacion DATE NULL,
    CONSTRAINT fk_oc_prov FOREIGN KEY (nit) REFERENCES proveedor(nit),
    CONSTRAINT fk_oc_cot FOREIGN KEY (id_cotizacion) REFERENCES cotizacion(id_cotizacion),
    CONSTRAINT fk_oc_aprobador FOREIGN KEY (cedula_aprobador) REFERENCES empleado(cedula)
);

-- ==================== DATOS DE PRUEBA (DML) ====================

INSERT INTO area (id_area, nombre, cedula_jefe) VALUES
(1, 'Direccion Academica', '1047451201'),
(2, 'Tecnologia e Infraestructura', '1047451202'),
(3, 'Direccion Financiera y Compras', '1047451203');

INSERT INTO empleado (cedula, nombre, cargo, id_area) VALUES
('1047451201', 'Carlos Mendoza', 'Director Academico', 1),
('1047451202', 'Laura Gomez', 'Coordinadora TI', 2),
('1047451203', 'Andres Restrepo', 'Director Financiero', 3),
('1047451204', 'Sofia Carmona', 'Analista de Compras', 3);

INSERT INTO centro_costos (id_cc, nombre, id_area) VALUES
(101, 'CC-Laboratorios Computo', 2),
(102, 'CC-Aulas y Biblioteca', 1),
(103, 'CC-Administracion Central', 3);

INSERT INTO rubro_presupuestal (id_rubro, nombre, anio, presupuesto_asignado) VALUES
(1, 'Dotacion Tecnologica y Software', 2026, 85000000.00),
(2, 'Papeleria y Suministros de Oficina', 2026, 25000000.00),
(3, 'Mobiliario y Equipos de Aula', 2026, 45000000.00);

INSERT INTO proveedor (nit, nombre) VALUES
('900123456-1', 'TechEdu Colombia S.A.S.'),
('800987654-2', 'Suministros del Caribe Ltda.'),
('901456789-3', 'Mobiliario Escolar S.A.');

INSERT INTO categoria_bien (id_categoria, nombre) VALUES
(1, 'Equipos de Computo'),
(2, 'Papeleria e Insumos'),
(3, 'Mobiliario Academico');

INSERT INTO unidad_medida (id_unidad, nombre) VALUES
(1, 'Unidad'),
(2, 'Caja x 10 Resmas'),
(3, 'Licencia Anual');

INSERT INTO bien (codigo_universal, nombre, tipo_bien, stock_minimo, nivel_reorden, id_categoria, id_unidad) VALUES
('BIEN-001', 'Portatil Empresarial Core i7', 'ACTIVO_FIJO', 5, 8, 1, 1),
('BIEN-002', 'VideoBeam HD Institucional', 'ACTIVO_FIJO', 3, 5, 1, 1),
('BIEN-003', 'Resma Papel Carta 75g', 'SUMINISTRO', 20, 35, 2, 2),
('BIEN-004', 'Silla Ergonomica Universitaria', 'ACTIVO_FIJO', 10, 15, 3, 1);

INSERT INTO solicitud_compra (nro_consecutivo, fecha, total, estado, cedula_empleado, id_cc, id_rubro) VALUES
(1001, '2026-02-10', 18000000.00, 'APROBADA', '1047451202', 101, 1),
(1002, '2026-02-18', 2400000.00, 'APROBADA', '1047451204', 103, 2),
(1003, '2026-03-05', 9500000.00, 'PENDIENTE', '1047451201', 102, 3),
(1004, '2026-03-12', 12000000.00, 'APROBADA', '1047451202', 101, 1);

INSERT INTO item_solicitud (nro_consecutivo, codigo_universal, cantidad, valor_unitario, valor_total) VALUES
(1001, 'BIEN-001', 5, 3600000.00, 18000000.00),
(1002, 'BIEN-003', 15, 160000.00, 2400000.00),
(1003, 'BIEN-004', 25, 380000.00, 9500000.00),
(1004, 'BIEN-002', 4, 3000000.00, 12000000.00);

INSERT INTO cotizacion (id_cotizacion, nro_consecutivo, nit, fecha_solicitud, fecha_respuesta) VALUES
(501, 1001, '900123456-1', '2026-02-11', '2026-02-13'),
(502, 1002, '800987654-2', '2026-02-19', '2026-02-20'),
(503, 1004, '900123456-1', '2026-03-13', '2026-03-15');

INSERT INTO orden_compra (nro_orden, nit, id_cotizacion, fecha_orden, fecha_entrega, monto_total, estado, cedula_aprobador, fecha_aprobacion) VALUES
(9001, '900123456-1', 501, '2026-02-15', '2026-02-25', 18000000.00, 'ENTREGADA', '1047451203', '2026-02-14'),
(9002, '800987654-2', 502, '2026-02-21', '2026-02-28', 2400000.00, 'ENTREGADA', '1047451203', '2026-02-21'),
(9003, '900123456-1', 503, '2026-03-16', '2026-03-30', 12000000.00, 'APROBADA', '1047451203', '2026-03-16');
