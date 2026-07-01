package com.loansimulator.api.service;

import com.loansimulator.api.dto.request.TasaRequest;
import com.loansimulator.api.dto.response.TasaResponse;
import com.loansimulator.api.entity.TasaAutorizada;
import com.loansimulator.api.exception.ConflictException;
import com.loansimulator.api.exception.ResourceNotFoundException;
import com.loansimulator.api.repository.TasaAutorizadaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TasaAutorizadaService {

    private final TasaAutorizadaRepository repository;

    public List<TasaResponse> listarActivas() {
        return repository.findAllByActivoTrue()
                .stream().map(TasaResponse::from).toList();
    }

    public List<TasaResponse> listarTodas() {
        return repository.findAll()
                .stream().map(TasaResponse::from).toList();
    }

    public TasaResponse obtenerPorId(Long id) {
        return TasaResponse.from(findOrThrow(id));
    }

    @Transactional
    public TasaResponse crear(TasaRequest request) {
        if (repository.existsByTasa(request.getTasa())) {
            throw new ConflictException("Ya existe una tasa registrada: " + request.getTasa());
        }
        TasaAutorizada t = TasaAutorizada.builder()
                .tasa(request.getTasa())
                .descripcion(request.getDescripcion())
                .activo(Boolean.TRUE)
                .build();
        return TasaResponse.from(repository.save(t));
    }

    @Transactional
    public TasaResponse actualizar(Long id, TasaRequest request) {
        TasaAutorizada t = findOrThrow(id);
        t.setTasa(request.getTasa());
        t.setDescripcion(request.getDescripcion());
        return TasaResponse.from(repository.save(t));
    }

    @Transactional
    public void desactivar(Long id) {
        TasaAutorizada t = findOrThrow(id);
        t.setActivo(Boolean.FALSE);
        repository.save(t);
    }

    @Transactional
    public void activar(Long id) {
        TasaAutorizada t = findOrThrow(id);
        t.setActivo(Boolean.TRUE);
        repository.save(t);
    }

    public TasaAutorizada findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tasa no encontrada con id: " + id));
    }
}
