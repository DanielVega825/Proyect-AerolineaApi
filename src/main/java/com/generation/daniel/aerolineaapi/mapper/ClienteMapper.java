package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.request.ClienteRequest;
import com.generation.daniel.aerolineaapi.dto.request.RegisterRequest;
import com.generation.daniel.aerolineaapi.dto.response.ClienteResponse;
import com.generation.daniel.aerolineaapi.entity.Cliente;
import com.generation.daniel.aerolineaapi.enums.CategoriaCliente;
import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequest request) {
        if (request == null) {
            return null;
        }
        Cliente cliente = new Cliente();
        cliente.setNombre(request.nombre());
        cliente.setApellido(request.apellido());
        cliente.setCedula(request.cedula());
        cliente.setEmail(request.email());
        cliente.setTelefono(request.telefono());
        cliente.setUsername(request.username());
        cliente.setPassword(request.password());
        cliente.setEstado(request.estado());
        cliente.setFechaNacimiento(request.fechaNacimiento());
        cliente.setNacionalidad(request.nacionalidad());
        cliente.setPasaporte(request.pasaporte());
        cliente.setDireccion(request.direccion());
        cliente.setCategoriaCliente(request.categoriaCliente());
        return cliente;
    }

    public Cliente toEntity(RegisterRequest request) {
        if (request == null) {
            return null;
        }
        Cliente cliente = new Cliente();
        cliente.setNombre(request.nombre());
        cliente.setApellido(request.apellido());
        cliente.setCedula(request.cedula());
        cliente.setEmail(request.email());
        cliente.setTelefono(request.telefono());
        cliente.setUsername(request.username());
        cliente.setPassword(request.password());
        cliente.setEstado(EstadoUsuario.ACTIVO);
        cliente.setFechaNacimiento(request.fechaNacimiento());
        cliente.setNacionalidad(request.nacionalidad());
        cliente.setPasaporte(request.pasaporte());
        cliente.setDireccion(request.direccion());
        cliente.setCategoriaCliente(CategoriaCliente.BRONCE);
        cliente.setMillasAcumuladas(0);
        return cliente;
    }

    public ClienteResponse toResponse(Cliente entity) {
        if (entity == null) {
            return null;
        }
        return new ClienteResponse(
            entity.getId(),
            entity.getNombre(),
            entity.getApellido(),
            entity.getCedula(),
            entity.getEmail(),
            entity.getTelefono(),
            entity.getEstado(),
            entity.getUsername(),
            entity.getFechaNacimiento(),
            entity.getNacionalidad(),
            entity.getMillasAcumuladas(),
            entity.getCategoriaCliente(),
            entity.getPasaporte(),
            entity.getDireccion(),
            entity.getFechaCreacion(),
            entity.getFechaActualizacion()
        );
    }

    public void updateEntity(ClienteRequest request, Cliente entity) {
        if (request == null || entity == null) {
            return;
        }
        entity.setNombre(request.nombre());
        entity.setApellido(request.apellido());
        entity.setCedula(request.cedula());
        entity.setEmail(request.email());
        entity.setTelefono(request.telefono());
        entity.setUsername(request.username());
        entity.setEstado(request.estado());
        entity.setFechaNacimiento(request.fechaNacimiento());
        entity.setNacionalidad(request.nacionalidad());
        entity.setPasaporte(request.pasaporte());
        entity.setDireccion(request.direccion());
        entity.setCategoriaCliente(request.categoriaCliente());
        if (request.password() != null && !request.password().isBlank()) {
            entity.setPassword(request.password());
        }
    }
}
