package com.loansimulator.api.controller;

import com.loansimulator.api.dto.request.TasaRequest;
import com.loansimulator.api.dto.response.TasaResponse;
import com.loansimulator.api.service.TasaAutorizadaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasas")
@RequiredArgsConstructor
@Tag(name = "Tasas Autorizadas", description = "Catálogo de tasas TEA autorizadas para simulaciones")
@SecurityRequirement(name = "Bearer Auth")
public class TasaAutorizadaController {

    private final TasaAutorizadaService service;

    @GetMapping
    @Operation(summary = "Listar activas", description = "Retorna todas las tasas autorizadas activas.")
    public ResponseEntity<List<TasaResponse>> listarActivas() {
        return ResponseEntity.ok(service.listarActivas());
    }

    @GetMapping("/todas")
    @Operation(summary = "Listar todas")
    public ResponseEntity<List<TasaResponse>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener por ID")
    public ResponseEntity<TasaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear tasa",
               description = "Registra una nueva tasa TEA como fracción decimal. Ej: 0.0980 = 9.80%")
    public ResponseEntity<TasaResponse> crear(@Valid @RequestBody TasaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tasa")
    public ResponseEntity<TasaResponse> actualizar(@PathVariable Long id,
                                                   @Valid @RequestBody TasaRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar tasa")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        service.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar tasa")
    public ResponseEntity<Void> activar(@PathVariable Long id) {
        service.activar(id);
        return ResponseEntity.noContent().build();
    }
}
