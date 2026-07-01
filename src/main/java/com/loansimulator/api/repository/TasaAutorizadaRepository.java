package com.loansimulator.api.repository;

import com.loansimulator.api.entity.TasaAutorizada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface TasaAutorizadaRepository extends JpaRepository<TasaAutorizada, Long> {
    List<TasaAutorizada> findAllByActivoTrue();
    boolean existsByTasa(BigDecimal tasa);
}
