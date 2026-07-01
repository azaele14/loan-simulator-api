package com.loansimulator.api.controller;

import com.loansimulator.api.dto.request.PeriodicidadRequest;
import com.loansimulator.api.dto.response.PeriodicidadResponse;
import com.loansimulator.api.service.PeriodicidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periodicidades")
@RequiredArgsConstructor
@Tag(name = "Periodicidades", description = "Catálogo de periodicidades de pago (mensual, quincenal, semanal...)")
@SecurityRequirement(name = "Bearer Auth")
public class PeriodicidadController {

    private final PeriodicidadService service;

    @GetMapping
    @Operation(summary = "Listar activas", description = "Retorna todas las periodicidades activas.")
    public ResponseEntity<List<PeriodicidadResponse>> listarActivas() {
        return ResponseEntity.ok(service.listarActivas());
    }

    @GetMapping("/todas")
    @Operation(summary = "Listar todas", description = "Retorna todas las periodicidades incluyendo las inactivas.")
    public ResponseEntity<List<PeriodicidadResponse>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener por ID")
    public ResponseEntity<PeriodicidadResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear periodicidad")
    public ResponseEntity<PeriodicidadResponse> crear(@Valid @RequestBody PeriodicidadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar periodicidad",
               description = "Actualiza descripción y períodos por año. El código no es modificable.")
    public ResponseEntity<PeriodicidadResponse> actualizar(@PathVariable Long id,
                                                           @Valid @RequestBody PeriodicidadRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar periodicidad")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        service.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar periodicidad")
    public ResponseEntity<Void> activar(@PathVariable Long id) {
        service.activar(id);
        return ResponseEntity.noContent().build();
    }
}
