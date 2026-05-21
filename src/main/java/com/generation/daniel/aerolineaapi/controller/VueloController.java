package com.generation.daniel.aerolineaapi.controller;

import com.generation.daniel.aerolineaapi.dto.request.VueloRequest;
import com.generation.daniel.aerolineaapi.dto.response.ErrorResponse;
import com.generation.daniel.aerolineaapi.dto.response.VueloResponse;
import com.generation.daniel.aerolineaapi.service.VueloService;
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
@RequestMapping("/vuelos")
@Tag(name = "Vuelos", description = "Endpoints para la gestión comercial y técnica de vuelos")
public class VueloController {

    private final VueloService vueloService;

    @Autowired
    public VueloController(VueloService vueloService) {
        this.vueloService = vueloService;
    }

    @GetMapping
    @Operation(
        summary = "Listar todos los vuelos",
        description = "Retorna una lista completa de los vuelos registrados. Lectura libre sin autenticación.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Vuelos encontrados con éxito", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VueloResponse.class))))
        }
    )
    public ResponseEntity<List<VueloResponse>> listarVuelos() {
        List<VueloResponse> vuelos = vueloService.findAll();
        if (vuelos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(vuelos);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar vuelo por ID",
        description = "Retorna los detalles de un vuelo mediante su identificador numérico.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Vuelo encontrado", content = @Content(schema = @Schema(implementation = VueloResponse.class))),
            @ApiResponse(responseCode = "404", description = "Vuelo no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<VueloResponse> vueloPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vueloService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Programar nuevo vuelo",
        description = "Registra un nuevo vuelo en el sistema. Requiere roles: ADMIN, OPERADOR, GERENTE.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Vuelo creado con éxito", content = @Content(schema = @Schema(implementation = VueloResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<VueloResponse> addVuelo(@Valid @RequestBody VueloRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vueloService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Modificar vuelo existente",
        description = "Actualiza los atributos del vuelo identificado por ID. Requiere roles: ADMIN, OPERADOR, GERENTE.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Vuelo actualizado con éxito", content = @Content(schema = @Schema(implementation = VueloResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Vuelo no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<VueloResponse> updateVuelo(@PathVariable Long id, @Valid @RequestBody VueloRequest request) {
        return ResponseEntity.ok(vueloService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Eliminar vuelo",
        description = "Borra físicamente un vuelo del sistema por su ID. Requiere rol: ADMIN.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Vuelo eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "Vuelo no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    public ResponseEntity<Void> deleteVuelo(@PathVariable Long id) {
        vueloService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
