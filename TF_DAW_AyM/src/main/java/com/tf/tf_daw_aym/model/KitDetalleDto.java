package com.tf.tf_daw_aym.model;

import java.math.BigDecimal;
import java.util.List;

public class KitDetalleDto {

    private Integer id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String categoria;
    private BigDecimal precioTotal;
    private BigDecimal descuentoPct;
    private BigDecimal descuentoMonto;
    private BigDecimal precioFinal;
    private Boolean activo;
    private String imagen;
    private List<KitDetalleProductoDto> productos;

    public KitDetalleDto(Integer id, String codigo, String nombre, String descripcion, String categoria,
                         BigDecimal precioTotal, BigDecimal descuentoPct, BigDecimal descuentoMonto,
                         BigDecimal precioFinal, Boolean activo, String imagen,
                         List<KitDetalleProductoDto> productos) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.precioTotal = precioTotal;
        this.descuentoPct = descuentoPct;
        this.descuentoMonto = descuentoMonto;
        this.precioFinal = precioFinal;
        this.activo = activo;
        this.imagen = imagen;
        this.productos = productos;
    }

    public Integer getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getPrecioTotal() {
        return precioTotal;
    }

    public BigDecimal getDescuentoPct() {
        return descuentoPct;
    }

    public BigDecimal getDescuentoMonto() {
        return descuentoMonto;
    }

    public BigDecimal getPrecioFinal() {
        return precioFinal;
    }

    public Boolean getActivo() {
        return activo;
    }

    public String getImagen() {
        return imagen;
    }

    public List<KitDetalleProductoDto> getProductos() {
        return productos;
    }
}
