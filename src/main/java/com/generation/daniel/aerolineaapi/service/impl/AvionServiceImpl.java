package com.generation.daniel.aerolineaapi.service.impl;

import com.generation.daniel.aerolineaapi.dto.request.AvionRequest;
import com.generation.daniel.aerolineaapi.dto.response.AvionResponse;
import com.generation.daniel.aerolineaapi.dto.response.AsientoResponse;
import com.generation.daniel.aerolineaapi.entity.Asiento;
import com.generation.daniel.aerolineaapi.entity.Avion;
import com.generation.daniel.aerolineaapi.entity.TipoAvion;
import com.generation.daniel.aerolineaapi.enums.ClaseVuelo;
import com.generation.daniel.aerolineaapi.enums.EstadoReserva;
import com.generation.daniel.aerolineaapi.exception.BadRequestException;
import com.generation.daniel.aerolineaapi.exception.ConflictException;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.AvionMapper;
import com.generation.daniel.aerolineaapi.mapper.AsientoMapper;
import com.generation.daniel.aerolineaapi.repository.AsientoRepository;
import com.generation.daniel.aerolineaapi.repository.AvionRepository;
import com.generation.daniel.aerolineaapi.repository.ReservaRepository;
import com.generation.daniel.aerolineaapi.repository.TipoAvionRepository;
import com.generation.daniel.aerolineaapi.service.AvionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvionServiceImpl implements AvionService {

    private static final Logger log = LoggerFactory.getLogger(AvionServiceImpl.class);

    private final AvionRepository avionRepository;
    private final TipoAvionRepository tipoAvionRepository;
    private final AsientoRepository asientoRepository;
    private final ReservaRepository reservaRepository;
    private final AvionMapper avionMapper;
    private final AsientoMapper asientoMapper;

    @Autowired
    public AvionServiceImpl(
        AvionRepository avionRepository,
        TipoAvionRepository tipoAvionRepository,
        AsientoRepository asientoRepository,
        ReservaRepository reservaRepository,
        AvionMapper avionMapper,
        AsientoMapper asientoMapper
    ) {
        this.avionRepository = avionRepository;
        this.tipoAvionRepository = tipoAvionRepository;
        this.asientoRepository = asientoRepository;
        this.reservaRepository = reservaRepository;
        this.avionMapper = avionMapper;
        this.asientoMapper = asientoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvionResponse> findAll() {
        log.info("Listando todos los aviones");
        return avionRepository.findAll().stream()
            .map(avionMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AvionResponse findById(Long id) {
        log.info("Buscando avión con ID: {}", id);
        return avionRepository.findById(id)
            .map(avionMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Avión no encontrado con ID: " + id));
    }

    @Override
    @Transactional
    public AvionResponse save(AvionRequest request) {
        log.info("Registrando nuevo avión con matrícula: {}", request.matricula());

        if (avionRepository.existsByMatricula(request.matricula())) {
            throw new ConflictException("Ya existe un avión registrado con la matrícula: " + request.matricula());
        }

        TipoAvion tipoAvion = tipoAvionRepository.findById(request.tipoAvionId())
            .orElseThrow(() -> new ResourceNotFoundException("Tipo de avión no encontrado con ID: " + request.tipoAvionId()));

        Avion avion = avionMapper.toEntity(request, tipoAvion);
        
        // Autogeneración inteligente de asientos según la capacidad
        generarAsientos(avion, tipoAvion.getCapacidad());

        Avion guardado = avionRepository.save(avion);
        log.info("Avión guardado exitosamente con ID: {} y {} asientos generados", guardado.getId(), guardado.getAsientos().size());
        
        return avionMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public AvionResponse update(Long id, AvionRequest request) {
        log.info("Actualizando avión con ID: {}", id);
        Avion avion = avionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Avión no encontrado con ID: " + id));

        // Verificar unicidad de matrícula si cambia
        if (!avion.getMatricula().equals(request.matricula()) && avionRepository.existsByMatricula(request.matricula())) {
            throw new ConflictException("Ya existe un avión registrado con la matrícula: " + request.matricula());
        }

        TipoAvion tipoAvion = tipoAvionRepository.findById(request.tipoAvionId())
            .orElseThrow(() -> new ResourceNotFoundException("Tipo de avión no encontrado con ID: " + request.tipoAvionId()));

        avion.setMatricula(request.matricula());
        avion.setEstado(request.estado());
        
        // Si el tipo de avión cambia, regeneramos los asientos
        if (!avion.getTipoAvion().getId().equals(tipoAvion.getId())) {
            avion.setTipoAvion(tipoAvion);
            avion.getAsientos().clear();
            generarAsientos(avion, tipoAvion.getCapacidad());
        }

        Avion actualizado = avionRepository.save(avion);
        return avionMapper.toResponse(actualizado);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminando avión con ID: {}", id);
        if (!avionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Avión no encontrado con ID: " + id);
        }
        avionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsientoResponse> findAsientosByAvionIdAndVueloId(Long id, Long vueloId) {
        log.info("Consultando asientos del avión ID: {} para el vuelo ID: {}", id, vueloId);
        if (!avionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Avión no encontrado con ID: " + id);
        }
        
        List<Asiento> asientos = asientoRepository.findByAvionId(id);
        List<EstadoReserva> estadosActivos = List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);
        LocalDateTime now = LocalDateTime.now();

        return asientos.stream()
            .map(asiento -> {
                boolean ocupado = reservaRepository.isAsientoOcupado(vueloId, asiento.getId(), estadosActivos, now);
                return asientoMapper.toResponse(asiento, !ocupado);
            })
            .collect(Collectors.toList());
    }

    private void generarAsientos(Avion avion, int capacidad) {
        int asientosGenerados = 0;
        int fila = 1;
        char[] letras = {'A', 'B', 'C', 'D', 'E', 'F'};

        while (asientosGenerados < capacidad) {
            for (char letra : letras) {
                if (asientosGenerados >= capacidad) {
                    break;
                }
                Asiento asiento = new Asiento();
                asiento.setNumeroAsiento(fila + String.valueOf(letra));
                asiento.setAvion(avion);

                // Clasificación inteligente de clases
                if (fila <= 2) {
                    asiento.setClase(ClaseVuelo.PRIMERA_CLASE);
                } else if (fila <= 5) {
                    asiento.setClase(ClaseVuelo.EJECUTIVA);
                } else {
                    asiento.setClase(ClaseVuelo.ECONOMICA);
                }

                avion.getAsientos().add(asiento);
                asientosGenerados++;
            }
            fila++;
        }
    }
}
