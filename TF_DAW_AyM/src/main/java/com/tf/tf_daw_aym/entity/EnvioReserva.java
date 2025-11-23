package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "envioreserva")
public class EnvioReserva {
    
    public enum TipoEnvio {
        ENVIO, RECOJO
    }
    
    public enum EstadoEnvio {
        PENDIENTE, PROGRAMADO, EN_CAMINO, ENTREGADO, FINALIZADO, CANCELADO
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EnvioID")
    private Integer envioID;
    
    @Column(name = "ReservaID", nullable = false)
    private Integer reservaID;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "TipoEnvio", nullable = false, length = 20)
    private TipoEnvio tipoEnvio;
    
    @Column(name = "FechaProgramada")
    private LocalDate fechaProgramada;
    
    @Column(name = "HoraProgramada")
    private LocalTime horaProgramada;
    
    @Column(name = "Direccion", length = 250)
    private String direccion;
    
    @Column(name = "Referencia", length = 250)
    private String referencia;
    
    @Column(name = "Contacto", length = 100)
    private String contacto;
    
    @Column(name = "TelefonoContacto", length = 20)
    private String telefonoContacto;
    
    @Column(name = "Transportista", length = 100)
    private String transportista;
    
    @Column(name = "PlacaVehiculo", length = 20)
    private String placaVehiculo;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "EstadoEnvio", nullable = false, length = 20)
    private EstadoEnvio estadoEnvio;
    
    @Column(name = "Observacion", length = 255)
    private String observacion;
    
    @Column(name = "FechaCreacion", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaCreacion;
    
    @Column(name = "FechaActualizacion")
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    // Constructores
    public EnvioReserva() {
        this.estadoEnvio = EstadoEnvio.PENDIENTE;
    }
    
    // Getters y Setters
    public Integer getEnvioID() {
        return envioID;
    }
    
    public void setEnvioID(Integer envioID) {
        this.envioID = envioID;
    }
    
    public Integer getReservaID() {
        return reservaID;
    }
    
    public void setReservaID(Integer reservaID) {
        this.reservaID = reservaID;
    }
    
    public TipoEnvio getTipoEnvio() {
        return tipoEnvio;
    }
    
    public void setTipoEnvio(TipoEnvio tipoEnvio) {
        this.tipoEnvio = tipoEnvio;
    }
    
    public LocalDate getFechaProgramada() {
        return fechaProgramada;
    }
    
    public void setFechaProgramada(LocalDate fechaProgramada) {
        this.fechaProgramada = fechaProgramada;
    }
    
    public LocalTime getHoraProgramada() {
        return horaProgramada;
    }
    
    public void setHoraProgramada(LocalTime horaProgramada) {
        this.horaProgramada = horaProgramada;
    }
    
    public String getDireccion() {
        return direccion;
    }
    
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    public String getReferencia() {
        return referencia;
    }
    
    public void setReferencia(String referencia) {
        this.referencia = referencia;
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
    
    public String getTransportista() {
        return transportista;
    }
    
    public void setTransportista(String transportista) {
        this.transportista = transportista;
    }
    
    public String getPlacaVehiculo() {
        return placaVehiculo;
    }
    
    public void setPlacaVehiculo(String placaVehiculo) {
        this.placaVehiculo = placaVehiculo;
    }
    
    public EstadoEnvio getEstadoEnvio() {
        return estadoEnvio;
    }
    
    public void setEstadoEnvio(EstadoEnvio estadoEnvio) {
        this.estadoEnvio = estadoEnvio;
    }
    
    public String getObservacion() {
        return observacion;
    }
    
    public void setObservacion(String observacion) {
        this.observacion = observacion;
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

