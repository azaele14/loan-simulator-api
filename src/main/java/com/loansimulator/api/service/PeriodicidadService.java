package com.loansimulator.api.service;

import com.loansimulator.api.dto.request.PeriodicidadRequest;
import com.loansimulator.api.dto.response.PeriodicidadResponse;
import com.loansimulator.api.entity.Periodicidad;
import com.loansimulator.api.exception.ConflictException;
import com.loansimulator.api.exception.ResourceNotFoundException;
import com.loansimulator.api.repository.PeriodicidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PeriodicidadService {

    private final PeriodicidadRepository repository;

    public List<PeriodicidadResponse> listarActivas() {
        return repository.findAllByActivoTrue()
                .stream().map(PeriodicidadResponse::from).toList();
    }

    public List<PeriodicidadResponse> listarTodas() {
        return repository.findAll()
                .stream().map(PeriodicidadResponse::from).toList();
    }

    public PeriodicidadResponse obtenerPorId(Long id) {
        return PeriodicidadResponse.from(findOrThrow(id));
    }

    @Transactional
    public PeriodicidadResponse crear(PeriodicidadRequest request) {
        if (repository.existsByCodigo(request.getCodigo().toUpperCase())) {
            throw new ConflictException("Ya existe una periodicidad con el código: " + request.getCodigo());
        }
        Periodicidad p = Periodicidad.builder()
                .codigo(request.getCodigo().toUpperCase())
                .descripcion(request.getDescripcion())
                .periodosAnio(request.getPeriodosAnio())
                .activo(Boolean.TRUE)
                .build();
        return PeriodicidadResponse.from(repository.save(p));
    }

    @Transactional
    public PeriodicidadResponse actualizar(Long id, PeriodicidadRequest request) {
        Periodicidad p = findOrThrow(id);
        p.setDescripcion(request.getDescripcion());
        p.setPeriodosAnio(request.getPeriodosAnio());
        return PeriodicidadResponse.from(repository.save(p));
    }

    @Transactional
    public void desactivar(Long id) {
        Periodicidad p = findOrThrow(id);
        p.setActivo(Boolean.FALSE);
        repository.save(p);
    }

    @Transactional
    public void activar(Long id) {
        Periodicidad p = findOrThrow(id);
        p.setActivo(Boolean.TRUE);
        repository.save(p);
    }

    private Periodicidad findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Periodicidad no encontrada con id: " + id));
    }
}
