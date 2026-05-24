package com.generation.daniel.aerolineaapi.controller;

import com.generation.daniel.aerolineaapi.dto.request.AvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.AsientoResponse;
import com.generation.daniel.aerolineaapi.dto.response.ErrorResponse;
import com.generation.daniel.aerolineaapi.dto.response.AvionResponse;
import com.generation.daniel.aerolineaapi.service.AvionService;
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
@RequestMapping("/aviones")
@Tag(name = "Aviones", description = "Endpoints para la administración física y técnica de aeronaves y sus mapas de asientos")
public class AvionController {

    private final AvionService avionService;

    @Autowired
    public AvionController(AvionService avionService) {
        this.avionService = avionService;
    }

    @GetMapping
    @Operation(
        summary = "Listar todos los aviones",
        description = "Retorna el inventario total de aeronaves registradas. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Aviones listados con éxito", content = @Content(array = @ArraySchema(schema = @Schema(implementation = AvionResponse.class)))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<List<AvionResponse>> listarAviones() {
        List<AvionResponse> aviones = avionService.findAll();
        if (aviones.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(aviones);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar avión por ID",
        description = "Retorna los detalles técnicos de una aeronave mediante su ID único.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Avión encontrado", content = @Content(schema = @Schema(implementation = AvionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Avión no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<AvionResponse> avionPorId(@PathVariable Long id) {
        return ResponseEntity.ok(avionService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Registrar nuevo avión",
        description = "Crea un avión físico en la base de datos y genera automáticamente todos sus asientos según la capacidad del modelo de avión asignado. Requiere roles: ADMIN, OPERADOR, GERENTE.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Avión registrado y asientos autogenerados con éxito", content = @Content(schema = @Schema(implementation = AvionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La matrícula ya existe", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<AvionResponse> addAvion(@Valid @RequestBody AvionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avionService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Modificar avión existente",
        description = "Actualiza los atributos de una aeronave por su ID. Si se cambia el tipo de avión, se regeneran los asientos. Requiere roles: ADMIN, OPERADOR, GERENTE.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Avión actualizado con éxito", content = @Content(schema = @Schema(implementation = AvionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Avión no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<AvionResponse> updateAvion(@PathVariable Long id, @Valid @RequestBody AvionRequest request) {
        return ResponseEntity.ok(avionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Eliminar avión",
        description = "Borra físicamente una aeronave y todos sus asientos asociados del sistema. Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Avión eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "Avión no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<Void> deleteAvion(@PathVariable Long id) {
        avionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/asientos")
    @Operation(
        summary = "Consultar mapa de asientos y disponibilidad para un vuelo",
        description = "Retorna el listado completo de asientos de un avión indicando cuáles están ocupados y cuáles libres para un vuelo específico.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Mapa de asientos cargado con éxito", content = @Content(array = @ArraySchema(schema = @Schema(implementation = AsientoResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Avión no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<List<AsientoResponse>> listarAsientosPorVuelo(
            @PathVariable Long id,
            @RequestParam Long vueloId
    ) {
        return ResponseEntity.ok(avionService.findAsientosByAvionIdAndVueloId(id, vueloId));
    }
}
