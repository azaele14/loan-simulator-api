package com.loansimulator.api.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

/**
 * Calcula el CAT (Costo Anual Total) usando el método IRR (Newton-Raphson).
 *
 * El CAT es la tasa anual que iguala el valor presente de todos los pagos
 * periódicos con el monto del préstamo (sin comisiones en este flujo básico).
 *
 * Fórmula: PV = Σ [Ct / (1 + r)^t]
 *
 * Para un crédito sin comisiones: CAT ≈ TEA.
 * Cuando se incluye comisión de apertura, el CAT > TEA porque el costo
 * efectivo aumenta al reducir el capital neto recibido.
 */
@Service
public class CatCalculatorService {

    private static final int MAX_ITERATIONS = 1000;
    private static final double TOLERANCE     = 1e-10;
    private static final MathContext MC        = new MathContext(10, RoundingMode.HALF_UP);

    /**
     * Calcula el CAT dado el flujo de pagos periódicos y el monto neto recibido.
     *
     * @param montoNeto       Monto que el cliente recibe efectivamente (monto - comisión apertura)
     * @param pagos           Lista de pagos periódicos (cuotas)
     * @param periodosAnio    Períodos por año de la periodicidad elegida
     * @return CAT como porcentaje (ej: 10.45 para 10.45%)
     */
    public BigDecimal calcular(BigDecimal montoNeto, List<BigDecimal> pagos, int periodosAnio) {
        double pv    = montoNeto.doubleValue();
        double[] cf  = pagos.stream().mapToDouble(BigDecimal::doubleValue).toArray();

        // Tasa periódica inicial (estimación: promedio pago / PV / n)
        double guess = (cf[0] / pv) - (1.0 / cf.length);
        if (guess <= 0) guess = 0.01;

        double r = newtonRaphson(pv, cf, guess);

        // Convertir tasa periódica → CAT anual
        double cat = (Math.pow(1 + r, periodosAnio) - 1) * 100;

        return BigDecimal.valueOf(cat).setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * Calcula CAT asumiendo que el monto neto = monto (sin comisión de apertura).
     */
    public BigDecimal calcular(BigDecimal monto, List<BigDecimal> pagos, int periodosAnio,
                               BigDecimal comisionApertura) {
        BigDecimal montoNeto = monto.subtract(comisionApertura != null ? comisionApertura : BigDecimal.ZERO);
        return calcular(montoNeto, pagos, periodosAnio);
    }

    // ── IRR via Newton-Raphson ───────────────────────────────────────────────

    private double newtonRaphson(double pv, double[] cashFlows, double rGuess) {
        double r = rGuess;
        for (int i = 0; i < MAX_ITERATIONS; i++) {
            double npv  = npv(pv, cashFlows, r);
            double dnpv = dnpv(cashFlows, r);

            if (Math.abs(dnpv) < TOLERANCE) break;

            double rNew = r - npv / dnpv;
            if (Math.abs(rNew - r) < TOLERANCE) return rNew;
            r = rNew;
        }
        return r;
    }

    /** NPV de los flujos de caja vs. monto inicial */
    private double npv(double pv, double[] cashFlows, double r) {
        double result = -pv;
        for (int t = 1; t <= cashFlows.length; t++) {
            result += cashFlows[t - 1] / Math.pow(1 + r, t);
        }
        return result;
    }

    /** Derivada del NPV respecto a r */
    private double dnpv(double[] cashFlows, double r) {
        double result = 0;
        for (int t = 1; t <= cashFlows.length; t++) {
            result -= t * cashFlows[t - 1] / Math.pow(1 + r, t + 1);
        }
        return result;
    }
}
