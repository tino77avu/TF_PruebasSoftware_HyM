package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "reservadetalle")
public class ReservaDetalle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReservaDetalleID")
    private Integer reservaDetalleID;
    
    @Column(name = "ReservaID", nullable = false)
    private Integer reservaID;
    
    @Column(name = "ProductoID", nullable = false)
    private Long productoID;
    
    @Column(name = "Cantidad", nullable = false)
    private Integer cantidad;
    
    @Column(name = "PrecioUnitario", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioUnitario;
    
    @Column(name = "DescuentoPct", precision = 5, scale = 2)
    private BigDecimal descuentoPct;
    
    @Column(name = "DescuentoFijo", precision = 12, scale = 2)
    private BigDecimal descuentoFijo;
    
    @Column(name = "Subtotal", precision = 12, scale = 2, nullable = false, insertable = false, updatable = false)
    private BigDecimal subtotal;
    
    @Column(name = "MontoDescuento", precision = 12, scale = 2, insertable = false, updatable = false)
    private BigDecimal montoDescuento;
    
    @Column(name = "TotalLinea", precision = 12, scale = 2, nullable = false, insertable = false, updatable = false)
    private BigDecimal totalLinea;
    
    // Constructores
    public ReservaDetalle() {
        this.descuentoPct = BigDecimal.ZERO;
        this.descuentoFijo = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
        this.montoDescuento = BigDecimal.ZERO;
        this.totalLinea = BigDecimal.ZERO;
    }
    
    // Getters y Setters
    public Integer getReservaDetalleID() {
        return reservaDetalleID;
    }
    
    public void setReservaDetalleID(Integer reservaDetalleID) {
        this.reservaDetalleID = reservaDetalleID;
    }
    
    public Integer getReservaID() {
        return reservaID;
    }
    
    public void setReservaID(Integer reservaID) {
        this.reservaID = reservaID;
    }
    
    public Long getProductoID() {
        return productoID;
    }
    
    public void setProductoID(Long productoID) {
        this.productoID = productoID;
    }
    
    public Integer getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
    
    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }
    
    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
    
    public BigDecimal getDescuentoPct() {
        return descuentoPct;
    }
    
    public void setDescuentoPct(BigDecimal descuentoPct) {
        this.descuentoPct = descuentoPct;
    }
    
    public BigDecimal getDescuentoFijo() {
        return descuentoFijo;
    }
    
    public void setDescuentoFijo(BigDecimal descuentoFijo) {
        this.descuentoFijo = descuentoFijo;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public BigDecimal getMontoDescuento() {
        return montoDescuento;
    }
    
    public void setMontoDescuento(BigDecimal montoDescuento) {
        this.montoDescuento = montoDescuento;
    }
    
    public BigDecimal getTotalLinea() {
        return totalLinea;
    }
    
    public void setTotalLinea(BigDecimal totalLinea) {
        this.totalLinea = totalLinea;
    }
}

