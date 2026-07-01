-- ============================================================
-- V3: Datos iniciales (seed)
-- ============================================================

-- Periodicidades
INSERT INTO periodicidades (codigo, descripcion, periodos_anio) VALUES
    ('DIARIA',      'Diaria',              365),
    ('SEMANAL',     'Semanal',              52),
    ('QUINCENAL',   'Quincenal',            24),
    ('MENSUAL',     'Mensual',              12),
    ('BIMESTRAL',   'Bimestral',             6),
    ('TRIMESTRAL',  'Trimestral',            4),
    ('SEMESTRAL',   'Semestral',             2),
    ('ANUAL',       'Anual',                 1);

-- Tasas autorizadas (TEA expresada como fracción decimal)
INSERT INTO tasas_autorizadas (tasa, descripcion) VALUES
    (0.0780, '7.80% TEA'),
    (0.0850, '8.50% TEA'),
    (0.0900, '9.00% TEA'),
    (0.0980, '9.80% TEA'),
    (0.1060, '10.60% TEA'),
    (0.1150, '11.50% TEA'),
    (0.1250, '12.50% TEA'),
    (0.1400, '14.00% TEA'),
    (0.1600, '16.00% TEA'),
    (0.1800, '18.00% TEA');

-- Usuario admin por defecto
-- password: Admin123! → BCrypt hash
-- password: Admin123!
-- Hash generado con BCrypt strength=12 (compatible con $2a$ y $2b$)
INSERT INTO usuarios (username, password) VALUES
    ('admin', '$2b$12$gmbuJVcNsCpniqyVIRyrf.IFpygiFIk0DxMVvWY7CSYNgUYAuNoUW');
