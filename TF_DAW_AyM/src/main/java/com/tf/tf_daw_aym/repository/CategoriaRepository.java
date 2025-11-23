package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    
    /**
     * Busca categorías por nombre
     * @param nombre Nombre de la categoría
     * @return Lista de categorías que coinciden con el nombre
     */
    List<Categoria> findByNombreContainingIgnoreCase(String nombre);
    
    /**
     * Busca categorías activas
     * @param activo Estado activo
     * @return Lista de categorías activas
     */
    List<Categoria> findByActivo(Boolean activo);
    
    /**
     * Busca categoría por nombre exacto
     * @param nombre Nombre exacto de la categoría
     * @return Optional de la categoría si existe
     */
    Optional<Categoria> findByNombre(String nombre);
    
    /**
     * Obtiene todas las categorías ordenadas por nombre
     * @return Lista de categorías ordenadas por nombre
     */
    @Query("SELECT c FROM Categoria c ORDER BY c.nombre")
    List<Categoria> findAllOrderByNombre();
    
    /**
     * Cuenta categorías activas
     * @return Número de categorías activas
     */
    @Query("SELECT COUNT(c) FROM Categoria c WHERE c.activo = true")
    long countCategoriasActivas();
}