package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.VueloRequest;
import com.generation.daniel.aerolineaapi.dto.response.VueloResponse;
import com.generation.daniel.aerolineaapi.entity.Vuelo;
import com.generation.daniel.aerolineaapi.enums.EstadoVuelo;
import com.generation.daniel.aerolineaapi.exception.ResourceNotFoundException;
import com.generation.daniel.aerolineaapi.mapper.VueloMapper;
import com.generation.daniel.aerolineaapi.mapper.AvionMapper;
import com.generation.daniel.aerolineaapi.mapper.TipoAvionMapper;
import com.generation.daniel.aerolineaapi.repository.VueloRepository;
import com.generation.daniel.aerolineaapi.service.impl.VueloServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VueloServiceTest {

    @Mock
    private VueloRepository vueloRepository;

    @Spy
    private VueloMapper vueloMapper = new VueloMapper(new AvionMapper(new TipoAvionMapper()));

    @InjectMocks
    private VueloServiceImpl vueloService;

    private Vuelo vuelo;
    private VueloRequest vueloRequest;
    private LocalDateTime flightTime;

    @BeforeEach
    void setUp() {
        flightTime = LocalDateTime.now().plusDays(5);
        
        vuelo = new Vuelo();
        vuelo.setId(1L);
        vuelo.setOrigen("Bogotá (BOG)");
        vuelo.setDestino("Miami (MIA)");
        vuelo.setFechaHora(flightTime);
        vuelo.setEstado(EstadoVuelo.PROGRAMADO);

        vueloRequest = new VueloRequest(
            "Bogotá (BOG)",
            "Miami (MIA)",
            flightTime,
            EstadoVuelo.PROGRAMADO,
            1L
        );
    }

    @Test
    void findAll_ShouldReturnListofVuelos() {
        // Given
        when(vueloRepository.findAll()).thenReturn(Arrays.asList(vuelo));

        // When
        List<VueloResponse> result = vueloService.findAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Bogotá (BOG)", result.get(0).origen());
        assertEquals("Miami (MIA)", result.get(0).destino());
        verify(vueloRepository, times(1)).findAll();
    }

    @Test
    void findById_WhenVueloExists_ShouldReturnVuelo() {
        // Given
        when(vueloRepository.findById(1L)).thenReturn(Optional.of(vuelo));

        // When
        VueloResponse result = vueloService.findById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Bogotá (BOG)", result.origen());
        verify(vueloRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenVueloDoesNotExist_ShouldThrowResourceNotFoundException() {
        // Given
        when(vueloRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> vueloService.findById(99L));
        verify(vueloRepository, times(1)).findById(99L);
    }

    @Test
    void save_ShouldSaveAndReturnVuelo() {
        // Given
        when(vueloRepository.save(any(Vuelo.class))).thenReturn(vuelo);

        // When
        VueloResponse result = vueloService.save(vueloRequest);

        // Then
        assertNotNull(result);
        assertEquals("Bogotá (BOG)", result.origen());
        assertEquals(EstadoVuelo.PROGRAMADO, result.estado());
        verify(vueloRepository, times(1)).save(any(Vuelo.class));
    }

    @Test
    void update_WhenVueloExists_ShouldUpdateAndReturnVuelo() {
        // Given
        when(vueloRepository.findById(1L)).thenReturn(Optional.of(vuelo));
        when(vueloRepository.save(any(Vuelo.class))).thenReturn(vuelo);

        VueloRequest updateRequest = new VueloRequest(
            "Bogotá (BOG)",
            "Madrid (MAD)",
            flightTime,
            EstadoVuelo.EN_VUELO,
            1L
        );

        // When
        VueloResponse result = vueloService.update(1L, updateRequest);

        // Then
        assertNotNull(result);
        assertEquals("Madrid (MAD)", result.destino());
        assertEquals(EstadoVuelo.EN_VUELO, result.estado());
        verify(vueloRepository, times(1)).findById(1L);
        verify(vueloRepository, times(1)).save(any(Vuelo.class));
    }

    @Test
    void delete_WhenVueloExists_ShouldDeleteVuelo() {
        // Given
        when(vueloRepository.existsById(1L)).thenReturn(true);

        // When
        assertDoesNotThrow(() -> vueloService.delete(1L));

        // Then
        verify(vueloRepository, times(1)).existsById(1L);
        verify(vueloRepository, times(1)).deleteById(1L);
    }

    @Test
    void delete_WhenVueloDoesNotExist_ShouldThrowResourceNotFoundException() {
        // Given
        when(vueloRepository.existsById(99L)).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> vueloService.delete(99L));
        verify(vueloRepository, times(1)).existsById(99L);
        verify(vueloRepository, never()).deleteById(anyLong());
    }
}
