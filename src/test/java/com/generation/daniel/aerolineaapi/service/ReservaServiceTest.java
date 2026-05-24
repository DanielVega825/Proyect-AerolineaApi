package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.ReservaRequest;
import com.generation.daniel.aerolineaapi.dto.response.ReservaResponse;
import com.generation.daniel.aerolineaapi.entity.*;
import com.generation.daniel.aerolineaapi.enums.*;
import com.generation.daniel.aerolineaapi.exception.BadRequestException;
import com.generation.daniel.aerolineaapi.exception.ConflictException;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.*;
import com.generation.daniel.aerolineaapi.repository.*;
import com.generation.daniel.aerolineaapi.scheduler.ReservaScheduler;
import com.generation.daniel.aerolineaapi.service.impl.ReservaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;
    @Mock
    private PasajeroRepository pasajeroRepository;
    @Mock
    private VueloRepository vueloRepository;
    @Mock
    private AsientoRepository asientoRepository;
    @Mock
    private Executor taskExecutor;

    private ReservaMapper reservaMapper;
    private ReservaServiceImpl reservaService;
    private ReservaScheduler reservaScheduler;

    private Pasajero pasajero;
    private Vuelo vuelo;
    private Avion avion;
    private Asiento asiento;
    private ReservaRequest request;

    @BeforeEach
    void setUp() {
        PasajeroMapper pasajeroMapper = new PasajeroMapper();
        VueloMapper vueloMapper = new VueloMapper(new AvionMapper(new TipoAvionMapper()));
        reservaMapper = new ReservaMapper(pasajeroMapper, vueloMapper);

        reservaService = new ReservaServiceImpl(
            reservaRepository,
            pasajeroRepository,
            vueloRepository,
            asientoRepository,
            reservaMapper,
            taskExecutor
        );

        reservaScheduler = new ReservaScheduler(reservaRepository);

        // Mock objects setup
        pasajero = new Pasajero();
        pasajero.setId(1L);
        pasajero.setNombre("Daniel");
        pasajero.setEmail("daniel@example.com");

        avion = new Avion();
        avion.setId(1L);
        avion.setMatricula("HK-1234");

        vuelo = new Vuelo();
        vuelo.setId(1L);
        vuelo.setOrigen("Bogotá");
        vuelo.setDestino("Miami");
        vuelo.setEstado(EstadoVuelo.PROGRAMADO);
        vuelo.setAvion(avion);

        asiento = new Asiento();
        asiento.setId(1L);
        asiento.setNumeroAsiento("12A");
        asiento.setClase(ClaseVuelo.ECONOMICA);
        asiento.setAvion(avion);

        request = new ReservaRequest(
            LocalDateTime.now().plusDays(2),
            ClaseVuelo.ECONOMICA,
            1L,
            1L,
            1L,
            new BigDecimal("250.00"),
            MetodoPago.TARJETA_CREDITO,
            "Sin observaciones especiales"
        );
    }

    @Test
    void save_WhenSeatIsAvailable_ShouldCreatePendingReservationWithTimeout() {
        // Given
        when(pasajeroRepository.findById(1L)).thenReturn(Optional.of(pasajero));
        // Must use pessimistic write lock method findByIdWithLock to prevent overlaps
        when(vueloRepository.findByIdWithLock(1L)).thenReturn(Optional.of(vuelo));
        when(asientoRepository.findById(1L)).thenReturn(Optional.of(asiento));
        when(reservaRepository.isAsientoOcupado(eq(1L), eq(1L), anyList(), any(LocalDateTime.class))).thenReturn(false);

        Reserva mockSavedReserva = new Reserva();
        mockSavedReserva.setId(10L);
        mockSavedReserva.setFechaReserva(LocalDateTime.now());
        mockSavedReserva.setClase(ClaseVuelo.ECONOMICA);
        mockSavedReserva.setPasajero(pasajero);
        mockSavedReserva.setVuelo(vuelo);
        mockSavedReserva.setAsiento(asiento);
        mockSavedReserva.setEstadoReserva(EstadoReserva.PENDIENTE);
        mockSavedReserva.setCodigoReserva("RES-TEST1234");
        mockSavedReserva.setPrecioPagado(new BigDecimal("250.00"));
        mockSavedReserva.setMetodoPago(MetodoPago.TARJETA_CREDITO);
        mockSavedReserva.setFechaCreacion(LocalDateTime.now());
        mockSavedReserva.setFechaExpiracion(LocalDateTime.now().plusMinutes(10));

        when(reservaRepository.save(any(Reserva.class))).thenReturn(mockSavedReserva);

        // When
        ReservaResponse response = reservaService.save(request);

        // Then
        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals(EstadoReserva.PENDIENTE, response.estadoReserva());
        assertEquals("RES-TEST1234", response.codigoReserva());
        assertNotNull(response.fechaExpiracion());
        assertEquals(1L, response.asientoId());
        assertEquals("12A", response.numeroAsiento());

        verify(vueloRepository, times(1)).findByIdWithLock(1L);
        verify(asientoRepository, times(1)).findById(1L);
        verify(reservaRepository, times(1)).save(any(Reserva.class));
    }

    @Test
    void save_WhenSeatIsOccupied_ShouldThrowConflictException() {
        // Given
        when(pasajeroRepository.findById(1L)).thenReturn(Optional.of(pasajero));
        when(vueloRepository.findByIdWithLock(1L)).thenReturn(Optional.of(vuelo));
        when(asientoRepository.findById(1L)).thenReturn(Optional.of(asiento));
        // Mock seat as occupied
        when(reservaRepository.isAsientoOcupado(eq(1L), eq(1L), anyList(), any(LocalDateTime.class))).thenReturn(true);

        // When & Then
        assertThrows(ConflictException.class, () -> reservaService.save(request));
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    void save_WhenSeatBelongsToDifferentAirplane_ShouldThrowBadRequestException() {
        // Given
        Avion otherAvion = new Avion();
        otherAvion.setId(99L);
        otherAvion.setMatricula("HK-9999");

        Asiento incorrectSeat = new Asiento();
        incorrectSeat.setId(2L);
        incorrectSeat.setNumeroAsiento("1A");
        incorrectSeat.setAvion(otherAvion); // Different airplane!

        ReservaRequest incorrectRequest = new ReservaRequest(
            LocalDateTime.now().plusDays(2),
            ClaseVuelo.PRIMERA_CLASE,
            1L,
            1L,
            2L, // Seat 2
            new BigDecimal("500.00"),
            MetodoPago.TARJETA_CREDITO,
            null
        );

        when(pasajeroRepository.findById(1L)).thenReturn(Optional.of(pasajero));
        when(vueloRepository.findByIdWithLock(1L)).thenReturn(Optional.of(vuelo));
        when(asientoRepository.findById(2L)).thenReturn(Optional.of(incorrectSeat));

        // When & Then
        assertThrows(BadRequestException.class, () -> reservaService.save(incorrectRequest));
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    void confirm_ShouldSetStatusToConfirmedAndClearExpirationLimit() {
        // Given
        Reserva pendingReserva = new Reserva();
        pendingReserva.setId(10L);
        pendingReserva.setEstadoReserva(EstadoReserva.PENDIENTE);
        pendingReserva.setFechaExpiracion(LocalDateTime.now().plusMinutes(10));
        pendingReserva.setPasajero(pasajero);
        pendingReserva.setVuelo(vuelo);
        pendingReserva.setAsiento(asiento);

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(pendingReserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ReservaResponse response = reservaService.confirm(10L);

        // Then
        assertNotNull(response);
        assertEquals(EstadoReserva.CONFIRMADA, response.estadoReserva());
        assertNull(response.fechaExpiracion()); // Must be cleared upon confirmation

        verify(reservaRepository, times(1)).save(pendingReserva);
    }

    @Test
    void cancel_ShouldSetStatusToCancelledAndClearExpirationLimit() {
        // Given
        Reserva pendingReserva = new Reserva();
        pendingReserva.setId(10L);
        pendingReserva.setEstadoReserva(EstadoReserva.PENDIENTE);
        pendingReserva.setFechaExpiracion(LocalDateTime.now().plusMinutes(10));
        pendingReserva.setPasajero(pasajero);
        pendingReserva.setVuelo(vuelo);
        pendingReserva.setAsiento(asiento);

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(pendingReserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ReservaResponse response = reservaService.cancel(10L);

        // Then
        assertNotNull(response);
        assertEquals(EstadoReserva.CANCELADA, response.estadoReserva());
        assertNull(response.fechaExpiracion());

        verify(reservaRepository, times(1)).save(pendingReserva);
    }

    @Test
    void scheduler_ShouldCancelExpiredReservations() {
        // Given
        Reserva expiredReserva1 = new Reserva();
        expiredReserva1.setId(101L);
        expiredReserva1.setEstadoReserva(EstadoReserva.PENDIENTE);
        expiredReserva1.setFechaExpiracion(LocalDateTime.now().minusMinutes(1));
        expiredReserva1.setCodigoReserva("EXP-1");

        Reserva expiredReserva2 = new Reserva();
        expiredReserva2.setId(102L);
        expiredReserva2.setEstadoReserva(EstadoReserva.PENDIENTE);
        expiredReserva2.setFechaExpiracion(LocalDateTime.now().minusMinutes(5));
        expiredReserva2.setCodigoReserva("EXP-2");

        List<Reserva> expiredList = new ArrayList<>();
        expiredList.add(expiredReserva1);
        expiredList.add(expiredReserva2);

        when(reservaRepository.findByEstadoReservaAndFechaExpiracionBefore(eq(EstadoReserva.PENDIENTE), any(LocalDateTime.class)))
            .thenReturn(expiredList);

        // When
        reservaScheduler.liberarReservasExpiradas();

        // Then
        assertEquals(EstadoReserva.CANCELADA, expiredReserva1.getEstadoReserva());
        assertNull(expiredReserva1.getFechaExpiracion());
        assertEquals(EstadoReserva.CANCELADA, expiredReserva2.getEstadoReserva());
        assertNull(expiredReserva2.getFechaExpiracion());

        verify(reservaRepository, times(2)).save(any(Reserva.class));
    }
}
