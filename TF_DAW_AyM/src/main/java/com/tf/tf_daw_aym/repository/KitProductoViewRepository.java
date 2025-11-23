package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.KitProductoView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KitProductoViewRepository extends JpaRepository<KitProductoView, Long> {
}
