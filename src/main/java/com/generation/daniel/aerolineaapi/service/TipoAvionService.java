package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.TipoAvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.TipoAvionResponse;

import java.util.List;

public interface TipoAvionService {
    List<TipoAvionResponse> findAll();
    TipoAvionResponse findById(Long id);
    TipoAvionResponse save(TipoAvionRequest request);
    TipoAvionResponse update(Long id, TipoAvionRequest request);
    void delete(Long id);
}
