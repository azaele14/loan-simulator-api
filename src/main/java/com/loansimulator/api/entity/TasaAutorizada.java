package com.loansimulator.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tasas_autorizadas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TasaAutorizada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Fracción decimal. Ejemplo: 0.0980 representa 9.80% TEA */
    @Column(nullable = false, precision = 6, scale = 4)
    private BigDecimal tasa;

    @Column(length = 100)
    private String descripcion;

    @Column(nullable = false)
    private Boolean activo = Boolean.TRUE;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
