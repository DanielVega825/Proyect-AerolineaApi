package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.ReservaRequest;
import com.generation.daniel.aerolineaapi.dto.response.ReservaResponse;

import java.util.List;

public interface ReservaService {
    List<ReservaResponse> findAll();
    ReservaResponse findById(Long id);
    ReservaResponse save(ReservaRequest request);
    ReservaResponse update(Long id, ReservaRequest request);
    void delete(Long id);
    ReservaResponse confirm(Long id);
    ReservaResponse cancel(Long id);
}
