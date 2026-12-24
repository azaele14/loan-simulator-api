package com.loansimulator.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "simulaciones")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Simulacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tasa_id", nullable = false)
    private TasaAutorizada tasa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "periodicidad_id", nullable = false)
    private Periodicidad periodicidad;

    @Column(name = "num_periodos", nullable = false)
    private Integer numPeriodos;

    /** FRANCES | ALEMAN */
    @Column(nullable = false, length = 20)
    private String metodo;

    @Column(name = "comision_apertura", nullable = false, precision = 15, scale = 2)
    private BigDecimal comisionApertura;

    @Column(length = 50)
    private String usuario;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "simulacion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @OrderBy("numeroPeriodo ASC")
    private List<TablaAmortizacion> tablaAmortizacion;

    @PrePersist
    void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
