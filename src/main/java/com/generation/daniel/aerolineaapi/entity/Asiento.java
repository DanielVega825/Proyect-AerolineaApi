package com.generation.daniel.aerolineaapi.entity;

import com.generation.daniel.aerolineaapi.enums.ClaseVuelo;
import jakarta.persistence.*;

@Entity
@Table(name = "asientos")
public class Asiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_asiento", nullable = false)
    private String numeroAsiento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaseVuelo clase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avion_id", nullable = false)
    private Avion avion;

    // Constructors
    public Asiento() {
    }

    public Asiento(Long id, String numeroAsiento, ClaseVuelo clase, Avion avion) {
        this.id = id;
        this.numeroAsiento = numeroAsiento;
        this.clase = clase;
        this.avion = avion;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    public void setNumeroAsiento(String numeroAsiento) {
        this.numeroAsiento = numeroAsiento;
    }

    public ClaseVuelo getClase() {
        return clase;
    }

    public void setClase(ClaseVuelo clase) {
        this.clase = clase;
    }

    public Avion getAvion() {
        return avion;
    }

    public void setAvion(Avion avion) {
        this.avion = avion;
    }
}
