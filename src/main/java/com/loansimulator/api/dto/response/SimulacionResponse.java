package com.loansimulator.api.dto.response;

import com.loansimulator.api.entity.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Builder
public class SimulacionResponse {
    private Long         simulacionId;
    private BigDecimal   monto;
    private String       metodoCodigo;
    private String       metodoDescripcion;

    // Tasa
    private BigDecimal   tasaTea;
    private BigDecimal   tasaTeaPorcentaje;

    // Periodicidad
    private String       periodicidadCodigo;
    private String       periodicidadDescripcion;
    private Integer      periodosAnio;

    private Integer      numPeriodos;
    private String       usuario;
    private LocalDateTime createdAt;

    // CAT calculado
    /** CAT como porcentaje anual. Ej: 10.4523 = 10.4523% */
    private BigDecimal   catPorcentaje;

    // Resumen financiero
    private BigDecimal   totalPagado;
    private BigDecimal   totalInteres;
    private BigDecimal   totalCapital;

    // Tabla de amortización
    private List<TablaAmortizacionResponse> tablaAmortizacion;

    public static SimulacionResponse from(Simulacion s, TasaAutorizada tasa,
                                          Periodicidad periodicidad,
                                          List<TablaAmortizacion> filas,
                                          BigDecimal cat) {
        List<TablaAmortizacionResponse> tabla = filas.stream()
                .map(TablaAmortizacionResponse::from).toList();

        BigDecimal totalPagado  = filas.stream().map(TablaAmortizacion::getCuota)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalInteres = filas.stream().map(TablaAmortizacion::getInteres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCapital = filas.stream().map(TablaAmortizacion::getCapital)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String metodoDesc = "FRANCES".equals(s.getMetodo())
                ? "Francés - Cuota Fija"
                : "Alemán - Capital Fijo";

        return SimulacionResponse.builder()
                .simulacionId(s.getId())
                .monto(s.getMonto())
                .metodoCodigo(s.getMetodo())
                .metodoDescripcion(metodoDesc)
                .tasaTea(tasa.getTasa())
                .tasaTeaPorcentaje(tasa.getTasa().multiply(BigDecimal.valueOf(100))
                        .setScale(4, java.math.RoundingMode.HALF_UP))
                .periodicidadCodigo(periodicidad.getCodigo())
                .periodicidadDescripcion(periodicidad.getDescripcion())
                .periodosAnio(periodicidad.getPeriodosAnio())
                .numPeriodos(s.getNumPeriodos())
                .usuario(s.getUsuario())
                .createdAt(s.getCreatedAt())
                .catPorcentaje(cat)
                .totalPagado(totalPagado.setScale(2, java.math.RoundingMode.HALF_UP))
                .totalInteres(totalInteres.setScale(2, java.math.RoundingMode.HALF_UP))
                .totalCapital(totalCapital.setScale(2, java.math.RoundingMode.HALF_UP))
                .tablaAmortizacion(tabla)
                .build();
    }
}
