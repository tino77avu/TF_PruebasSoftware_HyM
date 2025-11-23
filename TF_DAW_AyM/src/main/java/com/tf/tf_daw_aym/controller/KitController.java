package com.tf.tf_daw_aym.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tf.tf_daw_aym.entity.Categoria;
import com.tf.tf_daw_aym.entity.KitProducto;
import com.tf.tf_daw_aym.entity.KitProductoView;
import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.model.KitDetalleDto;
import com.tf.tf_daw_aym.model.KitDetalleRequest;
import com.tf.tf_daw_aym.service.CategoriaService;
import com.tf.tf_daw_aym.service.KitService;
import com.tf.tf_daw_aym.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class KitController {

    @Autowired
    private KitService kitService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ProductoService productoService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/kit")
    public String mostrarKits(Model model) {
        List<KitProductoView> kits = kitService.obtenerKits();
        model.addAttribute("kits", kits);
        model.addAttribute("categorias", kitService.obtenerCategoriasDisponibles(kits));
        model.addAttribute("totalKits", kits != null ? kits.size() : 0);
        BigDecimal promedio = kitService.calcularMontoPromedio(kits);
        model.addAttribute("precioPromedio", promedio);
        model.addAttribute("estadoKits", kitService.obtenerEstadosKits(kits));
        return "kit";
    }

    @GetMapping("/kit/registro")
    public String mostrarFormularioKit(Model model) {
        if (!model.containsAttribute("valores")) {
            model.addAttribute("valores", new HashMap<String, Object>());
        }
        if (!model.containsAttribute("errores")) {
            model.addAttribute("errores", null);
        }
        if (!model.containsAttribute("detallesJson")) {
            model.addAttribute("detallesJson", "[]");
        }
        cargarListas(model);
        return "kit-nuevo";
    }

    @PostMapping("/kit/registro")
    public String procesarRegistroKit(@RequestParam("nombre") String nombre,
                                      @RequestParam("descripcion") String descripcion,
                                      @RequestParam("categoriaId") Integer categoriaId,
                                      @RequestParam(value = "descuentoPct", required = false) String descuentoPctStr,
                                      @RequestParam(value = "activo", required = false) String activoStr,
                                      @RequestParam(value = "detallesJson", required = false) String detallesJson,
                                      @RequestParam(value = "imagen", required = false) MultipartFile imagen,
                                      RedirectAttributes ra,
                                      Model model) {

        Map<String, String> errores = new HashMap<>();
        Map<String, Object> valores = new HashMap<>();
        valores.put("nombre", nombre);
        valores.put("descripcion", descripcion);
        valores.put("categoriaId", categoriaId);
        valores.put("descuentoPct", descuentoPctStr);
        valores.put("activo", StringUtils.hasText(activoStr) ? activoStr : "false");
        valores.put("detallesJson", detallesJson);

        if (!StringUtils.hasText(nombre)) {
            errores.put("nombre", "El nombre es obligatorio.");
        }
        if (!StringUtils.hasText(descripcion)) {
            errores.put("descripcion", "La descripción es obligatoria.");
        }
        if (categoriaId == null || categoriaId <= 0) {
            errores.put("categoriaId", "Selecciona una categoría válida.");
        }

        BigDecimal descuentoPct = BigDecimal.ZERO;
        if (StringUtils.hasText(descuentoPctStr)) {
            try {
                descuentoPct = new BigDecimal(descuentoPctStr.replace(",", "."));
                if (descuentoPct.compareTo(BigDecimal.ZERO) < 0 || descuentoPct.compareTo(new BigDecimal("100")) > 0) {
                    errores.put("descuentoPct", "El descuento debe estar entre 0% y 100%.");
                }
            } catch (NumberFormatException ex) {
                errores.put("descuentoPct", "El descuento debe ser un número válido.");
            }
        }

        boolean activo = true;
        if (StringUtils.hasText(activoStr)) {
            if (!activoStr.equalsIgnoreCase("true") && !activoStr.equalsIgnoreCase("false")) {
                errores.put("activo", "Selecciona un estado válido.");
            }
            activo = activoStr.equalsIgnoreCase("true");
        }
        List<KitDetalleRequest> detalles = null;
        if (!StringUtils.hasText(detallesJson)) {
            errores.put("detalles", "Debes agregar al menos un producto al kit.");
        } else {
            try {
                detalles = objectMapper.readValue(detallesJson, new TypeReference<List<KitDetalleRequest>>() {});
                if (detalles == null || detalles.isEmpty()) {
                    errores.put("detalles", "Debes agregar al menos un producto al kit.");
                }
            } catch (Exception e) {
                errores.put("detalles", "No se pudo interpretar el detalle de productos.");
            }
        }

        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            model.addAttribute("valores", valores);
            model.addAttribute("detallesJson", StringUtils.hasText(detallesJson) ? detallesJson : "[]");
            cargarListas(model);
            return "kit-nuevo";
        }

        try {
            KitProducto nuevoKit = kitService.crearKit(
                nombre.trim(),
                descripcion.trim(),
                categoriaId,
                descuentoPct,
                activo,
                imagen,
                detalles
            );
            String codigoGenerado = nuevoKit != null ? nuevoKit.getCodigo() : null;
            if (codigoGenerado != null) {
                ra.addFlashAttribute("msg", "Kit registrado con éxito. Código generado: " + codigoGenerado + ".");
            } else {
                ra.addFlashAttribute("msg", "Kit registrado con éxito.");
            }
            return "redirect:/kit";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            String mensaje = ex.getMessage() != null ? ex.getMessage() : "Error al registrar el kit.";
            String mensajeLower = mensaje.toLowerCase();
            if (mensajeLower.contains("categoría")) {
                errores.put("categoriaId", mensaje);
            } else if (mensajeLower.contains("producto")) {
                errores.put("detalles", mensaje);
            } else if (mensajeLower.contains("imagen")) {
                errores.put("general", mensaje);
            } else {
                errores.put("general", mensaje);
            }
        } catch (Exception ex) {
            errores.put("general", "Ocurrió un error al registrar el kit. Inténtalo nuevamente.");
        }

        model.addAttribute("errores", errores);
        model.addAttribute("valores", valores);
        model.addAttribute("activo", activo);
        model.addAttribute("detallesJson", StringUtils.hasText(detallesJson) ? detallesJson : "[]");
        cargarListas(model);
        return "kit-nuevo";
    }

    private void cargarListas(Model model) {
        List<Categoria> categorias = categoriaService.obtenerTodasLasCategorias();
        List<Producto> productos = productoService.obtenerProductosActivos();
        model.addAttribute("categorias", categorias);
        model.addAttribute("productos", productos);
        try {
            List<Map<String, Object>> productosDto = productos.stream().map(producto -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", producto.getProductoID());
                map.put("nombre", producto.getNombre());
                map.put("precio", producto.getPrecio() != null ? producto.getPrecio() : 0.0);
                return map;
            }).toList();
            model.addAttribute("productosJson", objectMapper.writeValueAsString(productosDto));
        } catch (Exception e) {
            model.addAttribute("productosJson", "[]");
        }
    }

    @GetMapping("/kit/detalle/{id}")
    @ResponseBody
    public ResponseEntity<?> obtenerDetalleKit(@PathVariable("id") Integer id) {
        try {
            KitDetalleDto detalle = kitService.obtenerDetalleKit(id);
            return ResponseEntity.ok(detalle);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("mensaje", "No se pudo obtener el detalle del kit."));
        }
    }

    @PostMapping("/kit/{id}/toggle-activo")
    @ResponseBody
    public ResponseEntity<?> cambiarEstadoKit(@PathVariable("id") Integer id,
                                             @RequestParam("activo") boolean activo) {
        try {
            boolean nuevoEstado = kitService.cambiarEstadoKit(id, activo);
            return ResponseEntity.ok(Map.of(
                "exito", true,
                "activo", nuevoEstado,
                "mensaje", nuevoEstado ? "Kit activado correctamente." : "Kit bloqueado correctamente."
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                "exito", false,
                "mensaje", ex.getMessage()
            ));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                "exito", false,
                "mensaje", ex.getMessage()
            ));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of(
                "exito", false,
                "mensaje", "Ocurrió un error al cambiar el estado del kit."
            ));
        }
    }
}
