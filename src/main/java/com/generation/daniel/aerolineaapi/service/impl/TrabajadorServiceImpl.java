package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.TrabajadorRequest;
import com.generation.daniel.aerolineaapi.dto.response.TrabajadorResponse;
import com.generation.daniel.aerolineaapi.entity.Trabajador;
import com.generation.daniel.aerolineaapi.exception.ConflictException;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.TrabajadorMapper;
import com.generation.daniel.aerolineaapi.repository.TrabajadorRepository;
import com.generation.daniel.aerolineaapi.repository.UsuarioRepository;
import com.generation.daniel.aerolineaapi.service.TrabajadorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrabajadorServiceImpl implements TrabajadorService {

    private static final Logger log = LoggerFactory.getLogger(TrabajadorServiceImpl.class);

    private final TrabajadorRepository trabajadorRepository;
    private final UsuarioRepository usuarioRepository;
    private final TrabajadorMapper trabajadorMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public TrabajadorServiceImpl(
        TrabajadorRepository trabajadorRepository,
        UsuarioRepository usuarioRepository,
        TrabajadorMapper trabajadorMapper,
        PasswordEncoder passwordEncoder
    ) {
        this.trabajadorRepository = trabajadorRepository;
        this.usuarioRepository = usuarioRepository;
        this.trabajadorMapper = trabajadorMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrabajadorResponse> findAll() {
        log.info("Listando todos los trabajadores");
        return trabajadorRepository.findAll().stream()
            .map(trabajadorMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TrabajadorResponse findById(Long id) {
        log.info("Buscando trabajador con ID: {}", id);
        return trabajadorRepository.findById(id)
            .map(trabajadorMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Trabajador no encontrado con ID: " + id));
    }

    @Override
    @Transactional
    public TrabajadorResponse save(TrabajadorRequest request) {
        log.info("Creando nuevo trabajador con username: {}", request.username());
        validateUniqueness(null, request.username(), request.email(), request.cedula(), request.codigoEmpleado());

        Trabajador trabajador = trabajadorMapper.toEntity(request);
        trabajador.setPassword(passwordEncoder.encode(request.password()));
        
        Trabajador guardado = trabajadorRepository.save(trabajador);
        return trabajadorMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public TrabajadorResponse update(Long id, TrabajadorRequest request) {
        log.info("Actualizando trabajador con ID: {}", id);
        Trabajador trabajador = trabajadorRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trabajador no encontrado con ID: " + id));

        validateUniqueness(id, request.username(), request.email(), request.cedula(), request.codigoEmpleado());

        trabajadorMapper.updateEntity(request, trabajador);
        if (request.password() != null && !request.password().isBlank()) {
            trabajador.setPassword(passwordEncoder.encode(request.password()));
        }

        Trabajador actualizado = trabajadorRepository.save(trabajador);
        return trabajadorMapper.toResponse(actualizado);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminando trabajador con ID: {}", id);
        if (!trabajadorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Trabajador no encontrado con ID: " + id);
        }
        trabajadorRepository.deleteById(id);
    }

    private void validateUniqueness(Long id, String username, String email, String cedula, String codigoEmpleado) {
        usuarioRepository.findByUsername(username).ifPresent(u -> {
            if (id == null || !u.getId().equals(id)) {
                throw new ConflictException("El nombre de usuario '" + username + "' ya está registrado");
            }
        });

        usuarioRepository.findByEmail(email).ifPresent(u -> {
            if (id == null || !u.getId().equals(id)) {
                throw new ConflictException("El correo electrónico corporativo '" + email + "' ya está registrado");
            }
        });

        usuarioRepository.findByCedula(cedula).ifPresent(u -> {
            if (id == null || !u.getId().equals(id)) {
                throw new ConflictException("La cédula '" + cedula + "' ya está registrada");
            }
        });

        trabajadorRepository.findByCodigoEmpleado(codigoEmpleado).ifPresent(t -> {
            if (id == null || !t.getId().equals(id)) {
                throw new ConflictException("El código de empleado '" + codigoEmpleado + "' ya está registrado");
            }
        });
    }
}
