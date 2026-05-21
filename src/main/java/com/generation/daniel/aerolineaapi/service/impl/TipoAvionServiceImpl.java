package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.TipoAvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.TipoAvionResponse;
import com.generation.daniel.aerolineaapi.entity.TipoAvion;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.TipoAvionMapper;
import com.generation.daniel.aerolineaapi.repository.TipoAvionRepository;
import com.generation.daniel.aerolineaapi.service.TipoAvionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TipoAvionServiceImpl implements TipoAvionService {

    private static final Logger log = LoggerFactory.getLogger(TipoAvionServiceImpl.class);

    private final TipoAvionRepository tipoAvionRepository;
    private final TipoAvionMapper tipoAvionMapper;

    @Autowired
    public TipoAvionServiceImpl(TipoAvionRepository tipoAvionRepository, TipoAvionMapper tipoAvionMapper) {
        this.tipoAvionRepository = tipoAvionRepository;
        this.tipoAvionMapper = tipoAvionMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoAvionResponse> findAll() {
        log.info("Listando todos los tipos de aviones");
        return tipoAvionRepository.findAll().stream()
            .map(tipoAvionMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TipoAvionResponse findById(Long id) {
        log.info("Buscando tipo de avión con ID: {}", id);
        return tipoAvionRepository.findById(id)
            .map(tipoAvionMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Tipo de avión no encontrado con ID: " + id));
    }

    @Override
    @Transactional
    public TipoAvionResponse save(TipoAvionRequest request) {
        log.info("Creando nuevo tipo de avión: {} - {}", request.fabricante(), request.modelo());
        TipoAvion tipoAvion = tipoAvionMapper.toEntity(request);
        TipoAvion guardado = tipoAvionRepository.save(tipoAvion);
        return tipoAvionMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public TipoAvionResponse update(Long id, TipoAvionRequest request) {
        log.info("Actualizando tipo de avión con ID: {}", id);
        TipoAvion tipoAvion = tipoAvionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tipo de avión no encontrado con ID: " + id));

        tipoAvion.setModelo(request.modelo());
        tipoAvion.setCapacidad(request.capacidad());
        tipoAvion.setFabricante(request.fabricante());

        TipoAvion actualizado = tipoAvionRepository.save(tipoAvion);
        return tipoAvionMapper.toResponse(actualizado);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminando tipo de avión con ID: {}", id);
        if (!tipoAvionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tipo de avión no encontrado con ID: " + id);
        }
        tipoAvionRepository.deleteById(id);
    }
}
