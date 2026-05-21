package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.request.TipoAvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.TipoAvionResponse;
import com.generation.daniel.aerolineaapi.entity.TipoAvion;
import org.springframework.stereotype.Component;

@Component
public class TipoAvionMapper {

    public TipoAvionResponse toResponse(TipoAvion entity) {
        if (entity == null) {
            return null;
        }
        return new TipoAvionResponse(
            entity.getId(),
            entity.getModelo(),
            entity.getCapacidad(),
            entity.getFabricante()
        );
    }

    public TipoAvion toEntity(TipoAvionRequest request) {
        if (request == null) {
            return null;
        }
        TipoAvion entity = new TipoAvion();
        entity.setModelo(request.modelo());
        entity.setCapacidad(request.capacidad());
        entity.setFabricante(request.fabricante());
        return entity;
    }
}
