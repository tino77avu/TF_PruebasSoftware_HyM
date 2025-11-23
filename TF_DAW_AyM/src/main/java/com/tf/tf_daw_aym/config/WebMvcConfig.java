package com.tf.tf_daw_aym.config;

import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.service.SessionService;
import com.tf.tf_daw_aym.util.MenuPermissionHelper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class WebMvcConfig {
    
    @Autowired
    private SessionService sessionService;
    
    @Autowired
    private MenuPermissionHelper menuPermissionHelper;
    
    /**
     * Agrega información del usuario y permisos a todas las vistas
     */
    @ModelAttribute
    public void addAttributes(Model model, HttpSession session) {
        Usuario usuario = sessionService.obtenerUsuarioDeSesion(session);
        String rolUsuario = sessionService.obtenerRolUsuario(session);
        
        // Formatear el nombre del rol para mostrarlo de manera más amigable
        String rolFormateado = formatearRol(rolUsuario);
        
        model.addAttribute("usuarioLogueado", usuario);
        model.addAttribute("rolUsuario", rolFormateado);
        model.addAttribute("estaLogueado", usuario != null);
        model.addAttribute("esAdministrador", menuPermissionHelper.esAdministrador(session));
        model.addAttribute("esAdministradorOEditor", menuPermissionHelper.esAdministradorOEditor(session));
        
        // Agregar permisos de menú
        model.addAttribute("puedeVerKit", menuPermissionHelper.tienePermiso(session, "KIT"));
        model.addAttribute("puedeVerProductos", menuPermissionHelper.tienePermiso(session, "PRODUCTOS"));
        model.addAttribute("puedeVerCategorias", menuPermissionHelper.tienePermiso(session, "CATEGORIAS"));
        model.addAttribute("puedeVerStock", menuPermissionHelper.tienePermiso(session, "STOCK"));
        model.addAttribute("puedeVerCrearEvento", menuPermissionHelper.tienePermiso(session, "CREAR_EVENTO"));
        model.addAttribute("puedeVerMisEventos", menuPermissionHelper.tienePermiso(session, "MIS_EVENTOS"));
        model.addAttribute("puedeVerGestionUsuario", menuPermissionHelper.tienePermiso(session, "GESTION_USUARIO"));
        model.addAttribute("puedeVerRoles", menuPermissionHelper.tienePermiso(session, "ROLES"));
        model.addAttribute("puedeVerMiCuenta", menuPermissionHelper.tienePermiso(session, "MI_CUENTA"));
        model.addAttribute("puedeVerEntregas", menuPermissionHelper.tienePermiso(session, "ENTREGAS"));
        model.addAttribute("puedeVerDevoluciones", menuPermissionHelper.tienePermiso(session, "DEVOLUCIONES"));
    }
    
    /**
     * Formatea el nombre del rol para mostrarlo de manera más amigable
     * @param rol El nombre del rol en mayúsculas
     * @return El rol formateado
     */
    private String formatearRol(String rol) {
        if (rol == null || rol.isEmpty() || rol.equals("VISITANTE")) {
            return "Invitado";
        }
        
        // Convertir a formato título (primera letra mayúscula, resto minúsculas)
        String rolFormateado = rol.toLowerCase();
        
        // Mapear nombres de roles a versiones más amigables
        switch (rol.toUpperCase()) {
            case "ADMINISTRADOR":
            case "ADMIN":
                return "Administrador";
            case "CLIENTE":
                return "Cliente";
            case "USUARIO":
                return "Usuario";
            default:
                // Capitalizar primera letra
                return rolFormateado.substring(0, 1).toUpperCase() + rolFormateado.substring(1);
        }
    }
}

