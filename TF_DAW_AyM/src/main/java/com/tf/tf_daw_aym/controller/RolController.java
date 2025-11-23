package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.Rol;
import com.tf.tf_daw_aym.service.RolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/roles")
public class RolController {
    
    @Autowired
    private RolService rolService;
    
    @GetMapping
    public String roles(Model model) {
        List<Rol> roles = rolService.obtenerTodosLosRoles();
        model.addAttribute("roles", roles);
        return "roles";
    }
    
    @GetMapping("/registro-rol")
    public String mostrarFormularioRegistro() {
        return "registro-rol";
    }
    
    @PostMapping("/registro-rol")
    public String procesarRegistroRol(@RequestParam("nombre") String nombre,
                                      @RequestParam("descripcion") String descripcion,
                                      @RequestParam(value = "estado", defaultValue = "ACTIVO") String estado,
                                      RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (nombre == null || nombre.isBlank()) {
                ra.addFlashAttribute("error", "El nombre del rol es obligatorio.");
                return "redirect:/roles/registro-rol";
            }
            if (descripcion == null || descripcion.isBlank()) {
                ra.addFlashAttribute("error", "La descripción del rol es obligatoria.");
                return "redirect:/roles/registro-rol";
            }
            if (estado == null || estado.isBlank()) {
                ra.addFlashAttribute("error", "Debe seleccionar el estado del rol.");
                return "redirect:/roles/registro-rol";
            }
            
            Rol nuevoRol = rolService.crearNuevoRol(nombre, descripcion, estado);
            ra.addFlashAttribute("msg", "Rol \"" + nombre + "\" agregado exitosamente.");
            return "redirect:/roles";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/roles/registro-rol";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al agregar el rol: " + e.getMessage());
            return "redirect:/roles/registro-rol";
        }
    }
    
    @GetMapping("/eliminar/{id}")
    public String mostrarConfirmacionEliminar(@PathVariable Integer id, Model model) {
        try {
            java.util.Optional<Rol> rolOpt = rolService.obtenerRolPorId(id);
            if (rolOpt.isPresent()) {
                model.addAttribute("rol", rolOpt.get());
            } else {
                model.addAttribute("error", "Rol no encontrado");
            }
            return "eliminar-rol";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los datos del rol: " + e.getMessage());
            return "eliminar-rol";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    public String procesarEliminarRol(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            java.util.Optional<Rol> rolOpt = rolService.obtenerRolPorId(id);
            if (rolOpt.isEmpty()) {
                ra.addFlashAttribute("error", "Rol no encontrado");
                return "redirect:/roles";
            }
            
            Rol rol = rolOpt.get();
            String nombreRol = rol.getNombre();
            
            rolService.eliminarRol(id);
            
            ra.addFlashAttribute("msg", "Rol \"" + nombreRol + "\" eliminado exitosamente");
            return "redirect:/roles";
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar el rol: " + e.getMessage());
            return "redirect:/roles";
        }
    }
    
    @PostMapping("/bloquear/{id}")
    @ResponseBody
    public ResponseEntity<?> bloquearRol(@PathVariable Integer id) {
        try {
            Rol rol = rolService.bloquearRol(id);
            return ResponseEntity.ok().body("Rol bloqueado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al bloquear rol: " + e.getMessage());
        }
    }
    
    @PostMapping("/activar/{id}")
    @ResponseBody
    public ResponseEntity<?> activarRol(@PathVariable Integer id) {
        try {
            Rol rol = rolService.activarRol(id);
            return ResponseEntity.ok().body("Rol activado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al activar rol: " + e.getMessage());
        }
    }
    
    @GetMapping("/modificar/{id}")
    public String mostrarFormularioModificar(@PathVariable Integer id, Model model) {
        try {
            java.util.Optional<Rol> rolOpt = rolService.obtenerRolPorId(id);
            if (rolOpt.isPresent()) {
                model.addAttribute("rol", rolOpt.get());
            } else {
                model.addAttribute("error", "Rol no encontrado");
            }
            return "modificar-rol";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los datos del rol: " + e.getMessage());
            return "modificar-rol";
        }
    }
    
    @PostMapping("/modificar/{id}")
    public String procesarModificarRol(@PathVariable Integer id,
                                       @RequestParam("nombre") String nombre,
                                       @RequestParam("descripcion") String descripcion,
                                       @RequestParam("estado") String estado,
                                       RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (nombre == null || nombre.isBlank()) {
                ra.addFlashAttribute("error", "El nombre del rol es obligatorio.");
                return "redirect:/roles/modificar/" + id;
            }
            if (descripcion == null || descripcion.isBlank()) {
                ra.addFlashAttribute("error", "La descripción del rol es obligatoria.");
                return "redirect:/roles/modificar/" + id;
            }
            if (estado == null || estado.isBlank()) {
                ra.addFlashAttribute("error", "Debe seleccionar el estado del rol.");
                return "redirect:/roles/modificar/" + id;
            }
            
            java.util.Optional<Rol> rolOpt = rolService.obtenerRolPorId(id);
            if (rolOpt.isEmpty()) {
                ra.addFlashAttribute("error", "Rol no encontrado");
                return "redirect:/roles";
            }
            
            Rol rol = rolOpt.get();
            
            rol.setNombre(nombre);
            rol.setDescripcion(descripcion);
            rol.setActivo(estado.equals("ACTIVO") ? Rol.Estado.ACTIVO : Rol.Estado.INACTIVO);
            
            rolService.actualizarRol(rol);
            
            ra.addFlashAttribute("msg", "Rol \"" + nombre + "\" actualizado exitosamente");
            return "redirect:/roles";
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al modificar el rol: " + e.getMessage());
            return "redirect:/roles/modificar/" + id;
        }
    }
}

