package com.loansimulator.api.dto.response;

import com.loansimulator.api.entity.Periodicidad;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter @Builder
public class PeriodicidadResponse {
    private Long          id;
    private String        codigo;
    private String        descripcion;
    private Integer       periodosAnio;
    private Boolean       activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PeriodicidadResponse from(Periodicidad p) {
        return PeriodicidadResponse.builder()
                .id(p.getId())
                .codigo(p.getCodigo())
                .descripcion(p.getDescripcion())
                .periodosAnio(p.getPeriodosAnio())
                .activo(p.getActivo())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
