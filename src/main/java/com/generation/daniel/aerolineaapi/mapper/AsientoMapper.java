package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.response.AsientoResponse;
import com.generation.daniel.aerolineaapi.entity.Asiento;
import org.springframework.stereotype.Component;

@Component
public class AsientoMapper {

    public AsientoResponse toResponse(Asiento entity) {
        if (entity == null) {
            return null;
        }
        return new AsientoResponse(
            entity.getId(),
            entity.getNumeroAsiento(),
            entity.getClase(),
            null
        );
    }

    public AsientoResponse toResponse(Asiento entity, Boolean disponible) {
        if (entity == null) {
            return null;
        }
        return new AsientoResponse(
            entity.getId(),
            entity.getNumeroAsiento(),
            entity.getClase(),
            disponible
        );
    }
}
