package com.loansimulator.api.repository;

import com.loansimulator.api.entity.TablaAmortizacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TablaAmortizacionRepository extends JpaRepository<TablaAmortizacion, Long> {
    List<TablaAmortizacion> findBySimulacionIdOrderByNumeroPeriodoAsc(Long simulacionId);
}
