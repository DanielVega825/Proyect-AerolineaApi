package com.generation.daniel.aerolineaapi.repository;

import com.generation.daniel.aerolineaapi.entity.Pasajero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PasajeroRepository extends JpaRepository<Pasajero, Long> {
    Optional<Pasajero> findByDocumento(String documento);
    boolean existsByDocumento(String documento);
    List<Pasajero> findByClienteId(Long clienteId);
}
