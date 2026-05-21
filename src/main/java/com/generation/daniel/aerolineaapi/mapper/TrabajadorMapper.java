package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.request.TrabajadorRequest;
import com.generation.daniel.aerolineaapi.dto.response.TrabajadorResponse;
import com.generation.daniel.aerolineaapi.entity.Trabajador;
import org.springframework.stereotype.Component;

@Component
public class TrabajadorMapper {

    public Trabajador toEntity(TrabajadorRequest request) {
        if (request == null) {
            return null;
        }
        Trabajador trabajador = new Trabajador();
        trabajador.setNombre(request.nombre());
        trabajador.setApellido(request.apellido());
        trabajador.setCedula(request.cedula());
        trabajador.setEmail(request.email());
        trabajador.setTelefono(request.telefono());
        trabajador.setUsername(request.username());
        trabajador.setPassword(request.password());
        trabajador.setEstado(request.estado());
        trabajador.setRol(request.rol());
        trabajador.setSalario(request.salario());
        trabajador.setFechaContratacion(request.fechaContratacion());
        trabajador.setArea(request.area());
        trabajador.setTurno(request.turno());
        trabajador.setCodigoEmpleado(request.codigoEmpleado());
        return trabajador;
    }

    public TrabajadorResponse toResponse(Trabajador entity) {
        if (entity == null) {
            return null;
        }
        return new TrabajadorResponse(
            entity.getId(),
            entity.getNombre(),
            entity.getApellido(),
            entity.getCedula(),
            entity.getEmail(),
            entity.getTelefono(),
            entity.getEstado(),
            entity.getUsername(),
            entity.getRol(),
            entity.getSalario(),
            entity.getFechaContratacion(),
            entity.getArea(),
            entity.getTurno(),
            entity.getCodigoEmpleado(),
            entity.getFechaCreacion(),
            entity.getFechaActualizacion()
        );
    }

    public void updateEntity(TrabajadorRequest request, Trabajador entity) {
        if (request == null || entity == null) {
            return;
        }
        entity.setNombre(request.nombre());
        entity.setApellido(request.apellido());
        entity.setCedula(request.cedula());
        entity.setEmail(request.email());
        entity.setTelefono(request.telefono());
        entity.setUsername(request.username());
        entity.setEstado(request.estado());
        entity.setRol(request.rol());
        entity.setSalario(request.salario());
        entity.setFechaContratacion(request.fechaContratacion());
        entity.setArea(request.area());
        entity.setTurno(request.turno());
        entity.setCodigoEmpleado(request.codigoEmpleado());
        if (request.password() != null && !request.password().isBlank()) {
            entity.setPassword(request.password());
        }
    }
}
