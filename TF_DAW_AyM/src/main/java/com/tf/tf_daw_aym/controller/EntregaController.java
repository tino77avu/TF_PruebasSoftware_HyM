package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.EnvioReserva;
import com.tf.tf_daw_aym.entity.Reserva;
import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.repository.UsuarioRepository;
import com.tf.tf_daw_aym.service.EnvioReservaService;
import com.tf.tf_daw_aym.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class EntregaController {

    @Autowired
    private EnvioReservaService envioReservaService;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private SessionService sessionService;

    /**
     * Muestra la página principal de entregas
     * @param model Modelo para pasar datos a la vista
     * @return Vista de la lista de entregas
     */
    @GetMapping("/entregas")
    public String listarEntregas(Model model) {
        // Obtener todos los envíos de tipo ENVIO (todos los estados)
        List<EnvioReserva> envios = envioReservaService.obtenerTodosLosEnvios();
        
        // Obtener IDs de reservas únicos
        List<Integer> reservaIDs = envios.stream()
            .map(EnvioReserva::getReservaID)
            .distinct()
            .collect(Collectors.toList());
        
        // Obtener reservas y crear mapa
        Map<Integer, Reserva> reservasMap = envioReservaService.obtenerReservasPorIDs(reservaIDs);
        
        // Crear mapa de ClienteID -> NombreCompleto
        Map<Integer, String> nombresClientes = reservasMap.values().stream()
            .filter(r -> r.getClienteID() != null)
            .collect(Collectors.toMap(
                Reserva::getClienteID,
                r -> {
                    Optional<Usuario> usuario = usuarioRepository.findById(r.getClienteID());
                    return usuario.map(Usuario::getNombreCompleto).orElse("N/A");
                },
                (existing, replacement) -> existing
            ));
        
        model.addAttribute("envios", envios);
        model.addAttribute("reservasMap", reservasMap);
        model.addAttribute("nombresClientes", nombresClientes);
        
        return "entregas";
    }

    /**
     * Muestra el formulario para registrar una nueva entrega
     * @param model Modelo para pasar datos a la vista
     * @return Vista del formulario de registro de entregas
     */
    @GetMapping("/registro-entrega")
    public String mostrarFormularioRegistro(Model model) {
        return "registro-entrega";
    }

    /**
     * Procesa el formulario de registro de entregas
     * @param cliente Nombre del cliente
     * @param producto Producto a entregar
     * @param direccion Dirección de entrega
     * @param telefono Teléfono del cliente
     * @param ra RedirectAttributes para mensajes
     * @return Redirección a la página de entregas
     */
    @PostMapping("/registro-entrega")
    public String procesarRegistroEntrega(@RequestParam("cliente") String cliente,
                                        @RequestParam("producto") String producto,
                                        @RequestParam("direccion") String direccion,
                                        @RequestParam("telefono") String telefono,
                                        RedirectAttributes ra) {
        try {
            // Validaciones básicas
            if (cliente == null || cliente.isBlank()) {
                ra.addFlashAttribute("error", "El nombre del cliente es obligatorio.");
                return "redirect:/registro-entrega";
            }
            if (producto == null || producto.isBlank()) {
                ra.addFlashAttribute("error", "El producto es obligatorio.");
                return "redirect:/registro-entrega";
            }
            if (direccion == null || direccion.isBlank()) {
                ra.addFlashAttribute("error", "La dirección es obligatoria.");
                return "redirect:/registro-entrega";
            }

            // Aquí se guardaría en la base de datos
            // Por ahora solo mostramos mensaje de éxito
            
            ra.addFlashAttribute("msg", "¡Entrega registrada con éxito!");
            return "redirect:/entregas";

        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error interno del servidor. Por favor, inténtalo de nuevo.");
            return "redirect:/registro-entrega";
        }
    }
    
    /**
     * Cancela un envío y regresa los productos al stock
     * @param envioID ID del envío
     * @param session Sesión HTTP para obtener el usuario
     * @return Respuesta JSON
     */
    @PostMapping("/entregas/cancelar/{id}")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<?> cancelarEnvio(@PathVariable("id") Integer envioID, HttpSession session) {
        try {
            Usuario usuario = sessionService.obtenerUsuarioDeSesion(session);
            if (usuario == null) {
                return ResponseEntity.badRequest().body("Usuario no autenticado");
            }
            
            envioReservaService.cancelarEnvio(envioID, usuario.getUsuarioID());
            return ResponseEntity.ok().body("Envío cancelado exitosamente. Los productos han sido regresados al stock.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error al cancelar el envío: " + e.getMessage());
        }
    }
    
    /**
     * Cambia el estado de un envío a PROGRAMADO
     * @param envioID ID del envío
     * @return Respuesta JSON
     */
    @PostMapping("/entregas/programar/{id}")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<?> programarEnvio(@PathVariable("id") Integer envioID) {
        try {
            envioReservaService.cambiarEstadoEnvio(envioID, EnvioReserva.EstadoEnvio.PROGRAMADO);
            return ResponseEntity.ok().body("Envío programado exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error al programar el envío: " + e.getMessage());
        }
    }
    
    /**
     * Cambia el estado de un envío a EN_CAMINO
     * @param envioID ID del envío
     * @return Respuesta JSON
     */
    @PostMapping("/entregas/en-camino/{id}")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<?> enviarEnCamino(@PathVariable("id") Integer envioID) {
        try {
            envioReservaService.cambiarEstadoEnvio(envioID, EnvioReserva.EstadoEnvio.EN_CAMINO);
            return ResponseEntity.ok().body("Envío marcado como 'En Camino' exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error al cambiar el estado del envío: " + e.getMessage());
        }
    }
    
    /**
     * Cambia el estado de un envío a PENDIENTE
     * @param envioID ID del envío
     * @return Respuesta JSON
     */
    @PostMapping("/entregas/pendiente/{id}")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<?> regresarAPendiente(@PathVariable("id") Integer envioID) {
        try {
            envioReservaService.cambiarEstadoEnvio(envioID, EnvioReserva.EstadoEnvio.PENDIENTE);
            return ResponseEntity.ok().body("Envío regresado a pendiente exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error al cambiar el estado del envío: " + e.getMessage());
        }
    }
    
    /**
     * Cambia el estado de un envío a ENTREGADO
     * @param envioID ID del envío
     * @return Respuesta JSON
     */
    @PostMapping("/entregas/entregado/{id}")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<?> marcarComoEntregado(@PathVariable("id") Integer envioID) {
        try {
            envioReservaService.cambiarEstadoEnvio(envioID, EnvioReserva.EstadoEnvio.ENTREGADO);
            return ResponseEntity.ok().body("Envío marcado como entregado exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error al cambiar el estado del envío: " + e.getMessage());
        }
    }
    
    /**
     * Muestra la página principal de devoluciones
     * @param model Modelo para pasar datos a la vista
     * @return Vista de la lista de devoluciones
     */
    @GetMapping("/devoluciones")
    public String listarDevoluciones(Model model) {
        // Obtener envíos entregados de tipo ENVIO
        List<EnvioReserva> envios = envioReservaService.obtenerEnviosEntregados();
        
        // Obtener IDs de reservas únicos
        List<Integer> reservaIDs = envios.stream()
            .map(EnvioReserva::getReservaID)
            .distinct()
            .collect(Collectors.toList());
        
        // Obtener reservas y crear mapa
        Map<Integer, Reserva> reservasMap = envioReservaService.obtenerReservasPorIDs(reservaIDs);
        
        // Crear mapa de ClienteID -> NombreCompleto
        Map<Integer, String> nombresClientes = reservasMap.values().stream()
            .filter(r -> r.getClienteID() != null)
            .collect(Collectors.toMap(
                Reserva::getClienteID,
                r -> {
                    Optional<Usuario> usuario = usuarioRepository.findById(r.getClienteID());
                    return usuario.map(Usuario::getNombreCompleto).orElse("N/A");
                },
                (existing, replacement) -> existing
            ));
        
        model.addAttribute("envios", envios);
        model.addAttribute("reservasMap", reservasMap);
        model.addAttribute("nombresClientes", nombresClientes);
        
        return "devoluciones";
    }
    
    /**
     * Procesa la devolución de mercadería de un envío entregado
     * @param envioID ID del envío
     * @param session Sesión HTTP para obtener el usuario
     * @return Respuesta JSON
     */
    @PostMapping("/devoluciones/procesar/{id}")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<?> procesarDevolucion(@PathVariable("id") Integer envioID, HttpSession session) {
        try {
            Usuario usuario = sessionService.obtenerUsuarioDeSesion(session);
            if (usuario == null) {
                return ResponseEntity.badRequest().body("Usuario no autenticado");
            }
            
            envioReservaService.procesarDevolucionMercaderia(envioID, usuario.getUsuarioID());
            return ResponseEntity.ok().body("Devolución procesada exitosamente. Los productos han sido regresados al stock.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error al procesar la devolución: " + e.getMessage());
        }
    }

}
