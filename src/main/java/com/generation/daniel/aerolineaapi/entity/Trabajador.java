package com.generation.daniel.aerolineaapi.entity;

import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import com.generation.daniel.aerolineaapi.enums.RolTrabajador;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "trabajadores")
@PrimaryKeyJoinColumn(name = "usuario_id")
public class Trabajador extends Usuario {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolTrabajador rol;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salario;

    @Column(name = "fecha_contratacion", nullable = false)
    private LocalDate fechaContratacion;

    @Column(nullable = false)
    private String area;

    @Column(nullable = false)
    private String turno;

    @Column(name = "codigo_empleado", nullable = false, unique = true)
    private String codigoEmpleado;

    // Constructor vacío para JPA
    public Trabajador() {
        super();
    }

    public Trabajador(Long id, String nombre, String apellido, String cedula, String email, String telefono,
                      EstadoUsuario estado, String username, String password, RolTrabajador rol,
                      BigDecimal salario, LocalDate fechaContratacion, String area, String turno,
                      String codigoEmpleado) {
        super(id, nombre, apellido, cedula, email, telefono, estado, username, password);
        this.rol = rol;
        this.salario = salario;
        this.fechaContratacion = fechaContratacion;
        this.area = area;
        this.turno = turno;
        this.codigoEmpleado = codigoEmpleado;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Mapear el rol del trabajador con el prefijo ROLE_ requerido por Spring Security
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    // Getters and Setters
    public RolTrabajador getRol() {
        return rol;
    }

    public void setRol(RolTrabajador rol) {
        this.rol = rol;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public LocalDate getFechaContratacion() {
        return fechaContratacion;
    }

    public void setFechaContratacion(LocalDate fechaContratacion) {
        this.fechaContratacion = fechaContratacion;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    public void setCodigoEmpleado(String codigoEmpleado) {
        this.codigoEmpleado = codigoEmpleado;
    }
}
