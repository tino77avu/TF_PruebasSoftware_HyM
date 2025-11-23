package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reserva")
public class Reserva {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReservaID")
    private Integer reservaID;
    
    @Column(name = "ClienteID")
    private Integer clienteID;
    
    @Column(name = "UsuarioID", nullable = false)
    private Integer usuarioID;
    
    @Column(name = "Estado", length = 20)
    private String estado;
    
    @Column(name = "FechaEntrega")
    private LocalDateTime fechaEntrega;
    
    @Column(name = "HoraEntrega")
    private java.time.LocalTime horaEntrega;
    
    @Column(name = "FechaRecojo")
    private LocalDateTime fechaRecojo;
    
    @Column(name = "HoraRecojo")
    private java.time.LocalTime horaRecojo;
    
    @Column(name = "Lugar", length = 200)
    private String lugar;
    
    @Column(name = "Contacto", length = 100)
    private String contacto;
    
    @Column(name = "TelefonoContacto", length = 20)
    private String telefonoContacto;
    
    @Column(name = "Observaciones", length = 500)
    private String observaciones;
    
    @Column(name = "MontoTotal", precision = 12, scale = 2)
    private BigDecimal montoTotal;
    
    @Column(name = "MontoPagado", precision = 12, scale = 2)
    private BigDecimal montoPagado;
    
    @Column(name = "DepositoPct", precision = 5, scale = 2)
    private BigDecimal depositoPct;
    
    @Column(name = "FechaCreacion", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaCreacion;
    
    @Column(name = "FechaActualizacion")
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    // Constructores
    public Reserva() {
        this.estado = "PENDIENTE";
        this.montoTotal = BigDecimal.ZERO;
        this.montoPagado = BigDecimal.ZERO;
        this.depositoPct = BigDecimal.ZERO;
    }
    
    // Getters y Setters
    public Integer getReservaID() {
        return reservaID;
    }
    
    public void setReservaID(Integer reservaID) {
        this.reservaID = reservaID;
    }
    
    public Integer getClienteID() {
        return clienteID;
    }
    
    public void setClienteID(Integer clienteID) {
        this.clienteID = clienteID;
    }
    
    public Integer getUsuarioID() {
        return usuarioID;
    }
    
    public void setUsuarioID(Integer usuarioID) {
        this.usuarioID = usuarioID;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }
    
    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }
    
    public java.time.LocalTime getHoraEntrega() {
        return horaEntrega;
    }
    
    public void setHoraEntrega(java.time.LocalTime horaEntrega) {
        this.horaEntrega = horaEntrega;
    }
    
    public LocalDateTime getFechaRecojo() {
        return fechaRecojo;
    }
    
    public void setFechaRecojo(LocalDateTime fechaRecojo) {
        this.fechaRecojo = fechaRecojo;
    }
    
    public java.time.LocalTime getHoraRecojo() {
        return horaRecojo;
    }
    
    public void setHoraRecojo(java.time.LocalTime horaRecojo) {
        this.horaRecojo = horaRecojo;
    }
    
    public String getLugar() {
        return lugar;
    }
    
    public void setLugar(String lugar) {
        this.lugar = lugar;
    }
    
    public String getContacto() {
        return contacto;
    }
    
    public void setContacto(String contacto) {
        this.contacto = contacto;
    }
    
    public String getTelefonoContacto() {
        return telefonoContacto;
    }
    
    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public BigDecimal getMontoTotal() {
        return montoTotal;
    }
    
    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }
    
    public BigDecimal getMontoPagado() {
        return montoPagado;
    }
    
    public void setMontoPagado(BigDecimal montoPagado) {
        this.montoPagado = montoPagado;
    }
    
    public BigDecimal getDepositoPct() {
        return depositoPct;
    }
    
    public void setDepositoPct(BigDecimal depositoPct) {
        this.depositoPct = depositoPct;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
    
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}

