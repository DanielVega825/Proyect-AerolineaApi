package com.generation.daniel.aerolineaapi.dto.response;

import com.generation.daniel.aerolineaapi.enums.ClaseVuelo;
import com.generation.daniel.aerolineaapi.enums.EstadoReserva;
import com.generation.daniel.aerolineaapi.enums.MetodoPago;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Datos detallados de una reserva de vuelo")
public record ReservaResponse(
    @Schema(description = "ID único de la reserva", example = "1")
    Long id,

    @Schema(description = "Fecha programada de la reserva", example = "2026-08-15T14:30:00")
    LocalDateTime fechaReserva,

    @Schema(description = "Clase de cabina reservada", example = "ECONOMICA")
    ClaseVuelo clase,

    @Schema(description = "Detalle del pasajero asociado")
    PasajeroResponse pasajero,

    @Schema(description = "Detalle del vuelo asociado")
    VueloResponse vuelo,

    @Schema(description = "Fecha de creación del registro", example = "2026-05-20T21:22:21")
    LocalDateTime fechaCreacion,

    @Schema(description = "Estado actual de la reserva", example = "CONFIRMADA")
    EstadoReserva estadoReserva,

    @Schema(description = "Código alfanumérico único de confirmación", example = "RES-A7B8C9")
    String codigoReserva,

    @Schema(description = "Precio final pagado", example = "450.00")
    BigDecimal precioPagado,

    @Schema(description = "Método de pago utilizado", example = "TARJETA_CREDITO")
    MetodoPago metodoPago,

    @Schema(description = "Observaciones de la reserva", example = "Asiento de pasillo.")
    String observaciones,

    @Schema(description = "ID del asiento asignado", example = "1")
    Long asientoId,

    @Schema(description = "Número del asiento asignado", example = "12C")
    String numeroAsiento,

    @Schema(description = "Fecha y hora límite para confirmar la reserva", example = "2026-05-20T21:32:21")
    LocalDateTime fechaExpiracion
) {}
