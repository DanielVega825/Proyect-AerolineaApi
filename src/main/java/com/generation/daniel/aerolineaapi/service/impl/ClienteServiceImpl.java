package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.ClienteRequest;
import com.generation.daniel.aerolineaapi.dto.response.ClienteResponse;
import com.generation.daniel.aerolineaapi.entity.Cliente;
import com.generation.daniel.aerolineaapi.exception.ConflictException;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.ClienteMapper;
import com.generation.daniel.aerolineaapi.repository.ClienteRepository;
import com.generation.daniel.aerolineaapi.repository.UsuarioRepository;
import com.generation.daniel.aerolineaapi.service.ClienteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteServiceImpl implements ClienteService {

    private static final Logger log = LoggerFactory.getLogger(ClienteServiceImpl.class);

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public ClienteServiceImpl(
        ClienteRepository clienteRepository,
        UsuarioRepository usuarioRepository,
        ClienteMapper clienteMapper,
        PasswordEncoder passwordEncoder
    ) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteMapper = clienteMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> findAll() {
        log.info("Listando todos los clientes");
        return clienteRepository.findAll().stream()
            .map(clienteMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse findById(Long id) {
        log.info("Buscando cliente con ID: {}", id);
        return clienteRepository.findById(id)
            .map(clienteMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + id));
    }

    @Override
    @Transactional
    public ClienteResponse save(ClienteRequest request) {
        log.info("Creando nuevo cliente con username: {}", request.username());
        validateUniqueness(null, request.username(), request.email(), request.cedula(), request.pasaporte());

        Cliente cliente = clienteMapper.toEntity(request);
        cliente.setPassword(passwordEncoder.encode(request.password()));
        
        Cliente guardado = clienteRepository.save(cliente);
        return clienteMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public ClienteResponse update(Long id, ClienteRequest request) {
        log.info("Actualizando cliente con ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + id));

        validateUniqueness(id, request.username(), request.email(), request.cedula(), request.pasaporte());

        clienteMapper.updateEntity(request, cliente);
        if (request.password() != null && !request.password().isBlank()) {
            cliente.setPassword(passwordEncoder.encode(request.password()));
        }

        Cliente actualizado = clienteRepository.save(cliente);
        return clienteMapper.toResponse(actualizado);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminando cliente con ID: {}", id);
        if (!clienteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente no encontrado con ID: " + id);
        }
        clienteRepository.deleteById(id);
    }

    private void validateUniqueness(Long id, String username, String email, String cedula, String pasaporte) {
        usuarioRepository.findByUsername(username).ifPresent(u -> {
            if (id == null || !u.getId().equals(id)) {
                throw new ConflictException("El nombre de usuario '" + username + "' ya está registrado");
            }
        });

        usuarioRepository.findByEmail(email).ifPresent(u -> {
            if (id == null || !u.getId().equals(id)) {
                throw new ConflictException("El correo electrónico '" + email + "' ya está registrado");
            }
        });

        usuarioRepository.findByCedula(cedula).ifPresent(u -> {
            if (id == null || !u.getId().equals(id)) {
                throw new ConflictException("La cédula '" + cedula + "' ya está registrada");
            }
        });

        clienteRepository.findByPasaporte(pasaporte).ifPresent(c -> {
            if (id == null || !c.getId().equals(id)) {
                throw new ConflictException("El pasaporte '" + pasaporte + "' ya está registrado");
            }
        });
    }
}
