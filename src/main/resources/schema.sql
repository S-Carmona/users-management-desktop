CREATE TABLE IF NOT EXISTS users (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER',
    status      ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO users (id, name, email, password, role, status)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'Administrador',
    'admin@example.com',
    '$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW',
    'ADMIN',
    'ACTIVE'
);

CREATE TABLE IF NOT EXISTS providers (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    nit         VARCHAR(20)  NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    phone       VARCHAR(20)  NOT NULL,
    address     VARCHAR(200) NOT NULL,
    status      ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS programas_academicos (
    id              VARCHAR(36)   NOT NULL PRIMARY KEY,
    codigo          VARCHAR(20)   NOT NULL UNIQUE,
    nombre          VARCHAR(120)  NOT NULL,
    modalidad       ENUM('PRESENCIAL', 'VIRTUAL', 'HIBRIDA') NOT NULL,
    valor_matricula DECIMAL(12,2) NOT NULL,
    estado          ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS estudiantes (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    documento   VARCHAR(25)  NOT NULL UNIQUE,
    nombres     VARCHAR(100) NOT NULL,
    apellidos   VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    telefono    VARCHAR(20)  NOT NULL,
    estado      ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS matriculas (
    id              VARCHAR(36)   NOT NULL PRIMARY KEY,
    estudiante_id   VARCHAR(36)   NOT NULL,
    programa_id     VARCHAR(36)   NOT NULL,
    periodo         VARCHAR(15)   NOT NULL,
    fecha_matricula DATE          NOT NULL,
    valor_total     DECIMAL(12,2) NOT NULL,
    estado          ENUM('ACTIVA', 'ANULADA', 'FINALIZADA') NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT fk_mat_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiantes(id),
    CONSTRAINT fk_mat_programa   FOREIGN KEY (programa_id)   REFERENCES programas_academicos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pagos (
    id           VARCHAR(36)   NOT NULL PRIMARY KEY,
    matricula_id VARCHAR(36)   NOT NULL,
    fecha_pago   DATE          NOT NULL,
    monto        DECIMAL(12,2) NOT NULL,
    metodo_pago  ENUM('TRANSFERENCIA', 'TARJETA', 'EFECTIVO', 'PSE') NOT NULL,
    estado_pago  ENUM('PAGADO', 'PENDIENTE') NOT NULL DEFAULT 'PAGADO',
    CONSTRAINT fk_pago_matricula FOREIGN KEY (matricula_id) REFERENCES matriculas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO programas_academicos (id, codigo, nombre, modalidad, valor_matricula, estado) VALUES
('prog-001', 'ING-SIS', 'Ingenieria de Sistemas', 'PRESENCIAL', 3200000.00, 'ACTIVE'),
('prog-002', 'ADM-EMP', 'Administracion de Empresas', 'VIRTUAL', 2400000.00, 'ACTIVE'),
('prog-003', 'CON-PUB', 'Contaduria Publica', 'HIBRIDA', 2600000.00, 'ACTIVE'),
('prog-004', 'DER-001', 'Derecho Corporativo', 'PRESENCIAL', 3500000.00, 'INACTIVE');

INSERT IGNORE INTO estudiantes (id, documento, nombres, apellidos, email, telefono, estado) VALUES
('est-001', '1047456123', 'Camila Andrea', 'Gomez Perez', 'camila.gomez@educando.edu.co', '3001112233', 'ACTIVE'),
('est-002', '1047890456', 'Mateo Alejandro', 'Rodriguez Silva', 'mateo.rodriguez@educando.edu.co', '3014445566', 'ACTIVE'),
('est-003', '1143222333', 'Valeria Sofia', 'Martinez Lopez', 'valeria.martinez@educando.edu.co', '3027778899', 'ACTIVE'),
('est-004', '1002334455', 'Santiago Jose', 'Herrera Ruiz', 'santiago.herrera@educando.edu.co', '3109998877', 'ACTIVE'),
('est-005', '1047999111', 'Laura Valentina', 'Castro Diaz', 'laura.castro@educando.edu.co', '3152223344', 'INACTIVE');

INSERT IGNORE INTO matriculas (id, estudiante_id, programa_id, periodo, fecha_matricula, valor_total, estado) VALUES
('mat-001', 'est-001', 'prog-001', '2026-1', '2026-01-15', 3200000.00, 'ACTIVA'),
('mat-002', 'est-002', 'prog-001', '2026-1', '2026-01-18', 3200000.00, 'ACTIVA'),
('mat-003', 'est-003', 'prog-002', '2026-1', '2026-01-20', 2400000.00, 'ACTIVA'),
('mat-004', 'est-004', 'prog-003', '2026-1', '2026-02-02', 2600000.00, 'ACTIVA'),
('mat-005', 'est-001', 'prog-002', '2025-2', '2025-07-10', 2400000.00, 'FINALIZADA');

INSERT IGNORE INTO pagos (id, matricula_id, fecha_pago, monto, metodo_pago, estado_pago) VALUES
('pag-001', 'mat-001', '2026-01-15', 3200000.00, 'PSE', 'PAGADO'),
('pag-002', 'mat-002', '2026-01-19', 1600000.00, 'TRANSFERENCIA', 'PAGADO'),
('pag-003', 'mat-002', '2026-02-19', 1600000.00, 'TRANSFERENCIA', 'PENDIENTE'),
('pag-004', 'mat-003', '2026-01-20', 2400000.00, 'TARJETA', 'PAGADO'),
('pag-005', 'mat-004', '2026-02-03', 2600000.00, 'EFECTIVO', 'PAGADO');