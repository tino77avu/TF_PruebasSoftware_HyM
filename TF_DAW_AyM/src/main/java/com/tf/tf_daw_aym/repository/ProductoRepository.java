package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    /**
     * Busca productos por nombre
     * @param nombre Nombre del producto
     * @return Lista de productos que coinciden con el nombre
     */
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
    
    /**
     * Busca productos por categoría
     * @param categoriaID ID de la categoría
     * @return Lista de productos de la categoría
     */
    @Query("SELECT p FROM Producto p WHERE p.categoria.categoriaID = :categoriaID")
    List<Producto> findByCategoriaID(Integer categoriaID);
    
    /**
     * Busca productos activos
     * @param activo Estado activo
     * @return Lista de productos activos
     */
    List<Producto> findByActivo(Boolean activo);
    
    /**
     * Busca productos por nombre y categoría
     * @param nombre Nombre del producto
     * @param categoriaID ID de la categoría
     * @return Optional del producto si existe
     */
    @Query("SELECT p FROM Producto p WHERE p.nombre = :nombre AND p.categoria.categoriaID = :categoriaID")
    Optional<Producto> findByNombreAndCategoriaID(String nombre, Integer categoriaID);
    
    /**
     * Cuenta productos activos
     * @return Número de productos activos
     */
    @Query("SELECT COUNT(p) FROM Producto p WHERE p.activo = true")
    long countProductosActivos();
    
    /**
     * Cuenta productos por categoría
     * @param categoriaID ID de la categoría
     * @return Número de productos en la categoría
     */
    @Query("SELECT COUNT(p) FROM Producto p WHERE p.categoria.categoriaID = :categoriaID")
    long countByCategoriaID(Integer categoriaID);
    
    /**
     * Busca productos con stock bajo
     * @return Lista de productos donde stockTotal <= stockMinimo
     */
    @Query("SELECT p FROM Producto p WHERE p.stockTotal <= p.stockMinimo AND p.activo = true")
    List<Producto> findProductosConStockBajo();
    
    /**
     * Obtiene productos disponibles para eventos (activos y con stock)
     * @return Lista de nombres de productos activos con stock > 0
     */
    @Query(value = "SELECT Nombre FROM aymdeco.producto WHERE activo = 1 AND StockTotal > 0 ORDER BY 1", nativeQuery = true)
    List<String> findProductosDisponiblesParaEventos();
    
    /**
     * Obtiene un producto por su nombre
     * @param nombre Nombre del producto
     * @return Optional del producto si existe
     */
    Optional<Producto> findByNombre(String nombre);
}
