package com.tf.tf_daw_aym.util;

import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.service.SessionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Helper para verificar permisos de menú según el rol del usuario
 */
@Component
public class MenuPermissionHelper {
    
    @Autowired
    private SessionService sessionService;
    
    /**
     * Verifica si el usuario actual tiene permiso para ver una opción del menú
     * @param session La sesión HTTP
     * @param opcionMenu El nombre de la opción del menú
     * @return true si el usuario tiene permiso, false en caso contrario
     */
    public boolean tienePermiso(HttpSession session, String opcionMenu) {
        String rolUsuario = sessionService.obtenerRolUsuario(session);
        
        // Normalizar el nombre del rol a mayúsculas
        rolUsuario = rolUsuario != null ? rolUsuario.toUpperCase() : "VISITANTE";
        
        // Si no hay usuario logueado, se trata como VISITANTE (que tiene permisos de Usuario según requerimiento)
        boolean esVisitante = rolUsuario.equals("VISITANTE");
        boolean esUsuario = esVisitante || 
                           rolUsuario.equals("USUARIO") || 
                           rolUsuario.equals("CLIENTE");
        boolean esAdministrador = rolUsuario.equals("ADMINISTRADOR") || 
                                 rolUsuario.equals("ADMIN");
        
        // Mapeo de opciones del menú según la tabla proporcionada
        switch (opcionMenu.toUpperCase()) {
            case "INICIO":
            case "CONTACTO":
            case "LOGIN":
                // Todos pueden ver estas opciones
                return true;
                
            case "KIT":
            case "PRODUCTOS":
            case "CREAR_EVENTO":
            case "MIS_EVENTOS":
                // Usuarios (incluyendo visitantes) y Administradores pueden ver estas opciones
                return esUsuario || esAdministrador;
                
            case "MI_CUENTA":
                // Solo usuarios CLIENTE logueados pueden ver esta opción
                return !esVisitante && rolUsuario.equals("CLIENTE");
                
            case "CATEGORIAS":
            case "STOCK":
            case "GESTION_USUARIO":
            case "ROLES":
            case "ENTREGAS":
            case "DEVOLUCIONES":
                // Solo Administradores pueden ver estas opciones
                return esAdministrador;
                
            default:
                return false;
        }
    }
    
    /**
     * Verifica si el usuario actual es administrador
     * @param session La sesión HTTP
     * @return true si es administrador, false en caso contrario
     */
    public boolean esAdministrador(HttpSession session) {
        String rolUsuario = sessionService.obtenerRolUsuario(session);
        return rolUsuario.equals("ADMINISTRADOR") || rolUsuario.equals("ADMIN");
    }
    
    /**
     * Verifica si el usuario actual es administrador o editor
     * @param session La sesión HTTP
     * @return true si es administrador o editor, false en caso contrario
     */
    public boolean esAdministradorOEditor(HttpSession session) {
        String rolUsuario = sessionService.obtenerRolUsuario(session);
        return rolUsuario.equals("ADMINISTRADOR") || rolUsuario.equals("ADMIN") || rolUsuario.equals("EDITOR");
    }
    
    /**
     * Verifica si el usuario actual está logueado
     * @param session La sesión HTTP
     * @return true si está logueado, false en caso contrario
     */
    public boolean estaLogueado(HttpSession session) {
        return sessionService.hayUsuarioLogueado(session);
    }
    
    /**
     * Obtiene el nombre del rol del usuario actual
     * @param session La sesión HTTP
     * @return El nombre del rol o "VISITANTE" si no hay usuario logueado
     */
    public String obtenerRolUsuario(HttpSession session) {
        return sessionService.obtenerRolUsuario(session);
    }
}

