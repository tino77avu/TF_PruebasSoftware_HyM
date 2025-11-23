package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpSession;

@Service
public class SessionService {
    
    private static final String SESSION_USER_KEY = "usuarioLogueado";
    
    @Autowired
    private UsuarioService usuarioService;
    
    /**
     * Guarda el usuario en la sesión
     * @param session La sesión HTTP
     * @param usuario El usuario a guardar
     */
    public void guardarUsuarioEnSesion(HttpSession session, Usuario usuario) {
        session.setAttribute(SESSION_USER_KEY, usuario);
    }
    
    /**
     * Obtiene el usuario de la sesión
     * @param session La sesión HTTP
     * @return El usuario de la sesión o null si no hay usuario logueado
     */
    public Usuario obtenerUsuarioDeSesion(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object usuarioObj = session.getAttribute(SESSION_USER_KEY);
        if (usuarioObj instanceof Usuario) {
            // Recargar el usuario desde la BD para obtener datos actualizados
            Usuario usuario = (Usuario) usuarioObj;
            return usuarioService.buscarPorId(usuario.getUsuarioID())
                    .orElse(null);
        }
        return null;
    }
    
    /**
     * Elimina el usuario de la sesión
     * @param session La sesión HTTP
     */
    public void eliminarUsuarioDeSesion(HttpSession session) {
        if (session != null) {
            session.removeAttribute(SESSION_USER_KEY);
        }
    }
    
    /**
     * Verifica si hay un usuario logueado
     * @param session La sesión HTTP
     * @return true si hay un usuario logueado, false en caso contrario
     */
    public boolean hayUsuarioLogueado(HttpSession session) {
        return obtenerUsuarioDeSesion(session) != null;
    }
    
    /**
     * Obtiene el nombre del rol del usuario actual, o "VISITANTE" si no hay usuario logueado
     * @param session La sesión HTTP
     * @return El nombre del rol o "VISITANTE"
     */
    public String obtenerRolUsuario(HttpSession session) {
        Usuario usuario = obtenerUsuarioDeSesion(session);
        if (usuario == null || usuario.getRol() == null) {
            return "VISITANTE";
        }
        return usuario.getRol().getNombre().toUpperCase();
    }
}

