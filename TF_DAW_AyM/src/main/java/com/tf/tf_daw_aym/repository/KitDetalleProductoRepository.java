package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.KitDetalleProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KitDetalleProductoRepository extends JpaRepository<KitDetalleProducto, Integer> {
}
