package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {
    
    Optional<Rol> findByNombre(String nombre);
    
    List<Rol> findByNombreContainingIgnoreCase(String nombre);
    
    List<Rol> findByActivo(Rol.Estado activo);
}

