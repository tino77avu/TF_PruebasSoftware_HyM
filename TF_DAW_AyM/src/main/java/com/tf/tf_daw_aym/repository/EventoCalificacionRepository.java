package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.EventoCalificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventoCalificacionRepository extends JpaRepository<EventoCalificacion, Integer> {
    
    /**
     * Busca calificaciones por ReservaID
     * @param reservaID ID de la reserva
     * @return Lista de calificaciones de la reserva
     */
    List<EventoCalificacion> findByReservaID(Integer reservaID);
    
    /**
     * Busca una calificación por UsuarioID y ReservaID
     * @param usuarioID ID del usuario
     * @param reservaID ID de la reserva
     * @return Optional con la calificación si existe
     */
    Optional<EventoCalificacion> findByUsuarioIDAndReservaID(Integer usuarioID, Integer reservaID);
    
    /**
     * Busca todas las calificaciones por UsuarioID
     * @param usuarioID ID del usuario
     * @return Lista de calificaciones del usuario
     */
    List<EventoCalificacion> findByUsuarioID(Integer usuarioID);
}

