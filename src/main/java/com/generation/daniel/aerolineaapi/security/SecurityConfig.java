package com.generation.daniel.aerolineaapi.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    @Autowired
    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, CustomUserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable) // Deshabilitado para APIs REST stateless
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas de autenticación y documentación
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                
                // Vuelos: lectura pública, modificación administrativa/técnica
                .requestMatchers(HttpMethod.GET, "/vuelos/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/vuelos/**").hasAnyRole("ADMIN", "OPERADOR", "GERENTE")
                .requestMatchers(HttpMethod.PUT, "/vuelos/**").hasAnyRole("ADMIN", "OPERADOR", "GERENTE")
                .requestMatchers(HttpMethod.DELETE, "/vuelos/**").hasRole("ADMIN")
                
                // Aviones y Tipos de Aviones
                .requestMatchers(HttpMethod.GET, "/aviones/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/aviones/**").hasAnyRole("ADMIN", "OPERADOR", "GERENTE")
                .requestMatchers(HttpMethod.PUT, "/aviones/**").hasAnyRole("ADMIN", "OPERADOR", "GERENTE")
                .requestMatchers(HttpMethod.DELETE, "/aviones/**").hasRole("ADMIN")
                
                .requestMatchers(HttpMethod.GET, "/tipos-aviones/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/tipos-aviones/**").hasAnyRole("ADMIN", "OPERADOR", "GERENTE")
                .requestMatchers(HttpMethod.PUT, "/tipos-aviones/**").hasAnyRole("ADMIN", "OPERADOR", "GERENTE")
                .requestMatchers(HttpMethod.DELETE, "/tipos-aviones/**").hasRole("ADMIN")
                
                // Trabajadores: Gestión exclusiva del ADMIN
                .requestMatchers("/trabajadores/**").hasRole("ADMIN")
                
                // Clientes: Listar es del ADMIN, pero otras acciones requieren autenticación
                .requestMatchers(HttpMethod.GET, "/clientes").hasRole("ADMIN")
                .requestMatchers("/clientes/**").authenticated()

                // Pasajeros y Reservas: Requiere autenticación
                .requestMatchers("/pasajeros/**").authenticated()
                .requestMatchers("/reservas/**").authenticated()
                
                // Cualquier otra solicitud debe autenticarse
                .anyRequest().authenticated()
            );

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*")); // En producción especificar dominios reales
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Cache-Control", "Accept", "X-Requested-With"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(false); // Cambiar a true si se restringe orígenes
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
