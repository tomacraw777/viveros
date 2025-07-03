package com.proyecto.viveros.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedidos")
public class PedidoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long usuarioId; // Relación con el usuario que hace el pedido
    private String direccion;
    private String tipoDireccion; // MANUAL o TIEMPO_REAL
    private int cantidad;
    private double precioTotal;
    private String metodoPago; // TRANSFERENCIA, EFECTIVO, OTRO
    private String estado; // PENDIENTE, ENTREGADO, CANCELADO
    private String fechaEntrega; // ejemplo: "2025-06-25"
    private String horaEntrega;  // ejemplo: "12:30 PM"
    private String cupónAplicado; // opcional
    private String evidenciaUrl; // imagen de entrega (foto)
    private LocalDateTime creadoEn = LocalDateTime.now();

    // Getters y Setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }

    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getDireccion() { return direccion; }

    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTipoDireccion() { return tipoDireccion; }

    public void setTipoDireccion(String tipoDireccion) { this.tipoDireccion = tipoDireccion; }

    public int getCantidad() { return cantidad; }

    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioTotal() { return precioTotal; }

    public void setPrecioTotal(double precioTotal) { this.precioTotal = precioTotal; }

    public String getMetodoPago() { return metodoPago; }

    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public String getFechaEntrega() { return fechaEntrega; }

    public void setFechaEntrega(String fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public String getHoraEntrega() { return horaEntrega; }

    public void setHoraEntrega(String horaEntrega) { this.horaEntrega = horaEntrega; }

    public String getCupónAplicado() { return cupónAplicado; }

    public void setCupónAplicado(String cupónAplicado) { this.cupónAplicado = cupónAplicado; }

    public String getEvidenciaUrl() { return evidenciaUrl; }

    public void setEvidenciaUrl(String evidenciaUrl) { this.evidenciaUrl = evidenciaUrl; }

    public LocalDateTime getCreadoEn() { return creadoEn; }

    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
