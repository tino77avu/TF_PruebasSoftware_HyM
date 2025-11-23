package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "Usuario")
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UsuarioID")
    private Integer usuarioID;
    
    @Column(name = "NombreCompleto", nullable = false, length = 150)
    private String nombreCompleto;
    
    @Column(name = "Correo", nullable = false, length = 100, unique = true)
    private String correo;
    
    @Column(name = "Contrasena", nullable = false, length = 255)
    private String contrasena;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "RolID", nullable = false)
    private Rol rol;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "Estado", columnDefinition = "ENUM('ACTIVO', 'INACTIVO', 'BLOQUEADO') DEFAULT 'ACTIVO'")
    private Estado estado = Estado.ACTIVO;
    
    @Column(name = "UltimoAcceso")
    private LocalDateTime ultimoAcceso;
    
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
    
    // Enums
    public enum Estado {
        ACTIVO, INACTIVO, BLOQUEADO
    }
    
    // Constructores
    public Usuario() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        this.usuarioCreador = "Admin";
    }
    
    public Usuario(String nombreCompleto, String correo, String contrasena) {
        this();
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.contrasena = contrasena;
    }
    
    // Getters y Setters
    public Integer getUsuarioID() {
        return usuarioID;
    }
    
    public void setUsuarioID(Integer usuarioID) {
        this.usuarioID = usuarioID;
    }
    
    public String getNombreCompleto() {
        return nombreCompleto;
    }
    
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }
    
    public String getCorreo() {
        return correo;
    }
    
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    
    public String getContrasena() {
        return contrasena;
    }
    
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    
    public Rol getRol() {
        return rol;
    }
    
    public void setRol(Rol rol) {
        this.rol = rol;
    }
    
    public Estado getEstado() {
        return estado;
    }
    
    public void setEstado(Estado estado) {
        this.estado = estado;
    }
    
    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }
    
    public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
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
        return "Usuario{" +
                "usuarioID=" + usuarioID +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", correo='" + correo + '\'' +
                ", rol=" + rol +
                ", estado=" + estado +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}
