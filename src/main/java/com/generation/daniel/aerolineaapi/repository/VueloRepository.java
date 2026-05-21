package com.generation.daniel.aerolineaapi.repository;

import com.generation.daniel.aerolineaapi.entity.Vuelo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VueloRepository extends JpaRepository<Vuelo, Long> {
    List<Vuelo> findByOrigenAndDestino(String origen, String destino);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vuelo v WHERE v.id = :id")
    Optional<Vuelo> findByIdWithLock(@Param("id") Long id);
}
