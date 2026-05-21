package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.request.PasajeroRequest;
import com.generation.daniel.aerolineaapi.dto.response.PasajeroResponse;
import com.generation.daniel.aerolineaapi.entity.Cliente;
import com.generation.daniel.aerolineaapi.entity.Pasajero;
import org.springframework.stereotype.Component;

@Component
public class PasajeroMapper {

    public Pasajero toEntity(PasajeroRequest request, Cliente cliente) {
        if (request == null) {
            return null;
        }
        Pasajero pasajero = new Pasajero();
        pasajero.setNombre(request.nombre());
        pasajero.setApellido(request.apellido());
        pasajero.setEmail(request.email());
        pasajero.setDocumento(request.documento());
        pasajero.setNumeroPasaporte(request.numeroPasaporte());
        pasajero.setFechaNacimiento(request.fechaNacimiento());
        pasajero.setNacionalidad(request.nacionalidad());
        pasajero.setContactoEmergencia(request.contactoEmergencia());
        pasajero.setTipoPasajero(request.tipoPasajero());
        pasajero.setCliente(cliente);
        return pasajero;
    }

    public PasajeroResponse toResponse(Pasajero entity) {
        if (entity == null) {
            return null;
        }
        return new PasajeroResponse(
            entity.getId(),
            entity.getNombre(),
            entity.getApellido(),
            entity.getEmail(),
            entity.getDocumento(),
            entity.getNumeroPasaporte(),
            entity.getFechaNacimiento(),
            entity.getNacionalidad(),
            entity.getContactoEmergencia(),
            entity.getTipoPasajero(),
            entity.getCliente() != null ? entity.getCliente().getId() : null
        );
    }

    public void updateEntity(PasajeroRequest request, Pasajero entity, Cliente cliente) {
        if (request == null || entity == null) {
            return;
        }
        entity.setNombre(request.nombre());
        entity.setApellido(request.apellido());
        entity.setEmail(request.email());
        entity.setDocumento(request.documento());
        entity.setNumeroPasaporte(request.numeroPasaporte());
        entity.setFechaNacimiento(request.fechaNacimiento());
        entity.setNacionalidad(request.nacionalidad());
        entity.setContactoEmergencia(request.contactoEmergencia());
        entity.setTipoPasajero(request.tipoPasajero());
        if (cliente != null) {
            entity.setCliente(cliente);
        }
    }
}
