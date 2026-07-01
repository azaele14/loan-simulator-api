package com.loansimulator.api.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PeriodicidadRequest {

    @NotBlank(message = "El código es requerido")
    @Size(max = 20, message = "El código no puede exceder 20 caracteres")
    private String codigo;

    @NotBlank(message = "La descripción es requerida")
    @Size(max = 100, message = "La descripción no puede exceder 100 caracteres")
    private String descripcion;

    @NotNull(message = "Los períodos por año son requeridos")
    @Min(value = 1, message = "Los períodos por año deben ser al menos 1")
    @Max(value = 365, message = "Los períodos por año no pueden exceder 365")
    private Integer periodosAnio;
}
