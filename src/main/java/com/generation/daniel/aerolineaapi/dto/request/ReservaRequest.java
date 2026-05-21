package com.generation.daniel.aerolineaapi.dto.request;

import com.generation.daniel.aerolineaapi.enums.ClaseVuelo;
import com.generation.daniel.aerolineaapi.enums.MetodoPago;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Solicitud para crear una reserva de vuelo")
public record ReservaRequest(
    @Schema(description = "Fecha programada de la reserva", example = "2026-08-15T14:30:00")
    @NotNull(message = "La fecha de reserva es obligatoria")
    LocalDateTime fechaReserva,

    @Schema(description = "Clase de cabina elegida", example = "ECONOMICA")
    @NotNull(message = "La clase de cabina es obligatoria")
    ClaseVuelo clase,

    @Schema(description = "ID del pasajero que viajará", example = "1")
    @NotNull(message = "El pasajeroId es obligatorio")
    Long pasajeroId,

    @Schema(description = "ID del vuelo a reservar", example = "1")
    @NotNull(message = "El vueloId es obligatorio")
    Long vueloId,

    @Schema(description = "ID del asiento a reservar", example = "1")
    @NotNull(message = "El asientoId es obligatorio")
    Long asientoId,

    @Schema(description = "Precio pagado por la reserva", example = "450.00")
    @NotNull(message = "El precio pagado es obligatorio")
    @Positive(message = "El precio debe ser un valor positivo")
    BigDecimal precioPagado,

    @Schema(description = "Método de pago utilizado", example = "TARJETA_CREDITO")
    @NotNull(message = "El método de pago es obligatorio")
    MetodoPago metodoPago,

    @Schema(description = "Observaciones o peticiones especiales", example = "Asiento de pasillo si es posible, comida vegetariana.")
    @Size(max = 500, message = "Las observaciones no pueden exceder los 500 caracteres")
    String observaciones
) {}
