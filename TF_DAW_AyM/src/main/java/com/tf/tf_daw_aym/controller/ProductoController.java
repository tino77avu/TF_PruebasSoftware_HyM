package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.entity.Categoria;
import com.tf.tf_daw_aym.repository.CategoriaRepository;
import com.tf.tf_daw_aym.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
public class ProductoController {

    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private CategoriaRepository categoriaRepository;

    /**
     * Muestra el formulario de registro de productos
     * @param model Modelo para pasar datos a la vista
     * @return Vista del formulario de registro de productos
     */
    @GetMapping("/registro-producto-nuevo")
    public String mostrarFormularioRegistro(Model model) {
        try {
            // Obtener categorías de forma simple y directa
            List<Categoria> categorias = categoriaRepository.findAll();
            
            // Agregar al modelo
            model.addAttribute("categorias", categorias);
            model.addAttribute("totalCategorias", categorias.size());
            
            return "registro-producto";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
            model.addAttribute("categorias", new ArrayList<>());
            return "registro-producto";
        }
    }

    /**
     * Procesa el formulario de registro de productos
     * @param nombre Nombre del producto
     * @param descripcion Descripción del producto
     * @param stockTotal Stock total
     * @param stockMinimo Stock mínimo
     * @param categoriaID ID de la categoría
     * @param activo Estado del producto
     * @param ra RedirectAttributes para mensajes
     * @return Redirección a la página de productos o al formulario
     */
    @PostMapping("/registro-producto-nuevo")
    public String procesarRegistroProducto(@RequestParam("nombre") String nombre,
                                         @RequestParam("descripcion") String descripcion,
                                         @RequestParam("stockTotal") Integer stockTotal,
                                         @RequestParam("stockMinimo") Integer stockMinimo,
                                         @RequestParam("categoriaID") Integer categoriaID,
                                         @RequestParam("activo") String activo,
                                         @RequestParam("precio") Double precio,
                                         @RequestParam(value = "imagen", required = false) MultipartFile imagen,
                                         RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (nombre == null || nombre.isBlank()) {
                ra.addFlashAttribute("error", "El nombre del producto es obligatorio.");
                return "redirect:/registro-producto-nuevo";
            }
            if (descripcion == null || descripcion.isBlank()) {
                ra.addFlashAttribute("error", "La descripción del producto es obligatoria.");
                return "redirect:/registro-producto-nuevo";
            }
            if (stockTotal == null || stockTotal < 0) {
                ra.addFlashAttribute("error", "El stock total debe ser un número positivo.");
                return "redirect:/registro-producto-nuevo";
            }
            if (stockMinimo == null || stockMinimo < 0) {
                ra.addFlashAttribute("error", "El stock mínimo debe ser un número positivo.");
                return "redirect:/registro-producto-nuevo";
            }
            if (stockMinimo > stockTotal) {
                ra.addFlashAttribute("error", "El stock mínimo no puede ser mayor al stock total.");
                return "redirect:/registro-producto-nuevo";
            }
            if (categoriaID == null) {
                ra.addFlashAttribute("error", "Debe seleccionar una categoría.");
                return "redirect:/registro-producto-nuevo";
            }
            if (activo == null || activo.isBlank()) {
                ra.addFlashAttribute("error", "Debe seleccionar el estado del producto.");
                return "redirect:/registro-producto-nuevo";
            }
            if (precio == null || precio < 0) {
                ra.addFlashAttribute("error", "El precio debe ser un número positivo.");
                return "redirect:/registro-producto-nuevo";
            }

            // Convertir string a boolean
            Boolean estadoActivo = "Activo".equals(activo);

            // Manejar la imagen si se proporcionó
            String imagenUrl = null;
            if (imagen != null && !imagen.isEmpty()) {
                // Validar tamaño del archivo (10MB máximo)
                if (imagen.getSize() > 10 * 1024 * 1024) { // 10MB en bytes
                    ra.addFlashAttribute("error", "La imagen es demasiado grande. El tamaño máximo permitido es 10MB.");
                    return "redirect:/registro-producto-nuevo";
                }
                
                // Validar tipo de archivo
                String contentType = imagen.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    ra.addFlashAttribute("error", "El archivo debe ser una imagen válida (JPG, PNG, GIF).");
                    return "redirect:/registro-producto-nuevo";
                }
                
                try {
                    // Crear directorio de imágenes si no existe
                    String uploadDir = "src/main/resources/static/images/productos";
                    Path uploadPath = Paths.get(uploadDir).toAbsolutePath();
                    
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }

                    // Generar nombre único para el archivo
                    String originalFilename = imagen.getOriginalFilename();
                    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                    String uniqueFilename = UUID.randomUUID().toString() + extension;
                    
                    // Guardar el archivo
                    Path filePath = uploadPath.resolve(uniqueFilename);
                    Files.copy(imagen.getInputStream(), filePath);
                    
                    // URL relativa para la base de datos
                    imagenUrl = "/images/productos/" + uniqueFilename;
                    
                } catch (IOException e) {
                    ra.addFlashAttribute("error", "Error al guardar la imagen. Por favor, inténtalo de nuevo.");
                    return "redirect:/registro-producto-nuevo";
                }
            }

            // Registrar producto
            Producto nuevoProducto = productoService.registrarProducto(
                nombre,
                descripcion,
                stockTotal,
                stockMinimo,
                categoriaID,
                estadoActivo,
                precio,
                imagenUrl
            );


            ra.addFlashAttribute("msg", "¡Producto registrado con éxito!");
            return "redirect:/registro-producto-nuevo";

        } catch (IllegalArgumentException e) {
            // Error de validación
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/registro-producto-nuevo";
        } catch (Exception e) {
            // Error inesperado
            ra.addFlashAttribute("error", "Error interno del servidor. Por favor, inténtalo de nuevo.");
            return "redirect:/registro-producto-nuevo";
        }
    }

    /**
     * Muestra la lista de productos
     * @param model Modelo para pasar datos a la vista
     * @return Vista de la lista de productos
     */
    @GetMapping("/productos-lista")
    public String listarProductos(Model model) {
        try {
            List<Producto> productos = productoService.obtenerTodosLosProductos();
            List<Categoria> categorias = categoriaRepository.findAll();
            
            model.addAttribute("productos", productos);
            model.addAttribute("categorias", categorias);
            return "productos";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar la lista de productos");
            return "productos";
        }
    }
    
    @PostMapping("/productos-lista/bloquear/{id}")
    @ResponseBody
    public ResponseEntity<?> bloquearProducto(@PathVariable Long id) {
        try {
            Producto producto = productoService.bloquearProducto(id);
            return ResponseEntity.ok().body("Producto bloqueado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al bloquear producto: " + e.getMessage());
        }
    }
    
    @PostMapping("/productos-lista/activar/{id}")
    @ResponseBody
    public ResponseEntity<?> activarProducto(@PathVariable Long id) {
        try {
            Producto producto = productoService.activarProducto(id);
            return ResponseEntity.ok().body("Producto activado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al activar producto: " + e.getMessage());
        }
    }
    
    @GetMapping("/productos-lista/eliminar/{id}")
    public String mostrarConfirmacionEliminar(@PathVariable Long id, Model model) {
        try {
            Optional<Producto> productoOpt = productoService.buscarPorId(id);
            if (productoOpt.isPresent()) {
                model.addAttribute("producto", productoOpt.get());
            } else {
                model.addAttribute("error", "Producto no encontrado");
            }
            return "eliminar-producto";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los datos del producto: " + e.getMessage());
            return "eliminar-producto";
        }
    }
    
    @PostMapping("/productos-lista/eliminar/{id}")
    public String procesarEliminarProducto(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Optional<Producto> productoOpt = productoService.buscarPorId(id);
            if (productoOpt.isEmpty()) {
                ra.addFlashAttribute("error", "Producto no encontrado");
                return "redirect:/productos-lista";
            }
            
            Producto producto = productoOpt.get();
            String nombreProducto = producto.getNombre();
            
            productoService.eliminarProducto(id);
            
            ra.addFlashAttribute("msg", "Producto \"" + nombreProducto + "\" eliminado exitosamente");
            return "redirect:/productos-lista";
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar el producto: " + e.getMessage());
            return "redirect:/productos-lista";
        }
    }
    
    @GetMapping("/productos-lista/modificar/{id}")
    public String mostrarFormularioModificar(@PathVariable Long id, Model model) {
        try {
            Optional<Producto> productoOpt = productoService.buscarPorId(id);
            if (productoOpt.isPresent()) {
                model.addAttribute("producto", productoOpt.get());
                
                // Cargar categorías para el select
                List<Categoria> categorias = categoriaRepository.findAll();
                model.addAttribute("categorias", categorias);
            } else {
                model.addAttribute("error", "Producto no encontrado");
            }
            return "modificar-producto";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los datos del producto: " + e.getMessage());
            return "modificar-producto";
        }
    }
    
    @PostMapping("/productos-lista/modificar/{id}")
    public String procesarModificarProducto(@PathVariable Long id,
                                           @RequestParam("nombre") String nombre,
                                           @RequestParam("descripcion") String descripcion,
                                           @RequestParam("categoriaID") Integer categoriaID,
                                           @RequestParam("stockTotal") Integer stockTotal,
                                           @RequestParam("stockMinimo") Integer stockMinimo,
                                           @RequestParam("precio") Double precio,
                                           @RequestParam(value = "activo", defaultValue = "false") Boolean activo,
                                           @RequestParam(value = "imagen", required = false) MultipartFile imagen,
                                           RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (nombre == null || nombre.isBlank()) {
                ra.addFlashAttribute("error", "El nombre del producto es obligatorio.");
                return "redirect:/productos-lista/modificar/" + id;
            }
            if (descripcion == null || descripcion.isBlank()) {
                ra.addFlashAttribute("error", "La descripción del producto es obligatoria.");
                return "redirect:/productos-lista/modificar/" + id;
            }
            
            Optional<Producto> productoOpt = productoService.buscarPorId(id);
            if (productoOpt.isEmpty()) {
                ra.addFlashAttribute("error", "Producto no encontrado");
                return "redirect:/productos-lista";
            }
            
            Producto producto = productoOpt.get();
            
            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setStockTotal(stockTotal);
            producto.setStockMinimo(stockMinimo);
            producto.setPrecio(precio);
            producto.setActivo(activo);
            
            // Actualizar categoría si cambió
            Optional<Categoria> categoriaOpt = categoriaRepository.findById(categoriaID);
            if (categoriaOpt.isPresent()) {
                producto.setCategoria(categoriaOpt.get());
            }
            
            // Manejar imagen si se subió una nueva
            if (imagen != null && !imagen.isEmpty()) {
                try {
                    // Validar tamaño de imagen (10MB)
                    if (imagen.getSize() > 10 * 1024 * 1024) {
                        ra.addFlashAttribute("error", "La imagen no debe superar los 10MB.");
                        return "redirect:/productos-lista/modificar/" + id;
                    }
                    
                    // Validar tipo de archivo
                    String contentType = imagen.getContentType();
                    if (contentType == null || !contentType.startsWith("image/")) {
                        ra.addFlashAttribute("error", "El archivo debe ser una imagen válida.");
                        return "redirect:/productos-lista/modificar/" + id;
                    }
                    
                    // Crear directorio de imágenes si no existe
                    String uploadDir = "src/main/resources/static/images/productos";
                    Path uploadPath = Paths.get(uploadDir).toAbsolutePath();
                    
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }

                    // Generar nombre único para el archivo
                    String originalFilename = imagen.getOriginalFilename();
                    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                    String uniqueFilename = UUID.randomUUID().toString() + extension;
                    
                    // Guardar el archivo
                    Path filePath = uploadPath.resolve(uniqueFilename);
                    Files.copy(imagen.getInputStream(), filePath);
                    
                    // URL relativa para la base de datos
                    String imagenUrl = "/images/productos/" + uniqueFilename;
                    producto.setImagenUrl(imagenUrl);
                    
                } catch (IOException e) {
                    ra.addFlashAttribute("error", "Error al guardar la imagen. Por favor, inténtalo de nuevo.");
                    return "redirect:/productos-lista/modificar/" + id;
                }
            }
            
            producto.setUsuarioModificador("Admin");
            producto.setFechaActualizacion(java.time.LocalDateTime.now());
            
            productoService.actualizarProducto(producto);
            
            ra.addFlashAttribute("msg", "Producto \"" + nombre + "\" actualizado exitosamente");
            return "redirect:/productos-lista";
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al modificar el producto: " + e.getMessage());
            return "redirect:/productos-lista/modificar/" + id;
        }
    }
}
