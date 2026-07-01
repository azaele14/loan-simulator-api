package com.loansimulator.api.dto.response;

import com.loansimulator.api.entity.TablaAmortizacion;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter @Builder
public class TablaAmortizacionResponse {
    private Integer    numeroPeriodo;
    private BigDecimal saldoInicial;
    private BigDecimal cuota;
    private BigDecimal interes;
    private BigDecimal capital;
    private BigDecimal saldoFinal;

    public static TablaAmortizacionResponse from(TablaAmortizacion t) {
        return TablaAmortizacionResponse.builder()
                .numeroPeriodo(t.getNumeroPeriodo())
                .saldoInicial(t.getSaldoInicial())
                .cuota(t.getCuota())
                .interes(t.getInteres())
                .capital(t.getCapital())
                .saldoFinal(t.getSaldoFinal())
                .build();
    }
}
