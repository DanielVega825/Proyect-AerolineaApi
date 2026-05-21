package com.generation.daniel.aerolineaapi.entity;

import com.generation.daniel.aerolineaapi.enums.CategoriaCliente;
import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "clientes")
@PrimaryKeyJoinColumn(name = "usuario_id")
public class Cliente extends Usuario {

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false)
    private String nacionalidad;

    @Column(name = "millas_acumuladas", nullable = false)
    private Integer millasAcumuladas = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_cliente", nullable = false)
    private CategoriaCliente categoriaCliente = CategoriaCliente.BRONCE;

    @Column(nullable = false, unique = true)
    private String pasaporte;

    private String direccion;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pasajero> pasajeros = new ArrayList<>();

    // Constructor vacío para JPA
    public Cliente() {
        super();
    }

    public Cliente(Long id, String nombre, String apellido, String cedula, String email, String telefono,
                   EstadoUsuario estado, String username, String password, LocalDate fechaNacimiento,
                   String nacionalidad, Integer millasAcumuladas, CategoriaCliente categoriaCliente,
                   String pasaporte, String direccion) {
        super(id, nombre, apellido, cedula, email, telefono, estado, username, password);
        this.fechaNacimiento = fechaNacimiento;
        this.nacionalidad = nacionalidad;
        this.millasAcumuladas = millasAcumuladas;
        this.categoriaCliente = categoriaCliente;
        this.pasaporte = pasaporte;
        this.direccion = direccion;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"));
    }

    // Getters and Setters
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public Integer getMillasAcumuladas() {
        return millasAcumuladas;
    }

    public void setMillasAcumuladas(Integer millasAcumuladas) {
        this.millasAcumuladas = millasAcumuladas;
    }

    public CategoriaCliente getCategoriaCliente() {
        return categoriaCliente;
    }

    public void setCategoriaCliente(CategoriaCliente categoriaCliente) {
        this.categoriaCliente = categoriaCliente;
    }

    public String getPasaporte() {
        return pasaporte;
    }

    public void setPasaporte(String pasaporte) {
        this.pasaporte = pasaporte;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public List<Pasajero> getPasajeros() {
        return pasajeros;
    }

    public void setPasajeros(List<Pasajero> pasajeros) {
        this.pasajeros = pasajeros;
    }
}
