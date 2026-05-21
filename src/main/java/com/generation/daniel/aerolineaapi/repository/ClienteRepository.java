package com.generation.daniel.aerolineaapi.repository;

import com.generation.daniel.aerolineaapi.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByPasaporte(String pasaporte);
    boolean existsByPasaporte(String pasaporte);
}
