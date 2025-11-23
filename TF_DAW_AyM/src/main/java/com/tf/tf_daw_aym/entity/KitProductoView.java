package com.tf.tf_daw_aym.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Entity
@Table(name = "vw_KitProductoTotales")
@Immutable
public class KitProductoView {

    @Id
    @Column(name = "KitProductoID")
    private Long kitProductoID;

    @Column(name = "Codigo")
    private String codigo;

    @Column(name = "Nombre")
    private String nombre;

    @Column(name = "Descripcion")
    private String descripcion;

    @Column(name = "Imagen")
    private String imagen;

    @Column(name = "CategoriaID")
    private Integer categoriaID;

    @Column(name = "CategoriaNombre")
    private String categoriaNombre;

    @Column(name = "DescuentoPct")
    private BigDecimal descuentoPct;

    @Column(name = "TotalDetalle")
    private BigDecimal totalDetalle;

    @Column(name = "DescuentoMonto")
    private BigDecimal descuentoMonto;

    @Column(name = "TotalFinal")
    private BigDecimal totalFinal;

    public Long getKitProductoID() {
        return kitProductoID;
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

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public Integer getCategoriaID() {
        return categoriaID;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public BigDecimal getDescuentoPct() {
        return descuentoPct;
    }

    public BigDecimal getTotalDetalle() {
        return totalDetalle;
    }

    public BigDecimal getDescuentoMonto() {
        return descuentoMonto;
    }

    public BigDecimal getTotalFinal() {
        return totalFinal;
    }
}
