package com.sena.gestionacademica.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "programas")
public class Programa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del programa es obligatorio")
    @Column(nullable = false, length = 150)
    private String nombre;

    @NotBlank(message = "El codigo del programa es obligatorio")
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @NotBlank(message = "El nivel del programa es obligatorio (Tecnico / Tecnologo)")
    @Column(nullable = false, length = 50)
    private String nivel;

    @NotNull(message = "La duracion en meses es obligatoria")
    @Min(value = 1, message = "La duracion debe ser mayor o igual a 1 mes")
    @Column(nullable = false)
    private Integer duracion;

    @NotBlank(message = "El estado es obligatorio (activo / inactivo)")
    @Column(nullable = false, length = 20)
    private String estado = "activo";

    public Programa() {
    }

    public Programa(String nombre, String codigo, String nivel, Integer duracion, String estado) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.nivel = nivel;
        this.duracion = duracion;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public Integer getDuracion() {
        return duracion;
    }

    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
