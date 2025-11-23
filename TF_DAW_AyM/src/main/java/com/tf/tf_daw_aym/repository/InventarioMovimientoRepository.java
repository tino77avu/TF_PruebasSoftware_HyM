package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.InventarioMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventarioMovimientoRepository extends JpaRepository<InventarioMovimiento, Integer> {
    
    /**
     * Busca movimientos por producto
     * @param productoID ID del producto
     * @return Lista de movimientos del producto
     */
    List<InventarioMovimiento> findByProductoID(Long productoID);
    
    /**
     * Busca movimientos por tipo
     * @param tipo Tipo de movimiento
     * @return Lista de movimientos del tipo especificado
     */
    List<InventarioMovimiento> findByTipo(InventarioMovimiento.Tipo tipo);
}

