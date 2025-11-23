package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.entity.Reserva;
import com.tf.tf_daw_aym.entity.ReservaDetalle;
import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.repository.EventoCalificacionRepository;
import com.tf.tf_daw_aym.repository.ProductoRepository;
import com.tf.tf_daw_aym.repository.ReservaDetalleRepository;
import com.tf.tf_daw_aym.service.ReservaService;
import com.tf.tf_daw_aym.service.SessionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private SessionService sessionService;
    
    @Autowired
    private ReservaService reservaService;
    
    @Autowired
    private EventoCalificacionRepository eventoCalificacionRepository;
    
    @Autowired
    private ReservaDetalleRepository reservaDetalleRepository;
    
    @Autowired
    private ProductoRepository productoRepository;

    @GetMapping("/")
    public String root() {
        return "redirect:/AyMDesigner";
    }

    @GetMapping("/AyMDesigner")
    public String inicio() {
        return "index"; // templates/index.html
    }

    @GetMapping("/articulos")
    public String articulos() {
        return "redirect:/kit";
    }

    @GetMapping("/productos")
    public String productos() {
        return "redirect:/productos-lista";
    }

    @GetMapping("/servicios")
    public String servicios() {
        return "servicios";
    }

    @GetMapping("/mi-cuenta")
    public String miCuenta(Model model, HttpSession session) {
        // Obtener el usuario logueado
        Usuario usuarioLogueado = sessionService.obtenerUsuarioDeSesion(session);
        String rolUsuario = sessionService.obtenerRolUsuario(session);
        
        // Verificar que el usuario esté logueado y sea CLIENTE
        if (usuarioLogueado == null || !"CLIENTE".equalsIgnoreCase(rolUsuario)) {
            return "redirect:/login";
        }
        
        // Obtener las reservas del cliente
        List<Reserva> todasLasReservas = reservaService.listarTodasLasReservas();
        List<Reserva> reservasCliente = todasLasReservas.stream()
            .filter(r -> r.getUsuarioID() != null && r.getUsuarioID().equals(usuarioLogueado.getUsuarioID()))
            .collect(Collectors.toList());
        
        // Calcular el promedio de estrellas de calificación del usuario
        List<com.tf.tf_daw_aym.entity.EventoCalificacion> calificaciones = 
            eventoCalificacionRepository.findByUsuarioID(usuarioLogueado.getUsuarioID());
        Double promedioEstrellas = null;
        if (calificaciones != null && !calificaciones.isEmpty()) {
            promedioEstrellas = calificaciones.stream()
                .mapToInt(c -> c.getEstrellas() != null ? c.getEstrellas() : 0)
                .average()
                .orElse(0.0);
        }
        
        // Obtener los productos más comprados/usados por el cliente
        List<Map<String, Object>> productosFavoritos = new ArrayList<>();
        if (!reservasCliente.isEmpty()) {
            // Obtener todos los IDs de reservas del cliente
            List<Integer> reservaIDs = reservasCliente.stream()
                .map(Reserva::getReservaID)
                .collect(Collectors.toList());
            
            // Obtener todos los detalles de las reservas del cliente
            List<ReservaDetalle> todosLosDetalles = new ArrayList<>();
            for (Integer reservaID : reservaIDs) {
                List<ReservaDetalle> detalles = reservaDetalleRepository.findByReservaID(reservaID);
                todosLosDetalles.addAll(detalles);
            }
            
            // Agrupar por productoID y sumar las cantidades
            Map<Long, Integer> productosCantidad = todosLosDetalles.stream()
                .collect(Collectors.groupingBy(
                    ReservaDetalle::getProductoID,
                    Collectors.summingInt(ReservaDetalle::getCantidad)
                ));
            
            // Ordenar por cantidad (descendente) y tomar los top 4
            List<Map.Entry<Long, Integer>> productosOrdenados = productosCantidad.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(4)
                .collect(Collectors.toList());
            
            // Obtener información de cada producto
            for (Map.Entry<Long, Integer> entry : productosOrdenados) {
                Long productoID = entry.getKey();
                Integer cantidadTotal = entry.getValue();
                
                Optional<Producto> productoOpt = productoRepository.findById(productoID);
                if (productoOpt.isPresent()) {
                    Producto producto = productoOpt.get();
                    Map<String, Object> productoInfo = new HashMap<>();
                    productoInfo.put("productoID", producto.getProductoID());
                    productoInfo.put("nombre", producto.getNombre());
                    productoInfo.put("precio", producto.getPrecio());
                    productoInfo.put("imagenUrl", producto.getImagenUrl());
                    productoInfo.put("cantidadTotal", cantidadTotal);
                    productosFavoritos.add(productoInfo);
                }
            }
        }
        
        // Agregar datos al modelo
        model.addAttribute("usuario", usuarioLogueado);
        model.addAttribute("reservas", reservasCliente);
        model.addAttribute("totalReservas", reservasCliente.size());
        model.addAttribute("promedioEstrellas", promedioEstrellas);
        model.addAttribute("productosFavoritos", productosFavoritos);
        
        return "mi-cuenta";
    }

    // IMPORTANTE: aquí NO debe existir @GetMapping("/contacto")
    // ni @GetMapping("/login") duplicado con otros controladores.
}
