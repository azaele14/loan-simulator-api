package com.loansimulator.api.repository;

import com.loansimulator.api.entity.Simulacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SimulacionRepository extends JpaRepository<Simulacion, Long> {

    @Query("SELECT s FROM Simulacion s " +
           "LEFT JOIN FETCH s.tasa " +
           "LEFT JOIN FETCH s.periodicidad " +
           "WHERE s.id = :id")
    Optional<Simulacion> findByIdWithDetails(@Param("id") Long id);
}
