package com.generation.daniel.aerolineaapi.repository;

import com.generation.daniel.aerolineaapi.entity.Asiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AsientoRepository extends JpaRepository<Asiento, Long> {
    List<Asiento> findByAvionId(Long avionId);
}
