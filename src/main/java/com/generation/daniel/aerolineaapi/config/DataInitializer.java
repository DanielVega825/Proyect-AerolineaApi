package com.generation.daniel.aerolineaapi.config;

import com.generation.daniel.aerolineaapi.entity.Trabajador;
import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import com.generation.daniel.aerolineaapi.enums.RolTrabajador;
import com.generation.daniel.aerolineaapi.repository.TrabajadorRepository;
import com.generation.daniel.aerolineaapi.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
        UsuarioRepository usuarioRepository,
        TrabajadorRepository trabajadorRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!usuarioRepository.existsByUsername("admin")) {
            log.info("Iniciando inicialización de datos sembrados (seeding)...");
            
            Trabajador admin = new Trabajador();
            admin.setNombre("Administrador");
            admin.setApellido("Sistema");
            admin.setCedula("0000000000");
            admin.setEmail("admin@aerolinea.com");
            admin.setTelefono("+573000000000");
            admin.setEstado(EstadoUsuario.ACTIVO);
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("Admin123*"));
            admin.setRol(RolTrabajador.ADMIN);
            admin.setSalario(new BigDecimal("5000.00"));
            admin.setFechaContratacion(LocalDate.now());
            admin.setArea("Sistemas");
            admin.setTurno("Completo");
            admin.setCodigoEmpleado("EMP-ADMIN01");

            trabajadorRepository.save(admin);
            log.info("Usuario Administrador inicial sembrado con éxito!");
            log.info("Credenciales -> Username: admin | Password: Admin123*");
        } else {
            log.info("El usuario admin ya existe, omitiendo siembra inicial.");
        }
    }
}
