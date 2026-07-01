package com.loansimulator.api.controller;

import com.loansimulator.api.dto.request.SimulacionRequest;
import com.loansimulator.api.dto.response.SimulacionResponse;
import com.loansimulator.api.service.SimuladorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulaciones")
@RequiredArgsConstructor
@Tag(name = "Simulador de Crédito",
     description = "Genera tablas de amortización (Francés/Alemán) y calcula el CAT")
@SecurityRequirement(name = "Bearer Auth")
public class SimuladorController {

    private final SimuladorService service;

    @PostMapping
    @Operation(
        summary = "Crear simulación",
        description = """
            Genera la tabla de amortización usando una función PL/pgSQL en PostgreSQL y
            calcula el CAT (Costo Anual Total) mediante el método IRR (Newton-Raphson).

            **Métodos soportados:**
            - `FRANCES`: cuota fija, interés decreciente, capital creciente.
            - `ALEMAN`: capital fijo, cuota e interés decrecientes.

            **Tasa:** Se ingresa por ID y corresponde a una TEA (Tasa Efectiva Anual).
            La conversión a tasa periódica se realiza con: `(1 + TEA)^(1/n) - 1`

            **CAT:** Incluye el efecto de la comisión de apertura (opcional).
            """,
        responses = {
            @ApiResponse(responseCode = "201", description = "Simulación creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
            @ApiResponse(responseCode = "404", description = "Tasa o periodicidad no encontrada"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
        }
    )
    public ResponseEntity<SimulacionResponse> simular(
            @Valid @RequestBody SimulacionRequest request,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : "anonymous";
        SimulacionResponse response = service.simular(request, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Obtener simulación por ID",
        description = "Recupera una simulación existente con su tabla de amortización y CAT recalculado."
    )
    public ResponseEntity<SimulacionResponse> obtenerPorId(
            @Parameter(description = "ID de la simulación", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }
}
