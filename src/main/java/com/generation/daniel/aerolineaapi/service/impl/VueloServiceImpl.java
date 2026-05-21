package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.VueloRequest;
import com.generation.daniel.aerolineaapi.dto.response.VueloResponse;
import com.generation.daniel.aerolineaapi.entity.Vuelo;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.VueloMapper;
import com.generation.daniel.aerolineaapi.repository.VueloRepository;
import com.generation.daniel.aerolineaapi.service.VueloService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VueloServiceImpl implements VueloService {

    private static final Logger log = LoggerFactory.getLogger(VueloServiceImpl.class);

    private final VueloRepository vueloRepository;
    private final VueloMapper vueloMapper;

    @Autowired
    public VueloServiceImpl(VueloRepository vueloRepository, VueloMapper vueloMapper) {
        this.vueloRepository = vueloRepository;
        this.vueloMapper = vueloMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VueloResponse> findAll() {
        log.info("Listando todos los vuelos");
        return vueloRepository.findAll().stream()
            .map(vueloMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public VueloResponse findById(Long id) {
        log.info("Buscando vuelo con ID: {}", id);
        return vueloRepository.findById(id)
            .map(vueloMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Vuelo no encontrado con ID: " + id));
    }

    @Override
    @Transactional
    public VueloResponse save(VueloRequest request) {
        log.info("Creando nuevo vuelo: {} -> {}", request.origen(), request.destino());
        Vuelo vuelo = vueloMapper.toEntity(request);
        Vuelo guardado = vueloRepository.save(vuelo);
        return vueloMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public VueloResponse update(Long id, VueloRequest request) {
        log.info("Actualizando vuelo con ID: {}", id);
        Vuelo vuelo = vueloRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vuelo no encontrado con ID: " + id));
        
        vueloMapper.updateEntity(request, vuelo);
        Vuelo actualizado = vueloRepository.save(vuelo);
        return vueloMapper.toResponse(actualizado);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminando vuelo con ID: {}", id);
        if (!vueloRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vuelo no encontrado con ID: " + id);
        }
        vueloRepository.deleteById(id);
    }
}
