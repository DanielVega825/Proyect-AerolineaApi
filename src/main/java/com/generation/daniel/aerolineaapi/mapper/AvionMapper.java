package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.request.AvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.AvionResponse;
import com.generation.daniel.aerolineaapi.entity.Avion;
import com.generation.daniel.aerolineaapi.entity.TipoAvion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AvionMapper {

    private final TipoAvionMapper tipoAvionMapper;

    @Autowired
    public AvionMapper(TipoAvionMapper tipoAvionMapper) {
        this.tipoAvionMapper = tipoAvionMapper;
    }

    public AvionResponse toResponse(Avion entity) {
        if (entity == null) {
            return null;
        }
        return new AvionResponse(
            entity.getId(),
            entity.getMatricula(),
            entity.getEstado(),
            tipoAvionMapper.toResponse(entity.getTipoAvion())
        );
    }

    public Avion toEntity(AvionRequest request, TipoAvion tipoAvion) {
        if (request == null) {
            return null;
        }
        Avion entity = new Avion();
        entity.setMatricula(request.matricula());
        entity.setEstado(request.estado());
        entity.setTipoAvion(tipoAvion);
        return entity;
    }
}
