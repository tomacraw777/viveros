package com.proyecto.viveros.model;

import jakarta.persistence.*;

@Entity
@Table(name = "recompensas")
public class RecompensaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String descripcion;

    // Puede ser: CUPON, REGALO, PRODUCTO
    private String tipo;

    private int puntosRequeridos;

    // Opcional: solo para cupones
    private Double descuento; // % o cantidad en moneda

    private boolean activo = true;

    private String imagenUrl; // Imagen del producto o cupón

    // Getters y setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTipo() { return tipo; }

    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getPuntosRequeridos() { return puntosRequeridos; }

    public void setPuntosRequeridos(int puntosRequeridos) { this.puntosRequeridos = puntosRequeridos; }

    public Double getDescuento() { return descuento; }

    public void setDescuento(Double descuento) { this.descuento = descuento; }

    public boolean isActivo() { return activo; }

    public void setActivo(boolean activo) { this.activo = activo; }

    public String getImagenUrl() { return imagenUrl; }

    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}
