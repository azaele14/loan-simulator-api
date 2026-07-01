-- ============================================================
-- V1: Schema inicial - Loan Simulator API
-- ============================================================

-- Periodicidades (catálogo)
CREATE TABLE periodicidades (
    id              BIGSERIAL PRIMARY KEY,
    codigo          VARCHAR(20)  NOT NULL UNIQUE,
    descripcion     VARCHAR(100) NOT NULL,
    periodos_anio   INTEGER      NOT NULL,   -- períodos por año: 12, 24, 52, 365...
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Tasas autorizadas (catálogo)
CREATE TABLE tasas_autorizadas (
    id          BIGSERIAL      PRIMARY KEY,
    tasa        NUMERIC(6,4)   NOT NULL,          -- ej: 0.0980 = 9.80% TEA
    descripcion VARCHAR(100),
    activo      BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP      NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_tasa UNIQUE (tasa)
);

-- Usuarios (JWT auth básico)
CREATE TABLE usuarios (
    id          BIGSERIAL    PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,           -- BCrypt hash
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Simulaciones
CREATE TABLE simulaciones (
    id               BIGSERIAL      PRIMARY KEY,
    monto            NUMERIC(15,2)  NOT NULL,
    tasa_id          BIGINT         NOT NULL REFERENCES tasas_autorizadas(id),
    periodicidad_id  BIGINT         NOT NULL REFERENCES periodicidades(id),
    num_periodos     INTEGER        NOT NULL,
    metodo           VARCHAR(20)    NOT NULL,    -- FRANCES | ALEMAN
    usuario          VARCHAR(50),
    created_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_metodo CHECK (metodo IN ('FRANCES', 'ALEMAN')),
    CONSTRAINT chk_monto   CHECK (monto > 0),
    CONSTRAINT chk_periodos CHECK (num_periodos > 0)
);

-- Tabla de amortización
CREATE TABLE tabla_amortizacion (
    id               BIGSERIAL      PRIMARY KEY,
    simulacion_id    BIGINT         NOT NULL REFERENCES simulaciones(id) ON DELETE CASCADE,
    numero_periodo   INTEGER        NOT NULL,
    saldo_inicial    NUMERIC(18,6)  NOT NULL,
    cuota            NUMERIC(18,6)  NOT NULL,
    interes          NUMERIC(18,6)  NOT NULL,
    capital          NUMERIC(18,6)  NOT NULL,
    saldo_final      NUMERIC(18,6)  NOT NULL,
    CONSTRAINT uq_simulacion_periodo UNIQUE (simulacion_id, numero_periodo)
);

-- Índices
CREATE INDEX idx_tabla_amort_simulacion ON tabla_amortizacion(simulacion_id);
CREATE INDEX idx_simulaciones_usuario   ON simulaciones(usuario);
