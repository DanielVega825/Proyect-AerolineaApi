package com.generation.daniel.aerolineaapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tipos_aviones")
public class TipoAvion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String modelo;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false)
    private String fabricante;

    // Constructors
    public TipoAvion() {
    }

    public TipoAvion(Long id, String modelo, Integer capacidad, String fabricante) {
        this.id = id;
        this.modelo = modelo;
        this.capacidad = capacidad;
        this.fabricante = fabricante;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }
}
