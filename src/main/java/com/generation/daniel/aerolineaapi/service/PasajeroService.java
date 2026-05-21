package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.PasajeroRequest;
import com.generation.daniel.aerolineaapi.dto.response.PasajeroResponse;

import java.util.List;

public interface PasajeroService {
    List<PasajeroResponse> findAll();
    PasajeroResponse findById(Long id);
    PasajeroResponse save(PasajeroRequest request);
    PasajeroResponse update(Long id, PasajeroRequest request);
    void delete(Long id);
    List<PasajeroResponse> findByClienteId(Long clienteId);
}
