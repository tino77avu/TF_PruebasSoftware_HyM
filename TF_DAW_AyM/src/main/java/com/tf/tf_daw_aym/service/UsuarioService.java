package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.entity.Rol;
import com.tf.tf_daw_aym.repository.UsuarioRepository;
import com.tf.tf_daw_aym.repository.RolRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UsuarioService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private RolRepository rolRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    /**
     * Registra un nuevo usuario en el sistema
     * @param nombreCompleto Nombre completo del usuario
     * @param correo Correo electrónico del usuario
     * @param contrasena Contraseña en texto plano
     * @return Usuario El usuario creado
     * @throws IllegalArgumentException Si el nombre, correo o login ya existen
     */
    public Usuario registrarUsuario(String nombreCompleto, String correo, String contrasena) {
        // Verificar si el nombre completo ya existe
        if (usuarioRepository.existsByNombreCompleto(nombreCompleto)) {
            throw new IllegalArgumentException("El nombre completo ya está registrado en el sistema");
        }
        
        // Verificar si el correo ya existe (case insensitive)
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado en el sistema");
        }
        
        // Crear nuevo usuario
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(nombreCompleto);
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(contrasena)); // Encriptar contraseña
        
        // Asignar rol por defecto (CLIENTE)
        Optional<Rol> rolCliente = rolRepository.findByNombre("CLIENTE");
        if (rolCliente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el rol CLIENTE en la base de datos");
        }
        usuario.setRol(rolCliente.get());
        
        usuario.setEstado(Usuario.Estado.ACTIVO); // Por defecto es ACTIVO
        // Las fechas y usuarioCreador se establecen automáticamente en el constructor
        
        return usuarioRepository.save(usuario);
    }
    
    /**
     * Verifica si un nombre completo ya existe en el sistema
     * @param nombreCompleto Nombre completo a verificar
     * @return boolean true si existe, false si no
     */
    @Transactional(readOnly = true)
    public boolean existeNombreCompleto(String nombreCompleto) {
        return usuarioRepository.existsByNombreCompleto(nombreCompleto);
    }
    
    /**
     * Verifica si un correo ya existe en el sistema (case insensitive)
     * @param correo Correo a verificar
     * @return boolean true si existe, false si no
     */
    @Transactional(readOnly = true)
    public boolean existeCorreo(String correo) {
        return usuarioRepository.existsByCorreoIgnoreCase(correo);
    }
    
    /**
     * Busca un usuario por su correo electrónico
     * @param correo El correo electrónico del usuario
     * @return Optional<Usuario> El usuario encontrado o vacío si no existe
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }
    
    /**
     * Busca un usuario por su ID
     * @param id El ID del usuario
     * @return Optional<Usuario> El usuario encontrado o vacío si no existe
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Integer id) {
        return usuarioRepository.findById(id);
    }
    
    /**
     * Obtiene todos los usuarios
     * @return Lista de todos los usuarios
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }
    
    /**
     * Obtiene usuarios por estado
     * @param estado El estado del usuario
     * @return Lista de usuarios con el estado especificado
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerPorEstado(Usuario.Estado estado) {
        return usuarioRepository.findByEstado(estado);
    }
    
    /**
     * Obtiene usuarios por rol
     * @param rol El rol del usuario
     * @return Lista de usuarios con el rol especificado
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerPorRol(Rol rol) {
        return usuarioRepository.findByRol(rol);
    }
    
    /**
     * Actualiza el último acceso de un usuario
     * @param usuario El usuario a actualizar
     */
    public void actualizarUltimoAcceso(Usuario usuario) {
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }
    
    /**
     * Cambia el estado de un usuario
     * @param usuario El usuario a actualizar
     * @param nuevoEstado El nuevo estado
     * @param usuarioModificador El usuario que está realizando la modificación
     */
    public void cambiarEstado(Usuario usuario, Usuario.Estado nuevoEstado, String usuarioModificador) {
        usuario.setEstado(nuevoEstado);
        usuario.setUsuarioModificador(usuarioModificador);
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }
    
    /**
     * Cambia el rol de un usuario
     * @param usuario El usuario a actualizar
     * @param nuevoRol El nuevo rol
     * @param usuarioModificador El usuario que está realizando la modificación
     */
    public void cambiarRol(Usuario usuario, Rol nuevoRol, String usuarioModificador) {
        usuario.setRol(nuevoRol);
        usuario.setUsuarioModificador(usuarioModificador);
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }

    /**
     * Actualiza la contraseña de un usuario usando el encoder configurado.
     * @param usuario Usuario a modificar
     * @param nuevaContrasena contraseña en texto plano
     */
    public void actualizarContrasena(Usuario usuario, String nuevaContrasena) {
        usuario.setContrasena(passwordEncoder.encode(nuevaContrasena));
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuario.setUsuarioModificador("Sistema");
        usuarioRepository.save(usuario);
    }
    
    /**
     * Cuenta el número de usuarios activos
     * @return Número de usuarios activos
     */
    @Transactional(readOnly = true)
    public long contarUsuariosActivos() {
        return usuarioRepository.countUsuariosActivos();
    }
    
    /**
     * Obtiene información básica de todos los usuarios (nombre, correo, rol, estado)
     * @return Lista de usuarios con información básica
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerInformacionBasicaUsuarios() {
        return usuarioRepository.findAll();
    }
    
    /**
     * Válida las credenciales de un usuario
     * Busca SOLO por correo electrónico, compara la contraseña y valida que el estado sea ACTIVO
     * @param correo El correo electrónico del usuario
     * @param contrasena La contraseña en texto plano
     * @return Optional<Usuario> El usuario si las credenciales son válidas
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> validarCredenciales(String correo, String contrasena) {
        // Validar que el correo no esté vacío
        if (correo == null || correo.isBlank()) {
            return Optional.empty();
        }
        
        String correoLimpio = correo.trim();
        
        // Buscar usuario SOLO por correo (case-insensitive)
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreoIgnoreCase(correoLimpio);
        
        if (usuarioOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Usuario usuario = usuarioOpt.get();
        
        // Verificar que el usuario esté ACTIVO
        if (usuario.getEstado() != Usuario.Estado.ACTIVO) {
            return Optional.empty();
        }
        
        // Verificar la contraseña usando BCrypt
        boolean contrasenaCoincide = passwordEncoder.matches(contrasena, usuario.getContrasena());
        
        if (contrasenaCoincide) {
            return Optional.of(usuario);
        }
        
        return Optional.empty();
    }

    /**
     * Registra un nuevo usuario en el sistema con un rol específico
     * @param nombreCompleto Nombre completo del usuario
     * @param correo Correo electrónico del usuario
     * @param contrasena Contraseña en texto plano
     * @param rolId del rol específico del usuario
     * @return Usuario El usuario creado
     * @throws IllegalArgumentException Si el correo ya existe o el rol no existe
     */
    @Transactional
    public Usuario registrarUsuarioConRol(String nombreCompleto, String correo, String contrasena, Integer rolId) {
        // Verificar si el correo ya existe
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado en el sistema");
        }

        // Buscar el rol en la base de datos
        Optional<Rol> rolOpt = rolRepository.findById(rolId);
        if (rolOpt.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el rol con ID: " + rolId);
        }

        // Crear nuevo usuario
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(nombreCompleto);
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(contrasena)); // Encriptar contraseña
        usuario.setRol(rolOpt.get()); // Usar el rol especificado
        usuario.setEstado(Usuario.Estado.ACTIVO); // Por defecto es ACTIVO
        // Las fechas y usuarioCreador se establecen automáticamente en el constructor

        return usuarioRepository.save(usuario);
    }
    
    /**
     * Bloquea un usuario cambiando su estado a BLOQUEADO
     * @param id ID del usuario a bloquear
     * @return Usuario El usuario bloqueado
     * @throws RuntimeException Si el usuario no existe o ya está bloqueado
     */
    @Transactional
    public Usuario bloquearUsuario(Integer id) {
        // Obtener el usuario desde la base de datos
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
        
        // Forzar la recarga desde la base de datos para obtener el valor actual
        entityManager.refresh(usuario);
        
        // Verificar el estado actual desde la base de datos
        Usuario.Estado estadoActual = usuario.getEstado();
        
        // Validación: Si ya está bloqueado, lanzar excepción
        if (estadoActual == Usuario.Estado.BLOQUEADO) {
            throw new RuntimeException("El usuario ya está bloqueado");
        }
        
        // Bloquear el usuario
        usuario.setEstado(Usuario.Estado.BLOQUEADO);
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuario.setUsuarioModificador("Admin");
        
        return usuarioRepository.save(usuario);
    }
    
    /**
     * Activa un usuario cambiando su estado a ACTIVO
     * @param id del usuario a activar
     * @return Usuario El usuario activado
     * @throws RuntimeException Si el usuario no existe o ya está activo
     */
    @Transactional
    public Usuario activarUsuario(Integer id) {
        // Obtener el usuario desde la base de datos
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
        
        // Forzar la recarga desde la base de datos para obtener el valor actual
        entityManager.refresh(usuario);
        
        // Verificar el estado actual desde la base de datos
        Usuario.Estado estadoActual = usuario.getEstado();
        
        // Validación: Si ya está activo, lanzar excepción
        if (estadoActual == Usuario.Estado.ACTIVO) {
            throw new RuntimeException("El usuario ya está activo");
        }
        
        // Activar el usuario
        usuario.setEstado(Usuario.Estado.ACTIVO);
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuario.setUsuarioModificador("Admin");
        
        return usuarioRepository.save(usuario);
    }
    
    /**
     * Elimina un usuario del sistema
     * @param id ID del usuario a eliminar
     * @throws RuntimeException Si el usuario no existe
     */
    @Transactional
    public void eliminarUsuario(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}
