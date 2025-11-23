package com.tf.tf_daw_aym.repository;

import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    
    /**
     * Busca un usuario por su correo electrónico
     * @param correo El correo electrónico del usuario
     * @return Optional<Usuario> El usuario encontrado o vacío si no existe
     */
    Optional<Usuario> findByCorreo(String correo);

    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    
    /**
     * Verifica si existe un usuario con el correo especificado
     * @param correo El correo electrónico a verificar
     * @return boolean true si existe, false si no
     */
    boolean existsByCorreo(String correo);
    
    /**
     * Busca usuarios por estado
     * @param estado El estado del usuario (ACTIVO, INACTIVO, BLOQUEADO)
     * @return Lista de usuarios con el estado especificado
     */
    @Query("SELECT u FROM Usuario u WHERE u.estado = :estado")
    java.util.List<Usuario> findByEstado(@Param("estado") Usuario.Estado estado);
    
    /**
     * Busca usuarios por rol
     * @param rol El rol del usuario
     * @return Lista de usuarios con el rol especificado
     */
    @Query("SELECT u FROM Usuario u WHERE u.rol = :rol")
    java.util.List<Usuario> findByRol(@Param("rol") Rol rol);
    
    /**
     * Cuenta el número total de usuarios activos
     * @return Número de usuarios activos
     */
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.estado = 'ACTIVO'")
    long countUsuariosActivos();
    
    /**
     * Obtiene clientes activos ordenados por nombre completo
     * @return Lista de usuarios con rol CLIENTE y estado ACTIVO
     */
    @Query(value = "SELECT u.NombreCompleto FROM usuario u JOIN rol r ON u.RolID = r.RolID WHERE r.Nombre = 'CLIENTE' AND u.Estado = 'ACTIVO' ORDER BY u.NombreCompleto", nativeQuery = true)
    java.util.List<String> findClientesActivos();
    
    /**
     * Obtiene una lista de UsuarioID desde el nombre completo (solo clientes activos)
     * @param nombreCompleto Nombre completo del usuario
     * @return Lista de UsuarioID
     */
    @Query(value = "SELECT u.UsuarioID FROM usuario u JOIN rol r ON u.RolID = r.RolID WHERE u.NombreCompleto = :nombreCompleto AND r.Nombre = 'CLIENTE' AND u.Estado = 'ACTIVO'", nativeQuery = true)
    java.util.List<Integer> findUsuarioIDsByNombreCompleto(@Param("nombreCompleto") String nombreCompleto);
    
    /**
     * Verifica si existe un usuario con el nombre completo especificado
     * @param nombreCompleto Nombre completo del usuario
     * @return boolean true si existe, false si no
     */
    boolean existsByNombreCompleto(String nombreCompleto);
    
    /**
     * Verifica si existe un usuario con el correo especificado (case insensitive)
     * @param correo Correo electrónico del usuario
     * @return boolean true si existe, false si no
     */
    boolean existsByCorreoIgnoreCase(String correo);
}
