-- Guarda la comisión de apertura para que el CAT sea el mismo al crear y al consultar una simulación.
-- Las simulaciones anteriores quedan en 0 porque su comisión nunca se guardó.
ALTER TABLE simulaciones
    ADD COLUMN comision_apertura NUMERIC(15,2) NOT NULL DEFAULT 0,
    ADD CONSTRAINT chk_comision_apertura CHECK (comision_apertura >= 0);
