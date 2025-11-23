package com.tf.tf_daw_aym.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "eventocalificacion")
public class EventoCalificacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RatingID")
    private Integer ratingID;
    
    @Column(name = "UsuarioID", nullable = false)
    private Integer usuarioID;
    
    @Column(name = "ReservaID", nullable = false)
    private Integer reservaID;
    
    @Column(name = "Estrellas", nullable = false)
    private Integer estrellas;
    
    @Column(name = "Comentario", length = 500)
    private String comentario;
    
    @Column(name = "FechaCalificacion", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaCalificacion;
    
    // Constructores
    public EventoCalificacion() {
    }
    
    public EventoCalificacion(Integer usuarioID, Integer reservaID, Integer estrellas, String comentario) {
        this.usuarioID = usuarioID;
        this.reservaID = reservaID;
        this.estrellas = estrellas;
        this.comentario = comentario;
    }
    
    // Getters y Setters
    public Integer getRatingID() {
        return ratingID;
    }
    
    public void setRatingID(Integer ratingID) {
        this.ratingID = ratingID;
    }
    
    public Integer getUsuarioID() {
        return usuarioID;
    }
    
    public void setUsuarioID(Integer usuarioID) {
        this.usuarioID = usuarioID;
    }
    
    public Integer getReservaID() {
        return reservaID;
    }
    
    public void setReservaID(Integer reservaID) {
        this.reservaID = reservaID;
    }
    
    public Integer getEstrellas() {
        return estrellas;
    }
    
    public void setEstrellas(Integer estrellas) {
        this.estrellas = estrellas;
    }
    
    public String getComentario() {
        return comentario;
    }
    
    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
    
    public LocalDateTime getFechaCalificacion() {
        return fechaCalificacion;
    }
    
    public void setFechaCalificacion(LocalDateTime fechaCalificacion) {
        this.fechaCalificacion = fechaCalificacion;
    }
}

