package com.generation.daniel.aerolineaapi.controller;

import com.generation.daniel.aerolineaapi.dto.request.ReservaRequest;
import com.generation.daniel.aerolineaapi.dto.response.ErrorResponse;
import com.generation.daniel.aerolineaapi.dto.response.ReservaResponse;
import com.generation.daniel.aerolineaapi.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservas")
@Tag(name = "Reservas", description = "Endpoints para crear, consultar y administrar reservas de vuelos")
public class ReservaController {

    private final ReservaService reservaService;

    @Autowired
    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    @Operation(
        summary = "Listar todas las reservas",
        description = "Retorna el listado global de reservas del sistema. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Reservas listadas con éxito", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservaResponse.class)))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<List<ReservaResponse>> listarReservas() {
        List<ReservaResponse> reservas = reservaService.findAll();
        if (reservas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar reserva por ID",
        description = "Retorna los detalles de una reserva mediante su ID único. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Reserva encontrada", content = @Content(schema = @Schema(implementation = ReservaResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reserva no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<ReservaResponse> reservaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Registrar nueva reserva (con procesamiento asíncrono)",
        description = "Crea una nueva reserva en estado PENDIENTE, desencadenando un procesamiento bancario asíncrono concurrente en segundo plano. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Reserva registrada con éxito", content = @Content(schema = @Schema(implementation = ReservaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o vuelo inactivo", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Pasajero o Vuelo no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<ReservaResponse> addReserva(@Valid @RequestBody ReservaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Modificar reserva existente",
        description = "Actualiza los atributos de una reserva por su ID. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Reserva modificada con éxito", content = @Content(schema = @Schema(implementation = ReservaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reserva no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<ReservaResponse> updateReserva(@PathVariable Long id, @Valid @RequestBody ReservaRequest request) {
        return ResponseEntity.ok(reservaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Eliminar reserva",
        description = "Borra físicamente una reserva por su ID. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Reserva eliminada con éxito"),
            @ApiResponse(responseCode = "404", description = "Reserva no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<Void> deleteReserva(@PathVariable Long id) {
        reservaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/confirm")
    @Operation(
        summary = "Confirmar reserva manualmente",
        description = "Cambia el estado de una reserva a CONFIRMADA. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Reserva confirmada con éxito", content = @Content(schema = @Schema(implementation = ReservaResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reserva no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<ReservaResponse> confirmarReserva(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.confirm(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(
        summary = "Cancelar reserva",
        description = "Cambia el estado de una reserva a CANCELADA. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Reserva cancelada con éxito", content = @Content(schema = @Schema(implementation = ReservaResponse.class))),
            @ApiResponse(responseCode = "404", description = "Reserva no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<ReservaResponse> cancelarReserva(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.cancel(id));
    }
}
