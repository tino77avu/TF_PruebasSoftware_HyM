package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.Categoria;
import com.tf.tf_daw_aym.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/categoria")
public class CategoriaController {
    
    @Autowired
    private CategoriaService categoriaService;
    
    @GetMapping
    public String categoria(Model model) {
        List<Categoria> categorias = categoriaService.obtenerTodasLasCategorias();
        model.addAttribute("categorias", categorias);
        return "categoria";
    }
    
    @GetMapping("/registro-categoria")
    public String mostrarFormularioRegistro() {
        return "registro-categoria";
    }
    
    @PostMapping("/registro-categoria")
    public String procesarRegistroCategoria(@RequestParam("nombre") String nombre,
                                          @RequestParam("descripcion") String descripcion,
                                          @RequestParam(value = "estado", defaultValue = "ACTIVO") String estado,
                                          @RequestParam(value = "usuarioCreador", defaultValue = "admin") String usuarioCreador,
                                          RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (nombre == null || nombre.isBlank()) {
                ra.addFlashAttribute("error", "El nombre de la categoría es obligatorio.");
                return "redirect:/categoria/registro-categoria";
            }
            if (descripcion == null || descripcion.isBlank()) {
                ra.addFlashAttribute("error", "La descripción de la categoría es obligatoria.");
                return "redirect:/categoria/registro-categoria";
            }
            if (estado == null || estado.isBlank()) {
                ra.addFlashAttribute("error", "Debe seleccionar el estado de la categoría.");
                return "redirect:/categoria/registro-categoria";
            }
            
            Categoria nuevaCategoria = categoriaService.crearNuevaCategoria(nombre, descripcion, estado, usuarioCreador);
            ra.addFlashAttribute("msg", "Categoría \"" + nombre + "\" agregada exitosamente.");
            return "redirect:/categoria";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/categoria/registro-categoria";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al agregar la categoría: " + e.getMessage());
            return "redirect:/categoria/registro-categoria";
        }
    }
    
    @PostMapping("/agregar")
    @ResponseBody
    public ResponseEntity<?> agregarCategoria(@RequestParam("nombre") String nombre,
                                             @RequestParam("descripcion") String descripcion,
                                             @RequestParam(value = "estado", defaultValue = "ACTIVO") String estado,
                                             @RequestParam(value = "usuarioCreador", defaultValue = "admin") String usuarioCreador) {
        try {
            Categoria nuevaCategoria = categoriaService.crearNuevaCategoria(nombre, descripcion, estado, usuarioCreador);
            return ResponseEntity.ok().body("Categoría agregada exitosamente con ID: " + nuevaCategoria.getCategoriaID());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al agregar categoría: " + e.getMessage());
        }
    }
    
    @GetMapping("/listar")
    @ResponseBody
    public ResponseEntity<List<Categoria>> listarCategorias() {
        List<Categoria> categorias = categoriaService.obtenerTodasLasCategorias();
        return ResponseEntity.ok(categorias);
    }
    
    /**
     * Muestra la página de confirmación para eliminar una categoría
     * @param id ID de la categoría a eliminar
     * @param model Modelo para pasar datos a la vista
     * @return Vista de confirmación de eliminación
     */
    @GetMapping("/eliminar/{id}")
    public String mostrarConfirmacionEliminar(@PathVariable Integer id, Model model) {
        try {
            java.util.Optional<Categoria> categoriaOpt = categoriaService.obtenerCategoriaPorId(id);
            if (categoriaOpt.isPresent()) {
                model.addAttribute("categoria", categoriaOpt.get());
            } else {
                model.addAttribute("error", "Categoría no encontrada");
            }
            return "eliminar-categoria";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los datos de la categoría: " + e.getMessage());
            return "eliminar-categoria";
        }
    }
    
    /**
     * Procesa la eliminación de una categoría
     * @param id ID de la categoría a eliminar
     * @param ra RedirectAttributes para mensajes
     * @return Redirección a la lista de categorías
     */
    @PostMapping("/eliminar/{id}")
    public String procesarEliminarCategoria(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            java.util.Optional<Categoria> categoriaOpt = categoriaService.obtenerCategoriaPorId(id);
            if (categoriaOpt.isEmpty()) {
                ra.addFlashAttribute("error", "Categoría no encontrada");
                return "redirect:/categoria";
            }
            
            Categoria categoria = categoriaOpt.get();
            String nombreCategoria = categoria.getNombre();
            
            // Eliminar la categoría
            categoriaService.eliminarCategoria(id);
            
            ra.addFlashAttribute("msg", "Categoría \"" + nombreCategoria + "\" eliminada exitosamente");
            return "redirect:/categoria";
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar la categoría: " + e.getMessage());
            return "redirect:/categoria";
        }
    }
    
    @PostMapping("/actualizar")
    @ResponseBody
    public ResponseEntity<?> actualizarCategoria(@RequestParam("id") Integer id,
                                                @RequestParam("nombre") String nombre,
                                                @RequestParam("descripcion") String descripcion,
                                                @RequestParam("estado") String estado) {
        try {
            Categoria categoria = categoriaService.obtenerCategoriaPorId(id).orElse(null);
            if (categoria == null) {
                return ResponseEntity.badRequest().body("Categoría no encontrada");
            }
            
            categoria.setNombre(nombre);
            categoria.setDescripcion(descripcion);
            // Sincronizar ambos campos: Activo y Estado
            categoria.setActivo(estado.equals("ACTIVO"));
            categoria.setEstado(estado.equals("ACTIVO") ? Categoria.Estado.ACTIVO : Categoria.Estado.INACTIVO);
            
            categoriaService.actualizarCategoria(categoria);
            return ResponseEntity.ok().body("Categoría actualizada exitosamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar categoría: " + e.getMessage());
        }
    }
    
    @PostMapping("/bloquear/{id}")
    @ResponseBody
    public ResponseEntity<?> bloquearCategoria(@PathVariable Integer id) {
        try {
            Categoria categoria = categoriaService.bloquearCategoria(id);
            return ResponseEntity.ok().body("Categoría bloqueada exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al bloquear categoría: " + e.getMessage());
        }
    }
    
    @PostMapping("/activar/{id}")
    @ResponseBody
    public ResponseEntity<?> activarCategoria(@PathVariable Integer id) {
        try {
            Categoria categoria = categoriaService.activarCategoria(id);
            return ResponseEntity.ok().body("Categoría activada exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al activar categoría: " + e.getMessage());
        }
    }
    
    /**
     * Muestra el formulario para modificar una categoría
     * @param id ID de la categoría a modificar
     * @param model Modelo para pasar datos a la vista
     * @return Vista de modificación
     */
    @GetMapping("/modificar/{id}")
    public String mostrarFormularioModificar(@PathVariable Integer id, Model model) {
        try {
            java.util.Optional<Categoria> categoriaOpt = categoriaService.obtenerCategoriaPorId(id);
            if (categoriaOpt.isPresent()) {
                model.addAttribute("categoria", categoriaOpt.get());
            } else {
                model.addAttribute("error", "Categoría no encontrada");
            }
            return "modificar-categoria";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los datos de la categoría: " + e.getMessage());
            return "modificar-categoria";
        }
    }
    
    /**
     * Procesa la modificación de una categoría
     * @param id ID de la categoría a modificar
     * @param nombre Nuevo nombre de la categoría
     * @param descripcion Nueva descripción
     * @param estado Nuevo estado
     * @param ra RedirectAttributes para mensajes
     * @return Redirección a la lista de categorías
     */
    @PostMapping("/modificar/{id}")
    public String procesarModificarCategoria(@PathVariable Integer id,
                                            @RequestParam("nombre") String nombre,
                                            @RequestParam("descripcion") String descripcion,
                                            @RequestParam("estado") String estado,
                                            RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (nombre == null || nombre.isBlank()) {
                ra.addFlashAttribute("error", "El nombre de la categoría es obligatorio.");
                return "redirect:/categoria/modificar/" + id;
            }
            if (descripcion == null || descripcion.isBlank()) {
                ra.addFlashAttribute("error", "La descripción de la categoría es obligatoria.");
                return "redirect:/categoria/modificar/" + id;
            }
            if (estado == null || estado.isBlank()) {
                ra.addFlashAttribute("error", "Debe seleccionar el estado de la categoría.");
                return "redirect:/categoria/modificar/" + id;
            }
            
            // Obtener la categoría existente
            java.util.Optional<Categoria> categoriaOpt = categoriaService.obtenerCategoriaPorId(id);
            if (categoriaOpt.isEmpty()) {
                ra.addFlashAttribute("error", "Categoría no encontrada");
                return "redirect:/categoria";
            }
            
            Categoria categoria = categoriaOpt.get();
            
            // Actualizar los campos
            categoria.setNombre(nombre);
            categoria.setDescripcion(descripcion);
            
            // Sincronizar ambos campos: Activo y Estado
            boolean esActivo = estado.equals("ACTIVO");
            categoria.setActivo(esActivo);
            categoria.setEstado(esActivo ? Categoria.Estado.ACTIVO : Categoria.Estado.INACTIVO);
            categoria.setUsuarioModificador("Admin");
            
            // Guardar los cambios
            categoriaService.actualizarCategoria(categoria);
            
            ra.addFlashAttribute("msg", "Categoría \"" + nombre + "\" actualizada exitosamente");
            return "redirect:/categoria";
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al modificar la categoría: " + e.getMessage());
            return "redirect:/categoria/modificar/" + id;
        }
    }
}
