package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.entity.Rol;
import com.tf.tf_daw_aym.service.UsuarioService;
import com.tf.tf_daw_aym.service.RolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private RolService rolService;

    /**
     * Muestra la página de usuarios con la lista de todos los usuarios registrados
     * @param model Modelo para pasar datos a la vista
     * @return Vista de usuarios
     */
    @GetMapping("/usuarios")
    public String mostrarUsuarios(Model model) {
        try {
            // Obtener todos los usuarios
            List<Usuario> usuarios = usuarioService.obtenerInformacionBasicaUsuarios();
            
            // Agregar datos al modelo
            model.addAttribute("usuarios", usuarios);
            model.addAttribute("totalUsuarios", usuarios.size());
            
            // Contar usuarios por estado
            long usuariosActivos = usuarios.stream()
                .filter(u -> u.getEstado() == Usuario.Estado.ACTIVO)
                .count();
            long usuariosInactivos = usuarios.stream()
                .filter(u -> u.getEstado() == Usuario.Estado.INACTIVO)
                .count();
            long usuariosBloqueados = usuarios.stream()
                .filter(u -> u.getEstado() == Usuario.Estado.BLOQUEADO)
                .count();
            
            model.addAttribute("usuariosActivos", usuariosActivos);
            model.addAttribute("usuariosInactivos", usuariosInactivos);
            model.addAttribute("usuariosBloqueados", usuariosBloqueados);
            
            // Contar usuarios por rol (usando el nombre del rol de la relación)
            long admins = usuarios.stream()
                .filter(u -> u.getRol() != null && "ADMIN".equals(u.getRol().getNombre()))
                .count();
            long editores = usuarios.stream()
                .filter(u -> u.getRol() != null && "EDITOR".equals(u.getRol().getNombre()))
                .count();
            long clientes = usuarios.stream()
                .filter(u -> u.getRol() != null && "CLIENTE".equals(u.getRol().getNombre()))
                .count();
            
            model.addAttribute("admins", admins);
            model.addAttribute("editores", editores);
            model.addAttribute("clientes", clientes);
            
            return "usuarios";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar la lista de usuarios");
            return "usuarios";
        }
    }

    /**
     * Muestra el formulario para agregar un nuevo usuario
     * @param model Modelo para pasar datos a la vista
     * @return Vista del formulario de agregar usuario
     */
    @GetMapping("/usuarios/agregar")
    public String mostrarFormularioAgregar(Model model) {
        // Agregar los roles disponibles desde la base de datos
        List<Rol> roles = rolService.obtenerTodosLosRoles();
        model.addAttribute("roles", roles);
        return "agregar-usuario";
    }

    /**
     * Procesa el formulario de agregar usuario
     * @param nombre Nombre completo del usuario
     * @param correo Correo electrónico
     * @param password Contraseña
     * @param confirmPassword Confirmación de contraseña
     * @param rol Rol del usuario
     * @param ra RedirectAttributes para mensajes
     * @return Redirección a la lista de usuarios
     */
    @PostMapping("/usuarios/agregar")
    public String procesarAgregarUsuario(@RequestParam("nombre") String nombre,
                                       @RequestParam("correo") String correo,
                                       @RequestParam(value = "celular", required = false) String celular,
                                       @RequestParam("password") String password,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       @RequestParam("rol") String rol,
                                       RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (nombre == null || nombre.isBlank()) {
                ra.addFlashAttribute("error", "El nombre es obligatorio.");
                return "redirect:/usuarios/agregar";
            }
            if (correo == null || correo.isBlank()) {
                ra.addFlashAttribute("error", "El correo es obligatorio.");
                return "redirect:/usuarios/agregar";
            }
            if (password == null || password.isBlank()) {
                ra.addFlashAttribute("error", "La contraseña es obligatoria.");
                return "redirect:/usuarios/agregar";
            }
            if (!password.equals(confirmPassword)) {
                ra.addFlashAttribute("error", "Las contraseñas no coinciden.");
                return "redirect:/usuarios/agregar";
            }
            if (password.length() < 6) {
                ra.addFlashAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
                return "redirect:/usuarios/agregar";
            }
            if (rol == null || rol.isBlank()) {
                ra.addFlashAttribute("error", "El rol es obligatorio.");
                return "redirect:/usuarios/agregar";
            }

            // Validar formato de email
            if (!correo.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                ra.addFlashAttribute("error", "El formato del correo electrónico no es válido.");
                return "redirect:/usuarios/agregar";
            }

            // Registrar usuario con rol específico
            Integer rolId = Integer.parseInt(rol);
            Usuario nuevoUsuario = usuarioService.registrarUsuarioConRol(
                nombre,
                correo,
                password,
                rolId
            );

            ra.addFlashAttribute("msg", "¡Usuario agregado con éxito!");
            return "redirect:/usuarios";

        } catch (IllegalArgumentException e) {
            // El correo ya existe
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/usuarios/agregar";
        } catch (Exception e) {
            // Error inesperado
            ra.addFlashAttribute("error", "Error interno del servidor. Por favor, inténtalo de nuevo.");
            return "redirect:/usuarios/agregar";
        }
    }
    
    @PostMapping("/usuarios/bloquear/{id}")
    @ResponseBody
    public ResponseEntity<?> bloquearUsuario(@PathVariable Integer id) {
        try {
            Usuario usuario = usuarioService.bloquearUsuario(id);
            return ResponseEntity.ok().body("Usuario bloqueado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al bloquear usuario: " + e.getMessage());
        }
    }
    
    @PostMapping("/usuarios/activar/{id}")
    @ResponseBody
    public ResponseEntity<?> activarUsuario(@PathVariable Integer id) {
        try {
            Usuario usuario = usuarioService.activarUsuario(id);
            return ResponseEntity.ok().body("Usuario activado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al activar usuario: " + e.getMessage());
        }
    }
    
    /**
     * Muestra la página de confirmación para eliminar un usuario
     * @param id ID del usuario a eliminar
     * @param model Modelo para pasar datos a la vista
     * @return Vista de confirmación de eliminación
     */
    @GetMapping("/usuarios/eliminar/{id}")
    public String mostrarConfirmacionEliminar(@PathVariable Integer id, Model model) {
        try {
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorId(id);
            if (usuarioOpt.isPresent()) {
                model.addAttribute("usuario", usuarioOpt.get());
            } else {
                model.addAttribute("error", "Usuario no encontrado");
            }
            return "eliminar-usuario";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los datos del usuario: " + e.getMessage());
            return "eliminar-usuario";
        }
    }
    
    /**
     * Procesa la eliminación de un usuario
     * @param id ID del usuario a eliminar
     * @param ra RedirectAttributes para mensajes
     * @return Redirección a la lista de usuarios
     */
    @PostMapping("/usuarios/eliminar/{id}")
    public String procesarEliminarUsuario(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorId(id);
            if (usuarioOpt.isEmpty()) {
                ra.addFlashAttribute("error", "Usuario no encontrado");
                return "redirect:/usuarios";
            }
            
            Usuario usuario = usuarioOpt.get();
            String nombreUsuario = usuario.getNombreCompleto();
            
            // Eliminar el usuario
            usuarioService.eliminarUsuario(id);
            
            ra.addFlashAttribute("msg", "Usuario \"" + nombreUsuario + "\" eliminado exitosamente");
            return "redirect:/usuarios";
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar el usuario: " + e.getMessage());
            return "redirect:/usuarios";
        }
    }
}
