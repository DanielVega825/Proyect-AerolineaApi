package com.generation.daniel.aerolineaapi.controller;

import com.generation.daniel.aerolineaapi.dto.request.TrabajadorRequest;
import com.generation.daniel.aerolineaapi.dto.response.ErrorResponse;
import com.generation.daniel.aerolineaapi.dto.response.TrabajadorResponse;
import com.generation.daniel.aerolineaapi.service.TrabajadorService;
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
@RequestMapping("/trabajadores")
@Tag(name = "Trabajadores", description = "Endpoints administrativos para la gestión del personal de la aerolínea")
public class TrabajadorController {

    private final TrabajadorService trabajadorService;

    @Autowired
    public TrabajadorController(TrabajadorService trabajadorService) {
        this.trabajadorService = trabajadorService;
    }

    @GetMapping
    @Operation(
        summary = "Listar todos los trabajadores",
        description = "Retorna el personal completo de la aerolínea comercial. Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Personal listado con éxito", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TrabajadorResponse.class)))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (falta rol ADMIN)", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<List<TrabajadorResponse>> listarTrabajadores() {
        List<TrabajadorResponse> trabajadores = trabajadorService.findAll();
        if (trabajadores.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(trabajadores);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar trabajador por ID",
        description = "Retorna los detalles contractuales y personales de un empleado. Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Trabajador encontrado", content = @Content(schema = @Schema(implementation = TrabajadorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trabajador no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<TrabajadorResponse> trabajadorPorId(@PathVariable Long id) {
        return ResponseEntity.ok(trabajadorService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Registrar nuevo trabajador",
        description = "Crea un nuevo miembro del personal de la aerolínea (pilotos, azafatas, etc.). Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Trabajador registrado con éxito", content = @Content(schema = @Schema(implementation = TrabajadorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto por campos duplicados (username/email/cédula/códigoEmpleado)", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<TrabajadorResponse> addTrabajador(@Valid @RequestBody TrabajadorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trabajadorService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Actualizar datos de trabajador",
        description = "Modifica los datos y asignación contractual de un empleado. Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Trabajador actualizado con éxito", content = @Content(schema = @Schema(implementation = TrabajadorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trabajador no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto por campos duplicados", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<TrabajadorResponse> updateTrabajador(@PathVariable Long id, @Valid @RequestBody TrabajadorRequest request) {
        return ResponseEntity.ok(trabajadorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Dar de baja a un trabajador",
        description = "Borra físicamente a un empleado de la base de datos por su ID. Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Trabajador eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "Trabajador no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<Void> deleteTrabajador(@PathVariable Long id) {
        trabajadorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
