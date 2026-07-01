package com.loansimulator.api.repository;

import com.loansimulator.api.entity.Periodicidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeriodicidadRepository extends JpaRepository<Periodicidad, Long> {
    List<Periodicidad> findAllByActivoTrue();
    Optional<Periodicidad> findByCodigoIgnoreCase(String codigo);
    boolean existsByCodigo(String codigo);
}
