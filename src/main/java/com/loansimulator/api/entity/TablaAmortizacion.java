package com.loansimulator.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tabla_amortizacion")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TablaAmortizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "simulacion_id", nullable = false)
    private Simulacion simulacion;

    @Column(name = "numero_periodo", nullable = false)
    private Integer numeroPeriodo;

    @Column(name = "saldo_inicial", nullable = false, precision = 18, scale = 6)
    private BigDecimal saldoInicial;

    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal cuota;

    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal interes;

    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal capital;

    @Column(name = "saldo_final", nullable = false, precision = 18, scale = 6)
    private BigDecimal saldoFinal;
}
