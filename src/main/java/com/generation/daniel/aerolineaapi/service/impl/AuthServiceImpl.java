package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.LoginRequest;
import com.generation.daniel.aerolineaapi.dto.request.RefreshRequest;
import com.generation.daniel.aerolineaapi.dto.request.RegisterRequest;
import com.generation.daniel.aerolineaapi.dto.response.AuthResponse;
import com.generation.daniel.aerolineaapi.dto.response.ClienteResponse;
import com.generation.daniel.aerolineaapi.entity.Cliente;
import com.generation.daniel.aerolineaapi.entity.Usuario;
import com.generation.daniel.aerolineaapi.exception.BadRequestException;
import com.generation.daniel.aerolineaapi.exception.ConflictException;
import com.generation.daniel.aerolineaapi.exception.UnauthorizedException;
import com.generation.daniel.aerolineaapi.mapper.ClienteMapper;
import com.generation.daniel.aerolineaapi.repository.ClienteRepository;
import com.generation.daniel.aerolineaapi.repository.UsuarioRepository;
import com.generation.daniel.aerolineaapi.security.JwtService;
import com.generation.daniel.aerolineaapi.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;

    @Autowired
    public AuthServiceImpl(
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        UsuarioRepository usuarioRepository,
        ClienteRepository clienteRepository,
        ClienteMapper clienteMapper,
        PasswordEncoder passwordEncoder,
        UserDetailsService userDetailsService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        log.info("Intento de inicio de sesión para el usuario: {}", request.username());
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );

            Usuario usuario = (Usuario) authentication.getPrincipal();
            String token = jwtService.generateToken(usuario);
            String refreshToken = jwtService.generateRefreshToken(usuario);

            List<String> roles = usuario.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

            log.info("Inicio de sesión exitoso para: {}", request.username());
            return new AuthResponse(token, refreshToken, usuario.getUsername(), roles);
        } catch (Exception e) {
            log.warn("Fallo de autenticación para usuario: {}. Razón: {}", request.username(), e.getMessage());
            throw new UnauthorizedException("Credenciales de inicio de sesión inválidas");
        }
    }

    @Override
    @Transactional
    public ClienteResponse register(RegisterRequest request) {
        log.info("Registrando nuevo cliente desde endpoint de autenticación con username: {}", request.username());
        
        // Validar unicidades globales
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ConflictException("El nombre de usuario '" + request.username() + "' ya está registrado");
        }
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictException("El correo electrónico '" + request.email() + "' ya está registrado");
        }
        if (usuarioRepository.existsByCedula(request.cedula())) {
            throw new ConflictException("La cédula '" + request.cedula() + "' ya está registrada");
        }
        if (clienteRepository.existsByPasaporte(request.pasaporte())) {
            throw new ConflictException("El pasaporte '" + request.pasaporte() + "' ya está registrado");
        }

        Cliente cliente = clienteMapper.toEntity(request);
        cliente.setPassword(passwordEncoder.encode(request.password()));

        Cliente guardado = clienteRepository.save(cliente);
        log.info("Cliente registrado con éxito en base de datos. ID: {}", guardado.getId());

        return clienteMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshRequest request) {
        log.info("Solicitud de refresco de token JWT");
        try {
            String username = jwtService.extractUsername(request.refreshToken());
            if (username == null) {
                throw new BadRequestException("Token de refresco inválido");
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if (!jwtService.isTokenValid(request.refreshToken(), userDetails)) {
                throw new UnauthorizedException("Token de refresco expirado o inválido");
            }

            String newToken = jwtService.generateToken(userDetails);
            List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

            log.info("Refresco de token JWT exitoso para: {}", username);
            return new AuthResponse(newToken, request.refreshToken(), userDetails.getUsername(), roles);
        } catch (Exception e) {
            log.warn("Fallo al refrescar token JWT: {}", e.getMessage());
            throw new UnauthorizedException("No se pudo refrescar el token de acceso: " + e.getMessage());
        }
    }
}
