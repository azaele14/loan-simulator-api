package com.loansimulator.api.service;

import com.loansimulator.api.dto.request.SimulacionRequest;
import com.loansimulator.api.dto.response.SimulacionResponse;
import com.loansimulator.api.dto.response.TablaAmortizacionResponse;
import com.loansimulator.api.entity.*;
import com.loansimulator.api.exception.ResourceNotFoundException;
import com.loansimulator.api.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SimuladorService {

    private final SimulacionRepository       simulacionRepository;
    private final TablaAmortizacionRepository tablaAmortizacionRepository;
    private final TasaAutorizadaService      tasaService;
    private final PeriodicidadRepository     periodicidadRepository;
    private final CatCalculatorService       catCalculator;
    private final EntityManager              entityManager;

    @Transactional
    public SimulacionResponse simular(SimulacionRequest request, String username) {
        // 1. Validar catálogos
        TasaAutorizada tasa = tasaService.findOrThrow(request.getTasaId());
        if (!tasa.getActivo()) {
            throw new ResourceNotFoundException("La tasa seleccionada está inactiva.");
        }

        Periodicidad periodicidad = periodicidadRepository.findById(request.getPeriodicidadId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Periodicidad no encontrada con id: " + request.getPeriodicidadId()));
        if (!periodicidad.getActivo()) {
            throw new ResourceNotFoundException("La periodicidad seleccionada está inactiva.");
        }

        // 2. Persistir simulación
        Simulacion simulacion = Simulacion.builder()
                .monto(request.getMonto())
                .tasa(tasa)
                .periodicidad(periodicidad)
                .numPeriodos(request.getNumPeriodos())
                .metodo(request.getMetodo().name())
                .usuario(username)
                .build();
        simulacion = simulacionRepository.save(simulacion);
        simulacionRepository.flush();

        // 3. Invocar función PL/pgSQL para generar tabla de amortización
        invocarFuncionAmortizacion(simulacion.getId(), request.getMonto(),
                tasa.getTasa(), periodicidad.getPeriodosAnio(), request.getNumPeriodos(),
                request.getMetodo().name());

        // 4. Recuperar tabla generada
        List<TablaAmortizacion> filas =
                tablaAmortizacionRepository.findBySimulacionIdOrderByNumeroPeriodoAsc(simulacion.getId());

        // 5. Calcular CAT usando Newton-Raphson (IRR)
        List<BigDecimal> pagos = filas.stream().map(TablaAmortizacion::getCuota).toList();
        BigDecimal comision    = request.getComisionApertura() != null
                ? request.getComisionApertura() : BigDecimal.ZERO;
        BigDecimal cat = catCalculator.calcular(request.getMonto(), pagos,
                periodicidad.getPeriodosAnio(), comision);

        // 6. Construir respuesta
        return SimulacionResponse.from(simulacion, tasa, periodicidad, filas, cat);
    }

    @Transactional(readOnly = true)
    public SimulacionResponse obtenerPorId(Long id) {
        Simulacion simulacion = simulacionRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Simulación no encontrada con id: " + id));

        List<TablaAmortizacion> filas =
                tablaAmortizacionRepository.findBySimulacionIdOrderByNumeroPeriodoAsc(id);

        List<BigDecimal> pagos = filas.stream().map(TablaAmortizacion::getCuota).toList();
        BigDecimal cat = catCalculator.calcular(simulacion.getMonto(), pagos,
                simulacion.getPeriodicidad().getPeriodosAnio(), BigDecimal.ZERO);

        return SimulacionResponse.from(simulacion, simulacion.getTasa(),
                simulacion.getPeriodicidad(), filas, cat);
    }

    // ── Invocación de función PL/pgSQL ───────────────────────────────────────

    private void invocarFuncionAmortizacion(Long simulacionId, BigDecimal monto,
                                             BigDecimal tasaTea, int periodosAnio,
                                             int numPeriodos, String metodo) {
        log.debug("Invocando generar_tabla_amortizacion para simulacion_id={}", simulacionId);

        StoredProcedureQuery query = entityManager
                .createStoredProcedureQuery("generar_tabla_amortizacion");

        query.registerStoredProcedureParameter(1, Long.class,       ParameterMode.IN);
        query.registerStoredProcedureParameter(2, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, Integer.class,    ParameterMode.IN);
        query.registerStoredProcedureParameter(5, Integer.class,    ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class,     ParameterMode.IN);

        query.setParameter(1, simulacionId);
        query.setParameter(2, monto);
        query.setParameter(3, tasaTea);
        query.setParameter(4, periodosAnio);
        query.setParameter(5, numPeriodos);
        query.setParameter(6, metodo);

        query.execute();
    }
}
