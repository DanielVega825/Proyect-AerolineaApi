package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.ClienteRequest;
import com.generation.daniel.aerolineaapi.dto.response.ClienteResponse;

import java.util.List;

public interface ClienteService {
    List<ClienteResponse> findAll();
    ClienteResponse findById(Long id);
    ClienteResponse save(ClienteRequest request);
    ClienteResponse update(Long id, ClienteRequest request);
    void delete(Long id);
}
