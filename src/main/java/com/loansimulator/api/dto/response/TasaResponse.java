package com.loansimulator.api.dto.response;

import com.loansimulator.api.entity.TasaAutorizada;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Builder
public class TasaResponse {
    private Long          id;
    private BigDecimal    tasa;
    /** Tasa expresada como porcentaje. Ej: 9.80 */
    private BigDecimal    tasaPorcentaje;
    private String        descripcion;
    private Boolean       activo;
    private LocalDateTime createdAt;

    public static TasaResponse from(TasaAutorizada t) {
        return TasaResponse.builder()
                .id(t.getId())
                .tasa(t.getTasa())
                .tasaPorcentaje(t.getTasa().multiply(BigDecimal.valueOf(100))
                        .setScale(2, java.math.RoundingMode.HALF_UP))
                .descripcion(t.getDescripcion())
                .activo(t.getActivo())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
