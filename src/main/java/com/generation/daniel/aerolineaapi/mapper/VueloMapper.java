package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.request.VueloRequest;
import com.generation.daniel.aerolineaapi.dto.response.VueloResponse;
import com.generation.daniel.aerolineaapi.entity.Vuelo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class VueloMapper {

    private final AvionMapper avionMapper;

    @Autowired
    public VueloMapper(AvionMapper avionMapper) {
        this.avionMapper = avionMapper;
    }

    public Vuelo toEntity(VueloRequest request) {
        if (request == null) {
            return null;
        }
        Vuelo vuelo = new Vuelo();
        vuelo.setOrigen(request.origen());
        vuelo.setDestino(request.destino());
        vuelo.setFechaHora(request.fechaHora());
        vuelo.setEstado(request.estado());
        return vuelo;
    }

    public VueloResponse toResponse(Vuelo entity) {
        if (entity == null) {
            return null;
        }
        return new VueloResponse(
            entity.getId(),
            entity.getOrigen(),
            entity.getDestino(),
            entity.getFechaHora(),
            entity.getEstado(),
            avionMapper.toResponse(entity.getAvion())
        );
    }

    public void updateEntity(VueloRequest request, Vuelo entity) {
        if (request == null || entity == null) {
            return;
        }
        entity.setOrigen(request.origen());
        entity.setDestino(request.destino());
        entity.setFechaHora(request.fechaHora());
        entity.setEstado(request.estado());
    }
}
