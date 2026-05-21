package com.generation.daniel.aerolineaapi.repository;

import com.generation.daniel.aerolineaapi.entity.TipoAvion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoAvionRepository extends JpaRepository<TipoAvion, Long> {
}
