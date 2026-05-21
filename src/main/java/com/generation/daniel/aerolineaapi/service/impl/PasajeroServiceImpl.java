package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.PasajeroRequest;
import com.generation.daniel.aerolineaapi.dto.response.PasajeroResponse;
import com.generation.daniel.aerolineaapi.entity.Cliente;
import com.generation.daniel.aerolineaapi.entity.Pasajero;
import com.generation.daniel.aerolineaapi.exception.ConflictException;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.PasajeroMapper;
import com.generation.daniel.aerolineaapi.repository.ClienteRepository;
import com.generation.daniel.aerolineaapi.repository.PasajeroRepository;
import com.generation.daniel.aerolineaapi.service.PasajeroService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PasajeroServiceImpl implements PasajeroService {

    private static final Logger log = LoggerFactory.getLogger(PasajeroServiceImpl.class);

    private final PasajeroRepository pasajeroRepository;
    private final ClienteRepository clienteRepository;
    private final PasajeroMapper pasajeroMapper;

    @Autowired
    public PasajeroServiceImpl(
        PasajeroRepository pasajeroRepository,
        ClienteRepository clienteRepository,
        PasajeroMapper pasajeroMapper
    ) {
        this.pasajeroRepository = pasajeroRepository;
        this.clienteRepository = clienteRepository;
        this.pasajeroMapper = pasajeroMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PasajeroResponse> findAll() {
        log.info("Listando todos los pasajeros");
        return pasajeroRepository.findAll().stream()
            .map(pasajeroMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PasajeroResponse findById(Long id) {
        log.info("Buscando pasajero con ID: {}", id);
        return pasajeroRepository.findById(id)
            .map(pasajeroMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Pasajero no encontrado con ID: " + id));
    }

    @Override
    @Transactional
    public PasajeroResponse save(PasajeroRequest request) {
        log.info("Registrando pasajero con documento: {}", request.documento());
        if (pasajeroRepository.existsByDocumento(request.documento())) {
            throw new ConflictException("Ya existe un pasajero registrado con el documento: " + request.documento());
        }

        Cliente cliente = clienteRepository.findById(request.clienteId())
            .orElseThrow(() -> new ResourceNotFoundException("Cliente titular no encontrado con ID: " + request.clienteId()));

        Pasajero pasajero = pasajeroMapper.toEntity(request, cliente);
        Pasajero guardado = pasajeroRepository.save(pasajero);
        return pasajeroMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public PasajeroResponse update(Long id, PasajeroRequest request) {
        log.info("Actualizando pasajero con ID: {}", id);
        Pasajero pasajero = pasajeroRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Pasajero no encontrado con ID: " + id));

        // Validar unicidad del documento si cambia
        if (!pasajero.getDocumento().equals(request.documento()) && pasajeroRepository.existsByDocumento(request.documento())) {
            throw new ConflictException("Ya existe un pasajero registrado con el documento: " + request.documento());
        }

        Cliente cliente = null;
        if (!pasajero.getCliente().getId().equals(request.clienteId())) {
            cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente titular no encontrado con ID: " + request.clienteId()));
        }

        pasajeroMapper.updateEntity(request, pasajero, cliente);
        Pasajero actualizado = pasajeroRepository.save(pasajero);
        return pasajeroMapper.toResponse(actualizado);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminando pasajero con ID: {}", id);
        if (!pasajeroRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pasajero no encontrado con ID: " + id);
        }
        pasajeroRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PasajeroResponse> findByClienteId(Long clienteId) {
        log.info("Listando pasajeros asociados al cliente ID: {}", clienteId);
        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no encontrado con ID: " + clienteId);
        }
        return pasajeroRepository.findByClienteId(clienteId).stream()
            .map(pasajeroMapper::toResponse)
            .collect(Collectors.toList());
    }
}
