package com.generation.daniel.aerolineaapi.scheduler;

import com.generation.daniel.aerolineaapi.entity.Reserva;
import com.generation.daniel.aerolineaapi.enums.EstadoReserva;
import com.generation.daniel.aerolineaapi.repository.ReservaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservaScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReservaScheduler.class);

    private final ReservaRepository reservaRepository;

    @Autowired
    public ReservaScheduler(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    /**
     * Tarea programada que se ejecuta cada 60 segundos (1 minuto)
     * para buscar reservas en estado PENDIENTE cuyo tiempo límite de proceso (fechaExpiracion)
     * haya pasado, y cambiarlas a estado CANCELADA para liberar los asientos correspondientes.
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void liberarReservasExpiradas() {
        LocalDateTime now = LocalDateTime.now();
        log.debug("Ejecutando limpieza de reservas expiradas. Hora actual: {}", now);
        
        List<Reserva> expiradas = reservaRepository.findByEstadoReservaAndFechaExpiracionBefore(
            EstadoReserva.PENDIENTE, 
            now
        );

        if (!expiradas.isEmpty()) {
            log.info("Se encontraron {} reservas en estado PENDIENTE que han expirado. Procediendo a liberarlas...", expiradas.size());
            for (Reserva reserva : expiradas) {
                reserva.setEstadoReserva(EstadoReserva.CANCELADA);
                reserva.setFechaExpiracion(null); // Quitar expiración al cancelar
                reservaRepository.save(reserva);
                log.info("Reserva ID: {} (Código: {}) CANCELADA automáticamente por expiración del tiempo límite de proceso", 
                    reserva.getId(), reserva.getCodigoReserva());
            }
        }
    }
}
