package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.ReservaPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservaPagoRepository extends JpaRepository<ReservaPago, Integer> {
    
    /**
     * Busca pagos por reserva
     * @param reservaID ID de la reserva
     * @return Lista de pagos de la reserva
     */
    List<ReservaPago> findByReservaID(Integer reservaID);
}

