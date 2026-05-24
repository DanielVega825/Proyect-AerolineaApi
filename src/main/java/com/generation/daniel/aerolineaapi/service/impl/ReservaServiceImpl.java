package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.ReservaRequest;
import com.generation.daniel.aerolineaapi.dto.response.ReservaResponse;
import com.generation.daniel.aerolineaapi.entity.Pasajero;
import com.generation.daniel.aerolineaapi.entity.Reserva;
import com.generation.daniel.aerolineaapi.entity.Vuelo;
import com.generation.daniel.aerolineaapi.enums.EstadoReserva;
import com.generation.daniel.aerolineaapi.enums.EstadoVuelo;
import com.generation.daniel.aerolineaapi.exception.BadRequestException;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.ReservaMapper;
import com.generation.daniel.aerolineaapi.repository.PasajeroRepository;
import com.generation.daniel.aerolineaapi.repository.ReservaRepository;
import com.generation.daniel.aerolineaapi.repository.VueloRepository;
import com.generation.daniel.aerolineaapi.service.ReservaService;
import com.generation.daniel.aerolineaapi.entity.Asiento;
import com.generation.daniel.aerolineaapi.repository.AsientoRepository;
import com.generation.daniel.aerolineaapi.exception.ConflictException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

@Service
public class ReservaServiceImpl implements ReservaService {

    private static final Logger log = LoggerFactory.getLogger(ReservaServiceImpl.class);

    private final ReservaRepository reservaRepository;
    private final PasajeroRepository pasajeroRepository;
    private final VueloRepository vueloRepository;
    private final AsientoRepository asientoRepository;
    private final ReservaMapper reservaMapper;
    private final Executor taskExecutor;

    @Autowired
    public ReservaServiceImpl(
        ReservaRepository reservaRepository,
        PasajeroRepository pasajeroRepository,
        VueloRepository vueloRepository,
        AsientoRepository asientoRepository,
        ReservaMapper reservaMapper,
        @Qualifier("taskExecutor") Executor taskExecutor
    ) {
        this.reservaRepository = reservaRepository;
        this.pasajeroRepository = pasajeroRepository;
        this.vueloRepository = vueloRepository;
        this.asientoRepository = asientoRepository;
        this.reservaMapper = reservaMapper;
        this.taskExecutor = taskExecutor;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponse> findAll() {
        log.info("Listando todas las reservas");
        return reservaRepository.findAll().stream()
            .map(reservaMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaResponse findById(Long id) {
        log.info("Buscando reserva con ID: {}", id);
        return reservaRepository.findById(id)
            .map(reservaMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));
    }

    @Override
    @Transactional
    public ReservaResponse save(ReservaRequest request) {
        log.info("Iniciando creación de reserva para pasajero ID: {} en vuelo ID: {}", request.pasajeroId(), request.vueloId());
        
        Pasajero pasajero = pasajeroRepository.findById(request.pasajeroId())
            .orElseThrow(() -> new ResourceNotFoundException("Pasajero no encontrado con ID: " + request.pasajeroId()));
        
        // Bloqueo pesimista en base de datos para evitar solapamientos concurrentes
        Vuelo vuelo = vueloRepository.findByIdWithLock(request.vueloId())
            .orElseThrow(() -> new ResourceNotFoundException("Vuelo no encontrado con ID: " + request.vueloId()));

        if (vuelo.getEstado() == EstadoVuelo.CANCELADO) {
            throw new BadRequestException("No se pueden realizar reservas para un vuelo cancelado");
        }

        Asiento asiento = asientoRepository.findById(request.asientoId())
            .orElseThrow(() -> new ResourceNotFoundException("Asiento no encontrado con ID: " + request.asientoId()));

        // Validar que el asiento pertenezca al avión del vuelo
        if (vuelo.getAvion() == null || asiento.getAvion() == null ||
            !vuelo.getAvion().getId().equals(asiento.getAvion().getId())) {
            throw new BadRequestException("El asiento seleccionado no pertenece al avión de este vuelo");
        }

        // Validar disponibilidad frente a otras reservas (activas o pendientes no expiradas)
        List<EstadoReserva> estadosActivos = List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);
        LocalDateTime now = LocalDateTime.now();
        if (reservaRepository.isAsientoOcupado(vuelo.getId(), asiento.getId(), estadosActivos, now)) {
            throw new ConflictException("El asiento " + asiento.getNumeroAsiento() + " ya está ocupado o en proceso de reserva para este vuelo");
        }

        Reserva reserva = reservaMapper.toEntity(request, pasajero, vuelo, asiento);
        reserva.setEstadoReserva(EstadoReserva.PENDIENTE);
        reserva.setCodigoReserva(generateUniqueBookingCode());
        reserva.setFechaReserva(LocalDateTime.now());
        // Establecer fecha de expiración de 10 minutos (tiempo de proceso de reserva)
        reserva.setFechaExpiracion(LocalDateTime.now().plusMinutes(10));

        Reserva guardada = reservaRepository.save(reserva);
        log.info("Reserva guardada con ID: {} y código: {}", guardada.getId(), guardada.getCodigoReserva());

        // Lanzar procesamiento de pago y notificación en segundo plano concurrentemente
        procesarReservaAsync(guardada.getId());

        return reservaMapper.toResponse(guardada);
    }

    @Override
    @Transactional
    public ReservaResponse update(Long id, ReservaRequest request) {
        log.info("Actualizando reserva con ID: {}", id);
        Reserva reserva = reservaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));

        Pasajero pasajero = pasajeroRepository.findById(request.pasajeroId())
            .orElseThrow(() -> new ResourceNotFoundException("Pasajero no encontrado con ID: " + request.pasajeroId()));
        
        Vuelo vuelo = vueloRepository.findById(request.vueloId())
            .orElseThrow(() -> new ResourceNotFoundException("Vuelo no encontrado con ID: " + request.vueloId()));

        reserva.setPasajero(pasajero);
        reserva.setVuelo(vuelo);
        reserva.setClase(request.clase());
        reserva.setPrecioPagado(request.precioPagado());
        reserva.setMetodoPago(request.metodoPago());
        reserva.setObservaciones(request.observaciones());

        Reserva actualizada = reservaRepository.save(reserva);
        return reservaMapper.toResponse(actualizada);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminando reserva con ID: {}", id);
        if (!reservaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reserva no encontrada con ID: " + id);
        }
        reservaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ReservaResponse confirm(Long id) {
        log.info("Confirmando reserva con ID: {}", id);
        Reserva reserva = reservaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));
        reserva.setEstadoReserva(EstadoReserva.CONFIRMADA);
        reserva.setFechaExpiracion(null); // Consolidar permanentemente, quitando el límite de tiempo
        return reservaMapper.toResponse(reservaRepository.save(reserva));
    }

    @Override
    @Transactional
    public ReservaResponse cancel(Long id) {
        log.info("Cancelando reserva con ID: {}", id);
        Reserva reserva = reservaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));
        reserva.setEstadoReserva(EstadoReserva.CANCELADA);
        reserva.setFechaExpiracion(null); // Quitar expiración al cancelar
        return reservaMapper.toResponse(reservaRepository.save(reserva));
    }

    private void procesarReservaAsync(Long reservaId) {
        CompletableFuture.runAsync(() -> {
            try {
                log.info("HILO ASÍNCRONO [{}]: Iniciando validación bancaria y cobro electrónico para reserva ID: {}", Thread.currentThread().getName(), reservaId);
                // Simulación de procesamiento bancario asíncrono
                Thread.sleep(2000);
                
                Reserva res = reservaRepository.findById(reservaId).orElse(null);
                if (res != null && res.getEstadoReserva() == EstadoReserva.PENDIENTE) {
                    res.setEstadoReserva(EstadoReserva.CONFIRMADA);
                    res.setFechaExpiracion(null); // Consolidar permanentemente en hilo asíncrono
                    resreservaRepositorySave(res);
                    log.info("HILO ASÍNCRONO [{}]: Cobro procesado y reserva ID: {} confirmada exitosamente", Thread.currentThread().getName(), reservaId);
                    
                    // Simulación de envío de correo de confirmación
                    Thread.sleep(1000);
                    log.info("HILO ASÍNCRONO [{}]: Correo electrónico de confirmación enviado al pasajero: {}", Thread.currentThread().getName(), res.getPasajero().getEmail());
                }
            } catch (InterruptedException e) {
                log.error("HILO ASÍNCRONO: Error en procesamiento asíncrono", e);
                Thread.currentThread().interrupt();
            }
        }, taskExecutor);
    }

    // Método helper sincronizado o transaccional dedicado
    private void resreservaRepositorySave(Reserva res) {
        reservaRepository.save(res);
    }

    private String generateUniqueBookingCode() {
        String code;
        do {
            code = "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (reservaRepository.existsByCodigoReserva(code));
        return code;
    }
}
