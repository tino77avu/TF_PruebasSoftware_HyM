package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.RecuperacionContrasena;
import com.tf.tf_daw_aym.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecuperacionContrasenaRepository extends JpaRepository<RecuperacionContrasena, Integer> {

    Optional<RecuperacionContrasena> findTopByUsuarioAndCodigoVerificacionOrderByFechaSolicitudDesc(Usuario usuario, String codigoVerificacion);
}

