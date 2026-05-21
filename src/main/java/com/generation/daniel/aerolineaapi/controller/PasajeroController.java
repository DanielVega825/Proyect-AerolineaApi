package com.generation.daniel.aerolineaapi.controller;

import com.generation.daniel.aerolineaapi.dto.request.PasajeroRequest;
import com.generation.daniel.aerolineaapi.dto.response.ErrorResponse;
import com.generation.daniel.aerolineaapi.dto.response.PasajeroResponse;
import com.generation.daniel.aerolineaapi.service.PasajeroService;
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
@RequestMapping("/pasajeros")
@Tag(name = "Pasajeros", description = "Endpoints para la gestión de pasajeros vinculados a clientes titulares")
public class PasajeroController {

    private final PasajeroService pasajeroService;

    @Autowired
    public PasajeroController(PasajeroService pasajeroService) {
        this.pasajeroService = pasajeroService;
    }

    @GetMapping
    @Operation(
        summary = "Listar todos los pasajeros",
        description = "Retorna una lista completa de los pasajeros registrados en el sistema. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Pasajeros listados con éxito", content = @Content(array = @ArraySchema(schema = @Schema(implementation = PasajeroResponse.class)))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<List<PasajeroResponse>> listarPasajeros() {
        List<PasajeroResponse> pasajeros = pasajeroService.findAll();
        if (pasajeros.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(pasajeros);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar pasajero por ID",
        description = "Retorna los detalles de un pasajero a partir de su ID. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Pasajero encontrado", content = @Content(schema = @Schema(implementation = PasajeroResponse.class))),
            @ApiResponse(responseCode = "404", description = "Pasajero no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<PasajeroResponse> pasajeroPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pasajeroService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Registrar nuevo pasajero",
        description = "Crea y asocia un pasajero a un cliente titular. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Pasajero registrado con éxito", content = @Content(schema = @Schema(implementation = PasajeroResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Documento de identidad ya registrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<PasajeroResponse> addPasajero(@Valid @RequestBody PasajeroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pasajeroService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Actualizar datos de pasajero",
        description = "Modifica los atributos del pasajero especificado por ID. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Pasajero actualizado con éxito", content = @Content(schema = @Schema(implementation = PasajeroResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Pasajero no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<PasajeroResponse> updatePasajero(@PathVariable Long id, @Valid @RequestBody PasajeroRequest request) {
        return ResponseEntity.ok(pasajeroService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Eliminar pasajero",
        description = "Borra un pasajero de la base de datos por su ID. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Pasajero eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "Pasajero no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<Void> deletePasajero(@PathVariable Long id) {
        pasajeroService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(
        summary = "Listar pasajeros por ID de cliente titular",
        description = "Retorna todos los pasajeros asociados al cliente titular especificado. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Pasajeros encontrados", content = @Content(array = @ArraySchema(schema = @Schema(implementation = PasajeroResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<List<PasajeroResponse>> listarPasajerosPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(pasajeroService.findByClienteId(clienteId));
    }
}
