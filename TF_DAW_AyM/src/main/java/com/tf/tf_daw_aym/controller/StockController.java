package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.entity.InventarioMovimiento;
import com.tf.tf_daw_aym.service.InventarioMovimientoService;
import com.tf.tf_daw_aym.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/stock")
public class StockController {
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private InventarioMovimientoService inventarioMovimientoService;
    
    /**
     * Muestra la página de mantenimiento de stock
     * @param model Modelo para pasar datos a la vista
     * @return Vista del formulario de stock
     */
    @GetMapping
    public String mostrarFormularioStock(Model model) {
        try {
            // Obtener todos los productos activos
            List<Producto> productos = productoService.obtenerProductosActivos();
            model.addAttribute("productos", productos);
            return "stock";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar los productos: " + e.getMessage());
            model.addAttribute("productos", List.of());
            return "stock";
        }
    }
    
    /**
     * Obtiene la información de un producto por su ID (para AJAX)
     * @param productoID ID del producto
     * @return Información del producto en JSON
     */
    @GetMapping("/producto/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerProducto(@PathVariable("id") Long productoID) {
        Map<String, Object> response = new HashMap<>();
        try {
            Producto producto = productoService.buscarPorId(productoID)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            
            response.put("success", true);
            response.put("productoID", producto.getProductoID());
            response.put("nombre", producto.getNombre());
            response.put("imagenUrl", producto.getImagenUrl() != null ? producto.getImagenUrl() : "");
            response.put("stockTotal", producto.getStockTotal());
            response.put("precio", producto.getPrecio());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Procesa el movimiento de inventario
     * @param productoID ID del producto
     * @param tipo Tipo de movimiento
     * @param cantidad Cantidad del movimiento
     * @param observaciones Observaciones
     * @param ra RedirectAttributes para mensajes
     * @return Redirección a la página de stock
     */
    @PostMapping("/procesar")
    public String procesarMovimiento(@RequestParam("productoID") Long productoID,
                                    @RequestParam("tipo") String tipo,
                                    @RequestParam("cantidad") Integer cantidad,
                                    @RequestParam(value = "observaciones", required = false) String observaciones,
                                    RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (productoID == null) {
                ra.addFlashAttribute("error", "Debe seleccionar un producto.");
                return "redirect:/stock";
            }
            if (tipo == null || tipo.isBlank()) {
                ra.addFlashAttribute("error", "Debe seleccionar un tipo de movimiento.");
                return "redirect:/stock";
            }
            if (cantidad == null || cantidad <= 0) {
                ra.addFlashAttribute("error", "La cantidad debe ser mayor a cero.");
                return "redirect:/stock";
            }
            
            // Convertir el tipo de String a Enum
            InventarioMovimiento.Tipo tipoMovimiento;
            try {
                tipoMovimiento = InventarioMovimiento.Tipo.valueOf(tipo);
            } catch (IllegalArgumentException e) {
                ra.addFlashAttribute("error", "Tipo de movimiento inválido.");
                return "redirect:/stock";
            }
            
            // Obtener el producto para mostrar su nombre en el mensaje
            Producto producto = productoService.buscarPorId(productoID)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            
            // Registrar el movimiento (usuarioID = 1 por defecto, puedes ajustarlo según tu lógica)
            inventarioMovimientoService.registrarMovimiento(
                productoID,
                tipoMovimiento,
                cantidad,
                1, // UsuarioID por defecto
                observaciones != null ? observaciones : ""
            );
            
            ra.addFlashAttribute("msg", "Movimiento de stock registrado exitosamente para el producto: " + producto.getNombre());
            return "redirect:/stock";
            
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/stock";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al procesar el movimiento: " + e.getMessage());
            return "redirect:/stock";
        }
    }
}

