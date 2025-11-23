package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservapago")
public class ReservaPago {
    
    public enum MedioPago {
        EFECTIVO, TRANSFERENCIA, TARJETA, YAPE, PLIN, DEPOSITO, OTRO
    }
    
    public enum Estado {
        REGISTRADO, ANULADO
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PagoID")
    private Integer pagoID;
    
    @Column(name = "ReservaID", nullable = false)
    private Integer reservaID;
    
    @Column(name = "UsuarioID", nullable = false)
    private Integer usuarioID;
    
    @Column(name = "FechaPago", nullable = false)
    private LocalDateTime fechaPago;
    
    @Column(name = "Monto", precision = 12, scale = 2, nullable = false)
    private BigDecimal monto;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "MedioPago", nullable = false, length = 20)
    private MedioPago medioPago;
    
    @Column(name = "Referencia", length = 100)
    private String referencia;
    
    @Column(name = "Observacion", length = 255)
    private String observacion;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "Estado", nullable = false, length = 20)
    private Estado estado;
    
    @Column(name = "FechaCreacion", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaCreacion;
    
    @Column(name = "FechaActualizacion")
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    // Constructores
    public ReservaPago() {
        this.estado = Estado.REGISTRADO;
        this.fechaPago = LocalDateTime.now();
    }
    
    // Getters y Setters
    public Integer getPagoID() {
        return pagoID;
    }
    
    public void setPagoID(Integer pagoID) {
        this.pagoID = pagoID;
    }
    
    public Integer getReservaID() {
        return reservaID;
    }
    
    public void setReservaID(Integer reservaID) {
        this.reservaID = reservaID;
    }
    
    public Integer getUsuarioID() {
        return usuarioID;
    }
    
    public void setUsuarioID(Integer usuarioID) {
        this.usuarioID = usuarioID;
    }
    
    public LocalDateTime getFechaPago() {
        return fechaPago;
    }
    
    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }
    
    public BigDecimal getMonto() {
        return monto;
    }
    
    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
    
    public MedioPago getMedioPago() {
        return medioPago;
    }
    
    public void setMedioPago(MedioPago medioPago) {
        this.medioPago = medioPago;
    }
    
    public String getReferencia() {
        return referencia;
    }
    
    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }
    
    public String getObservacion() {
        return observacion;
    }
    
    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
    
    public Estado getEstado() {
        return estado;
    }
    
    public void setEstado(Estado estado) {
        this.estado = estado;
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

