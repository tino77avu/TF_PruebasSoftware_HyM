package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "kitproducto")
public class KitProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "KitProductoID")
    private Integer kitProductoID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CategoriaID", nullable = false)
    private Categoria categoria;

    @Column(name = "Codigo", length = 30, nullable = false, unique = true)
    private String codigo;

    @Column(name = "Nombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "Descripcion", length = 500)
    private String descripcion;

    @Column(name = "Imagen", length = 255)
    private String imagen;

    @Column(name = "PrecioTotal", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioTotal = BigDecimal.ZERO;

    @Column(name = "DescuentoPct", precision = 5, scale = 2)
    private BigDecimal descuentoPct = BigDecimal.ZERO;

    @Column(name = "Activo")
    private Boolean activo = true;

    @Column(name = "FechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "FechaActualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "kitProducto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<KitDetalleProducto> detalles = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        LocalDateTime ahora = LocalDateTime.now();
        this.fechaCreacion = ahora;
        this.fechaActualizacion = ahora;
        if (this.activo == null) {
            this.activo = true;
        }
        if (this.descuentoPct == null) {
            this.descuentoPct = BigDecimal.ZERO;
        }
        if (this.precioTotal == null) {
            this.precioTotal = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void agregarDetalle(KitDetalleProducto detalle) {
        detalle.setKitProducto(this);
        this.detalles.add(detalle);
    }

    public Integer getKitProductoID() {
        return kitProductoID;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public BigDecimal getPrecioTotal() {
        return precioTotal;
    }

    public void setPrecioTotal(BigDecimal precioTotal) {
        this.precioTotal = precioTotal;
    }

    public BigDecimal getDescuentoPct() {
        return descuentoPct;
    }

    public void setDescuentoPct(BigDecimal descuentoPct) {
        this.descuentoPct = descuentoPct;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public List<KitDetalleProducto> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<KitDetalleProducto> detalles) {
        this.detalles = detalles;
    }
}
