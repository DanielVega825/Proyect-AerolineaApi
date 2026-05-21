package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.VueloRequest;
import com.generation.daniel.aerolineaapi.dto.response.VueloResponse;

import java.util.List;

public interface VueloService {
    List<VueloResponse> findAll();
    VueloResponse findById(Long id);
    VueloResponse save(VueloRequest request);
    VueloResponse update(Long id, VueloRequest request);
    void delete(Long id);
}
