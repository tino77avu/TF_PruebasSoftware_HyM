package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "Producto")
public class Producto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProductoID")
    private Long productoID;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CategoriaID", nullable = false)
    private Categoria categoria;
    
    @Column(name = "Nombre", nullable = false, length = 150)
    private String nombre;
    
    @Column(name = "Descripcion", length = 500)
    private String descripcion;
    
    @Column(name = "StockTotal", nullable = false)
    private Integer stockTotal = 0;
    
    @Column(name = "StockMinimo", nullable = false)
    private Integer stockMinimo = 0;
    
    @Column(name = "Activo", nullable = false)
    private Boolean activo = true;
    
    @Column(name = "ImagenUrl", length = 255)
    private String imagenUrl;
    
    @Column(name = "Precio", nullable = false)
    private Double precio = 0.0;
    
    @Column(name = "FechaCreacion", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaCreacion;
    
    @Column(name = "FechaActualizacion")
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
    
    @Column(name = "UsuarioCreador", length = 50)
    private String usuarioCreador;
    
    @Column(name = "UsuarioModificador", length = 50)
    private String usuarioModificador;
    
    // Constructores
    public Producto() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        this.usuarioCreador = "Admin";
    }
    
    public Producto(String nombre, String descripcion, Integer stockTotal, Integer stockMinimo, Categoria categoria, Boolean activo, Double precio) {
        this();
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.stockTotal = stockTotal;
        this.stockMinimo = stockMinimo;
        this.categoria = categoria;
        this.activo = activo;
        this.precio = precio;
    }
    
    // Getters y Setters
    public Long getProductoID() {
        return productoID;
    }
    
    public void setProductoID(Long productoID) {
        this.productoID = productoID;
    }
    
    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
    
    // Helper method para obtener el ID de la categoría
    public Integer getCategoriaID() {
        return (categoria != null) ? categoria.getCategoriaID() : null;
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
    
    public Integer getStockTotal() {
        return stockTotal;
    }
    
    public void setStockTotal(Integer stockTotal) {
        this.stockTotal = stockTotal;
    }
    
    public Integer getStockMinimo() {
        return stockMinimo;
    }
    
    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }
    
    public Boolean getActivo() {
        return activo;
    }
    
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
    
    public String getImagenUrl() {
        return imagenUrl;
    }
    
    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
    
    public Double getPrecio() {
        return precio;
    }
    
    public void setPrecio(Double precio) {
        this.precio = precio;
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
    
    public String getUsuarioCreador() {
        return usuarioCreador;
    }
    
    public void setUsuarioCreador(String usuarioCreador) {
        this.usuarioCreador = usuarioCreador;
    }
    
    public String getUsuarioModificador() {
        return usuarioModificador;
    }
    
    public void setUsuarioModificador(String usuarioModificador) {
        this.usuarioModificador = usuarioModificador;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
        if (this.usuarioModificador == null) {
            this.usuarioModificador = "Admin";
        }
    }
    
    @Override
    public String toString() {
        return "Producto{" +
                "productoID=" + productoID +
                ", categoria=" + (categoria != null ? categoria.getNombre() : "null") +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", stockTotal=" + stockTotal +
                ", stockMinimo=" + stockMinimo +
                ", activo=" + activo +
                ", precio=" + precio +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}
