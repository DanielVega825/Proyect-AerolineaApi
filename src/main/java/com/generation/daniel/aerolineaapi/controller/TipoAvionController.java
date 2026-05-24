package com.generation.daniel.aerolineaapi.controller;

import com.generation.daniel.aerolineaapi.dto.request.TipoAvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.ErrorResponse;
import com.generation.daniel.aerolineaapi.dto.response.TipoAvionResponse;
import com.generation.daniel.aerolineaapi.service.TipoAvionService;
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
@RequestMapping("/tipos-aviones")
@Tag(name = "Tipos de Avión", description = "Endpoints para la gestión de catálogos y especificaciones de modelos de aeronaves")
public class TipoAvionController {

    private final TipoAvionService tipoAvionService;

    @Autowired
    public TipoAvionController(TipoAvionService tipoAvionService) {
        this.tipoAvionService = tipoAvionService;
    }

    @GetMapping
    @Operation(
        summary = "Listar todos los tipos de aviones",
        description = "Retorna el catálogo total de modelos de aviones registrados. Requiere autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Tipos de aviones listados con éxito", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TipoAvionResponse.class)))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<List<TipoAvionResponse>> listarTiposAviones() {
        List<TipoAvionResponse> tipos = tipoAvionService.findAll();
        if (tipos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(tipos);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar tipo de avión por ID",
        description = "Retorna las especificaciones de un modelo de avión por su ID único.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Tipo de avión encontrado", content = @Content(schema = @Schema(implementation = TipoAvionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Tipo de avión no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<TipoAvionResponse> tipoAvionPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tipoAvionService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Crear nuevo tipo de avión",
        description = "Registra una nueva plantilla de modelo y capacidad de aeronave. Requiere roles: ADMIN, OPERADOR, GERENTE.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Modelo de avión registrado con éxito", content = @Content(schema = @Schema(implementation = TipoAvionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<TipoAvionResponse> addTipoAvion(@Valid @RequestBody TipoAvionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipoAvionService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Modificar tipo de avión existente",
        description = "Actualiza los atributos de especificación de un modelo de avión. Requiere roles: ADMIN, OPERADOR, GERENTE.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Especificaciones actualizadas con éxito", content = @Content(schema = @Schema(implementation = TipoAvionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Tipo de avión no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<TipoAvionResponse> updateTipoAvion(@PathVariable Long id, @Valid @RequestBody TipoAvionRequest request) {
        return ResponseEntity.ok(tipoAvionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Eliminar tipo de avión",
        description = "Elimina físicamente un tipo de avión de la base de datos. Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Tipo de avión eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "Tipo de avión no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<Void> deleteTipoAvion(@PathVariable Long id) {
        tipoAvionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
