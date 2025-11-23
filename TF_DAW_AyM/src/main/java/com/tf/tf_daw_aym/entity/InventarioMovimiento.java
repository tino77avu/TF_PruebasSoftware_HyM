package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventariomovimiento")
public class InventarioMovimiento {
    
    public enum Tipo {
        ENTRADA,
        SALIDA,
        RESERVA,
        DEVOLUCION,
        AJUSTE_POS,
        AJUSTE_NEG,
        BLOQUEO,
        DESBLOQUEO
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MovimientoID")
    private Integer movimientoID;
    
    @Column(name = "ProductoID", nullable = false)
    private Long productoID;
    
    @Column(name = "ReservaID")
    private Integer reservaID;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "Tipo", nullable = false, length = 20)
    private Tipo tipo;
    
    @Column(name = "Cantidad", nullable = false)
    private Integer cantidad;
    
    @Column(name = "UsuarioID", nullable = false)
    private Integer usuarioID;
    
    @Column(name = "Fecha", nullable = false)
    private LocalDateTime fecha;
    
    @Column(name = "Observaciones", length = 255)
    private String observaciones;
    
    // Constructores
    public InventarioMovimiento() {
        this.fecha = LocalDateTime.now();
    }
    
    public InventarioMovimiento(Long productoID, Tipo tipo, Integer cantidad, Integer usuarioID, String observaciones) {
        this();
        this.productoID = productoID;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.usuarioID = usuarioID;
        this.observaciones = observaciones;
    }
    
    // Getters y Setters
    public Integer getMovimientoID() {
        return movimientoID;
    }
    
    public void setMovimientoID(Integer movimientoID) {
        this.movimientoID = movimientoID;
    }
    
    public Long getProductoID() {
        return productoID;
    }
    
    public void setProductoID(Long productoID) {
        this.productoID = productoID;
    }
    
    public Integer getReservaID() {
        return reservaID;
    }
    
    public void setReservaID(Integer reservaID) {
        this.reservaID = reservaID;
    }
    
    public Tipo getTipo() {
        return tipo;
    }
    
    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
    }
    
    public Integer getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
    
    public Integer getUsuarioID() {
        return usuarioID;
    }
    
    public void setUsuarioID(Integer usuarioID) {
        this.usuarioID = usuarioID;
    }
    
    public LocalDateTime getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    @Override
    public String toString() {
        return "InventarioMovimiento{" +
                "movimientoID=" + movimientoID +
                ", productoID=" + productoID +
                ", tipo=" + tipo +
                ", cantidad=" + cantidad +
                ", usuarioID=" + usuarioID +
                ", fecha=" + fecha +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}

