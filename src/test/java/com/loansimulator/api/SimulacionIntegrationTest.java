package com.loansimulator.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.loansimulator.api.dto.request.SimulacionRequest;
import com.loansimulator.api.dto.response.SimulacionResponse;
import com.loansimulator.api.dto.response.TablaAmortizacionResponse;
import com.loansimulator.api.model.MetodoAmortizacion;
import com.loansimulator.api.service.SimuladorService;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@Transactional
class SimulacionIntegrationTest {

    /** Ids de los datos iniciales de V3__seed_data.sql: tasa 9.80% anual y periodicidad mensual. */
    private static final long TASA_9_80 = 4L;
    private static final long MENSUAL = 4L;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private SimuladorService simulador;

    @Autowired
    private EntityManager entityManager;

    @Test
    void metodoFrancesTieneCuotaFijaYLiquidaElSaldo() {
        SimulacionResponse respuesta = simular(MetodoAmortizacion.FRANCES, null);
        List<TablaAmortizacionResponse> tabla = respuesta.getTablaAmortizacion();

        assertThat(tabla).hasSize(12);
        assertThat(tabla.get(5).getCuota()).isEqualByComparingTo(tabla.get(0).getCuota());
        assertTablaLiquidaElPrestamo(tabla);
    }

    @Test
    void metodoAlemanTieneCapitalFijoYLiquidaElSaldo() {
        SimulacionResponse respuesta = simular(MetodoAmortizacion.ALEMAN, null);
        List<TablaAmortizacionResponse> tabla = respuesta.getTablaAmortizacion();

        assertThat(tabla).hasSize(12);
        assertThat(tabla.get(5).getCapital()).isEqualByComparingTo(tabla.get(0).getCapital());
        assertThat(tabla.get(11).getCuota()).isLessThan(tabla.get(0).getCuota());
        assertTablaLiquidaElPrestamo(tabla);
    }

    @Test
    void sinComisionElCatEsIgualALaTasaAnual() {
        assertThat(simular(MetodoAmortizacion.FRANCES, null).getCatPorcentaje()).isEqualByComparingTo("9.80");
    }

    @Test
    void laComisionDeAperturaAumentaElCat() {
        BigDecimal sinComision = simular(MetodoAmortizacion.FRANCES, null).getCatPorcentaje();
        BigDecimal conComision = simular(MetodoAmortizacion.FRANCES, "500.00").getCatPorcentaje();

        assertThat(conComision).isGreaterThan(sinComision);
    }

    @Test
    void alConsultarLaSimulacionElCatConservaLaComision() {
        SimulacionResponse creada = simular(MetodoAmortizacion.FRANCES, "500.00");
        entityManager.flush();
        entityManager.clear();

        SimulacionResponse consultada = simulador.obtenerPorId(creada.getSimulacionId());

        assertThat(consultada.getCatPorcentaje()).isEqualByComparingTo(creada.getCatPorcentaje());
    }

    private SimulacionResponse simular(MetodoAmortizacion metodo, String comision) {
        SimulacionRequest request = new SimulacionRequest();
        request.setMonto(new BigDecimal("10000.00"));
        request.setTasaId(TASA_9_80);
        request.setPeriodicidadId(MENSUAL);
        request.setNumPeriodos(12);
        request.setMetodo(metodo);
        request.setComisionApertura(comision == null ? null : new BigDecimal(comision));
        return simulador.simular(request, "admin");
    }

    private void assertTablaLiquidaElPrestamo(List<TablaAmortizacionResponse> tabla) {
        BigDecimal capitalPagado = tabla.stream()
                .map(TablaAmortizacionResponse::getCapital)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(capitalPagado).isEqualByComparingTo("10000.00");
        assertThat(tabla.get(tabla.size() - 1).getSaldoFinal()).isEqualByComparingTo("0");
    }
}
