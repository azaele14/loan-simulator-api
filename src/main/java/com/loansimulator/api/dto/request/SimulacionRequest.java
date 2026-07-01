package com.loansimulator.api.dto.request;

import com.loansimulator.api.model.MetodoAmortizacion;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
public class SimulacionRequest {

    @NotNull(message = "El monto es requerido")
    @DecimalMin(value = "1.00", message = "El monto mínimo es 1.00")
    private BigDecimal monto;

    @NotNull(message = "El ID de tasa es requerido")
    @Positive(message = "El ID de tasa debe ser un número positivo")
    private Long tasaId;

    @NotNull(message = "El ID de periodicidad es requerido")
    @Positive(message = "El ID de periodicidad debe ser un número positivo")
    private Long periodicidadId;

    @NotNull(message = "El número de períodos es requerido")
    @Min(value = 1, message = "El número mínimo de períodos es 1")
    @Max(value = 600, message = "El número máximo de períodos es 600")
    private Integer numPeriodos;

    @NotNull(message = "El método de amortización es requerido (FRANCES | ALEMAN)")
    private MetodoAmortizacion metodo;

    /**
     * Comisión de apertura opcional. Incrementa el CAT al reducir el monto neto.
     * Valor en la misma moneda que el monto.
     */
    @DecimalMin(value = "0.00", message = "La comisión no puede ser negativa")
    private BigDecimal comisionApertura;
}
