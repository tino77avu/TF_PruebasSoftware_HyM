package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.KitProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KitProductoRepository extends JpaRepository<KitProducto, Integer> {
    Optional<KitProducto> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}
