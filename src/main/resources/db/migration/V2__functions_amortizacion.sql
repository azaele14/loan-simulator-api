-- ============================================================
-- V2: Función PL/pgSQL para generar tabla de amortización
-- Soporta métodos: FRANCES (cuota fija) y ALEMAN (capital fijo)
-- Tasas en TEA (Tasa Efectiva Anual)
-- ============================================================

CREATE OR REPLACE FUNCTION generar_tabla_amortizacion(
    p_simulacion_id  BIGINT,
    p_monto          NUMERIC,
    p_tasa_tea       NUMERIC,        -- fracción decimal, ej: 0.098
    p_periodos_anio  INTEGER,        -- períodos por año según periodicidad
    p_num_periodos   INTEGER,
    p_metodo         VARCHAR
) RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    v_tasa_periodica NUMERIC;
    v_cuota          NUMERIC;
    v_capital_fijo   NUMERIC;
    v_saldo          NUMERIC;
    v_interes        NUMERIC;
    v_capital        NUMERIC;
    v_saldo_final    NUMERIC;
    i                INTEGER;
BEGIN
    -- Conversión TEA → tasa periódica: (1 + TEA)^(1/n) - 1
    v_tasa_periodica := POWER(1.0 + p_tasa_tea, 1.0 / p_periodos_anio) - 1.0;
    v_saldo          := p_monto;

    IF p_metodo = 'FRANCES' THEN
        -- ── Método Francés: cuota fija ──────────────────────────────
        -- Cuota = PV * r / (1 - (1+r)^-n)
        IF v_tasa_periodica = 0 THEN
            v_cuota := p_monto / p_num_periodos;
        ELSE
            v_cuota := p_monto * v_tasa_periodica
                       / (1.0 - POWER(1.0 + v_tasa_periodica, -p_num_periodos));
        END IF;

        FOR i IN 1..p_num_periodos LOOP
            v_interes   := ROUND(v_saldo * v_tasa_periodica, 6);
            v_capital   := ROUND(v_cuota - v_interes, 6);
            -- En el último período ajustamos capital para cerrar saldo exacto
            IF i = p_num_periodos THEN
                v_capital := v_saldo;
                v_cuota   := v_capital + v_interes;
            END IF;
            v_saldo_final := ROUND(v_saldo - v_capital, 6);

            INSERT INTO tabla_amortizacion
                (simulacion_id, numero_periodo, saldo_inicial, cuota, interes, capital, saldo_final)
            VALUES
                (p_simulacion_id, i, ROUND(v_saldo, 6), ROUND(v_cuota, 6),
                 v_interes, v_capital, v_saldo_final);

            v_saldo := v_saldo_final;
        END LOOP;

    ELSIF p_metodo = 'ALEMAN' THEN
        -- ── Método Alemán: capital fijo ─────────────────────────────
        v_capital_fijo := ROUND(p_monto / p_num_periodos, 6);

        FOR i IN 1..p_num_periodos LOOP
            v_interes := ROUND(v_saldo * v_tasa_periodica, 6);
            -- Último período: capital = saldo restante para evitar residuos
            IF i = p_num_periodos THEN
                v_capital := v_saldo;
            ELSE
                v_capital := v_capital_fijo;
            END IF;
            v_cuota       := ROUND(v_capital + v_interes, 6);
            v_saldo_final := ROUND(v_saldo - v_capital, 6);

            INSERT INTO tabla_amortizacion
                (simulacion_id, numero_periodo, saldo_inicial, cuota, interes, capital, saldo_final)
            VALUES
                (p_simulacion_id, i, ROUND(v_saldo, 6), v_cuota,
                 v_interes, v_capital, v_saldo_final);

            v_saldo := v_saldo_final;
        END LOOP;

    ELSE
        RAISE EXCEPTION 'Método de amortización no soportado: %. Use FRANCES o ALEMAN.', p_metodo;
    END IF;
END;
$$;
