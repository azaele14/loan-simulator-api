package com.loansimulator.api.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
public class TasaRequest {

    /**
     * TEA como fracción decimal. Ej: 0.0980 = 9.80%.
     * El rango permitido es 0.0001 (0.01%) a 2.0000 (200%).
     */
    @NotNull(message = "La tasa es requerida")
    @DecimalMin(value = "0.0001", message = "La tasa mínima es 0.0001 (0.01%)")
    @DecimalMax(value = "2.0000", message = "La tasa máxima es 2.0000 (200%)")
    private BigDecimal tasa;

    @Size(max = 100, message = "La descripción no puede exceder 100 caracteres")
    private String descripcion;
}
