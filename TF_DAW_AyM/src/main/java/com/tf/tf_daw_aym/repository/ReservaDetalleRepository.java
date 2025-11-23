package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.ReservaDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservaDetalleRepository extends JpaRepository<ReservaDetalle, Integer> {
    
    /**
     * Busca detalles por reserva
     * @param reservaID ID de la reserva
     * @return Lista de detalles de la reserva
     */
    List<ReservaDetalle> findByReservaID(Integer reservaID);
}

