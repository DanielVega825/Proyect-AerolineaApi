package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.AvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.AvionResponse;
import com.generation.daniel.aerolineaapi.dto.response.AsientoResponse;

import java.util.List;

public interface AvionService {
    List<AvionResponse> findAll();
    AvionResponse findById(Long id);
    AvionResponse save(AvionRequest request);
    AvionResponse update(Long id, AvionRequest request);
    void delete(Long id);
    List<AsientoResponse> findAsientosByAvionIdAndVueloId(Long id, Long vueloId);
}
