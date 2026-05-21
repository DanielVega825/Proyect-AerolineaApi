package com.generation.daniel.aerolineaapi.repository;

import com.generation.daniel.aerolineaapi.entity.Reserva;
import com.generation.daniel.aerolineaapi.enums.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    Optional<Reserva> findByCodigoReserva(String codigoReserva);
    boolean existsByCodigoReserva(String codigoReserva);
    List<Reserva> findByPasajeroId(Long pasajeroId);
    List<Reserva> findByVueloId(Long vueloId);

    @Query("SELECT COUNT(r) > 0 FROM Reserva r WHERE r.vuelo.id = :vueloId AND r.asiento.id = :asientoId AND r.estadoReserva IN :estados AND (r.fechaExpiracion IS NULL OR r.fechaExpiracion > :now)")
    boolean isAsientoOcupado(
        @Param("vueloId") Long vueloId, 
        @Param("asientoId") Long asientoId, 
        @Param("estados") List<EstadoReserva> estados,
        @Param("now") LocalDateTime now
    );

    List<Reserva> findByEstadoReservaAndFechaExpiracionBefore(EstadoReserva estado, LocalDateTime now);
}
