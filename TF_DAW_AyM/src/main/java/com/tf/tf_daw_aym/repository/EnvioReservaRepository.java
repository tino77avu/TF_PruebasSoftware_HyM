package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.EnvioReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnvioReservaRepository extends JpaRepository<EnvioReserva, Integer> {
    
    /**
     * Busca todos los envíos por tipo y estado
     * @param tipoEnvio Tipo de envío (ENVIO o RECOJO)
     * @param estadoEnvio Estado del envío
     * @return Lista de envíos que coinciden con los criterios
     */
    List<EnvioReserva> findByTipoEnvioAndEstadoEnvio(
        EnvioReserva.TipoEnvio tipoEnvio, 
        EnvioReserva.EstadoEnvio estadoEnvio
    );
}

