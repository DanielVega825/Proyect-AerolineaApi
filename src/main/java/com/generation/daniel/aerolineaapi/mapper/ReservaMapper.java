package com.generation.daniel.aerolineaapi.mapper;

import com.generation.daniel.aerolineaapi.dto.request.ReservaRequest;
import com.generation.daniel.aerolineaapi.dto.response.ReservaResponse;
import com.generation.daniel.aerolineaapi.entity.Asiento;
import com.generation.daniel.aerolineaapi.entity.Pasajero;
import com.generation.daniel.aerolineaapi.entity.Reserva;
import com.generation.daniel.aerolineaapi.entity.Vuelo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReservaMapper {

    private final PasajeroMapper pasajeroMapper;
    private final VueloMapper vueloMapper;

    @Autowired
    public ReservaMapper(PasajeroMapper pasajeroMapper, VueloMapper vueloMapper) {
        this.pasajeroMapper = pasajeroMapper;
        this.vueloMapper = vueloMapper;
    }

    public Reserva toEntity(ReservaRequest request, Pasajero pasajero, Vuelo vuelo, Asiento asiento) {
        if (request == null) {
            return null;
        }
        Reserva reserva = new Reserva();
        reserva.setFechaReserva(request.fechaReserva());
        reserva.setClase(request.clase());
        reserva.setPasajero(pasajero);
        reserva.setVuelo(vuelo);
        reserva.setAsiento(asiento);
        reserva.setPrecioPagado(request.precioPagado());
        reserva.setMetodoPago(request.metodoPago());
        reserva.setObservaciones(request.observaciones());
        return reserva;
    }

    public ReservaResponse toResponse(Reserva entity) {
        if (entity == null) {
            return null;
        }
        return new ReservaResponse(
            entity.getId(),
            entity.getFechaReserva(),
            entity.getClase(),
            pasajeroMapper.toResponse(entity.getPasajero()),
            vueloMapper.toResponse(entity.getVuelo()),
            entity.getFechaCreacion(),
            entity.getEstadoReserva(),
            entity.getCodigoReserva(),
            entity.getPrecioPagado(),
            entity.getMetodoPago(),
            entity.getObservaciones(),
            entity.getAsiento() != null ? entity.getAsiento().getId() : null,
            entity.getAsiento() != null ? entity.getAsiento().getNumeroAsiento() : null,
            entity.getFechaExpiracion()
        );
    }
}
