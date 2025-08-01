package com.proyecto.viveros.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedidos")
public class PedidoModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ID del usuario que hizo el pedido
	@Column(name = "usuario_id", nullable = false)
	private Long usuarioId;

	private String direccion;

	// Tipo: "MANUAL" o "TIEMPO_REAL"
	@Column(name = "tipo_direccion")
	private String tipoDireccion;

	private Integer cantidad;

	@Column(name = "precio_total")
	private double precioTotal;

	@Column(name = "metodo_pago")
	private String metodoPago; // ej: TRANSFERENCIA, EFECTIVO, OTRO

	private String estado; // PENDIENTE, ENTREGADO, CANCELADO

	@Column(name = "fecha_entrega")
	private String fechaEntrega; // Formato: yyyy-MM-dd

	@Column(name = "hora_entrega")
	private String horaEntrega; // ej: 12:30 PM

	@Column(name = "cupon_aplicado")
	private String cuponAplicado;

	@Column(name = "evidencia_url")
	private String evidenciaUrl;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn = LocalDateTime.now();

	@Column(name = "visto_por_admin")
	private Boolean vistoPorAdmin = false;

	@Column(name = "confirmacion_asistencia")
	private Boolean confirmacionAsistencia = false;

	@Column(name = "recompensa_canjeada_id")
	private Long recompensaCanjeadaId;

	@Column(name = "cupon_usado")
	private Boolean cuponUsado = false;

	private Double descuento;

	@Column(name = "empleado_confirmo_id")
	private Long empleadoConfirmoId;

	@Column(name = "fecha_confirmacion_asistencia")
	private LocalDateTime fechaConfirmacionAsistencia;

	@Column(name = "empleado_asignado_id")
	private Long empleadoAsignadoId;

	@Column(name = "motivo_entrega")
	private String motivoEntrega;

	public String getMotivoEntrega() {
		return motivoEntrega;
	}

	public void setMotivoEntrega(String motivoEntrega) {
		this.motivoEntrega = motivoEntrega;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getTipoDireccion() {
		return tipoDireccion;
	}

	public void setTipoDireccion(String tipoDireccion) {
		this.tipoDireccion = tipoDireccion;
	}

	public Integer getCantidad() {
		return cantidad;
	}

	public void setCantidad(Integer cantidad) {
		this.cantidad = cantidad;
	}

	public double getPrecioTotal() {
		return precioTotal;
	}

	public void setPrecioTotal(double precioTotal) {
		this.precioTotal = precioTotal;
	}

	public String getMetodoPago() {
		return metodoPago;
	}

	public void setMetodoPago(String metodoPago) {
		this.metodoPago = metodoPago;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getFechaEntrega() {
		return fechaEntrega;
	}

	public void setFechaEntrega(String fechaEntrega) {
		this.fechaEntrega = fechaEntrega;
	}

	public String getHoraEntrega() {
		return horaEntrega;
	}

	public void setHoraEntrega(String horaEntrega) {
		this.horaEntrega = horaEntrega;
	}

	public String getCuponAplicado() {
		return cuponAplicado;
	}

	public void setCuponAplicado(String cuponAplicado) {
		this.cuponAplicado = cuponAplicado;
	}

	public String getEvidenciaUrl() {
		return evidenciaUrl;
	}

	public void setEvidenciaUrl(String evidenciaUrl) {
		this.evidenciaUrl = evidenciaUrl;
	}

	public LocalDateTime getCreadoEn() {
		return creadoEn;
	}

	public void setCreadoEn(LocalDateTime creadoEn) {
		this.creadoEn = creadoEn;
	}

	public Boolean getVistoPorAdmin() {
		return vistoPorAdmin;
	}

	public void setVistoPorAdmin(Boolean vistoPorAdmin) {
		this.vistoPorAdmin = vistoPorAdmin;
	}

	public Boolean getConfirmacionAsistencia() {
		return confirmacionAsistencia;
	}

	public void setConfirmacionAsistencia(Boolean confirmacionAsistencia) {
		this.confirmacionAsistencia = confirmacionAsistencia;
	}

	public Long getRecompensaCanjeadaId() {
		return recompensaCanjeadaId;
	}

	public void setRecompensaCanjeadaId(Long recompensaCanjeadaId) {
		this.recompensaCanjeadaId = recompensaCanjeadaId;
	}

	public Boolean getCuponUsado() {
		return cuponUsado;
	}

	public void setCuponUsado(Boolean cuponUsado) {
		this.cuponUsado = cuponUsado;
	}

	public Double getDescuento() {
		return descuento;
	}

	public void setDescuento(Double descuento) {
		this.descuento = descuento;
	}

	public Long getEmpleadoConfirmoId() {
		return empleadoConfirmoId;
	}

	public void setEmpleadoConfirmoId(Long empleadoConfirmoId) {
		this.empleadoConfirmoId = empleadoConfirmoId;
	}

	public LocalDateTime getFechaConfirmacionAsistencia() {
		return fechaConfirmacionAsistencia;
	}

	public void setFechaConfirmacionAsistencia(LocalDateTime fechaConfirmacionAsistencia) {
		this.fechaConfirmacionAsistencia = fechaConfirmacionAsistencia;
	}

	public Long getEmpleadoAsignadoId() {
		return empleadoAsignadoId;
	}

	public void setEmpleadoAsignadoId(Long empleadoAsignadoId) {
		this.empleadoAsignadoId = empleadoAsignadoId;
	}
}
