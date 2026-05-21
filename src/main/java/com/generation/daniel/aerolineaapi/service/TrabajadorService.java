package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.TrabajadorRequest;
import com.generation.daniel.aerolineaapi.dto.response.TrabajadorResponse;

import java.util.List;

public interface TrabajadorService {
    List<TrabajadorResponse> findAll();
    TrabajadorResponse findById(Long id);
    TrabajadorResponse save(TrabajadorRequest request);
    TrabajadorResponse update(Long id, TrabajadorRequest request);
    void delete(Long id);
}
