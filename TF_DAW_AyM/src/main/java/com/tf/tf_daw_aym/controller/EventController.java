package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.repository.UsuarioRepository;
import com.tf.tf_daw_aym.repository.ProductoRepository;
import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.service.EventService;
import com.tf.tf_daw_aym.service.ReservaService;
import com.tf.tf_daw_aym.service.ReservaPagoService;
import com.tf.tf_daw_aym.entity.ReservaPago;
import com.tf.tf_daw_aym.model.EventoResumen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import com.tf.tf_daw_aym.entity.Reserva;
import com.tf.tf_daw_aym.entity.ReservaDetalle;
import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.entity.Producto;

@Controller
public class EventController {

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private ProductoRepository productoRepository;

        @Autowired
        private EventService eventService;
        
        @Autowired
        private ReservaService reservaService;
        
        @Autowired
        private ReservaPagoService reservaPagoService;
        
        @Autowired
        private com.tf.tf_daw_aym.service.InventarioMovimientoService inventarioMovimientoService;
        
        @Autowired
        private com.tf.tf_daw_aym.service.SessionService sessionService;
        
        @Autowired
        private com.tf.tf_daw_aym.repository.EnvioReservaRepository envioReservaRepository;
        
        @Autowired
        private com.tf.tf_daw_aym.repository.EventoCalificacionRepository eventoCalificacionRepository;

    // ========= LISTADO DE EVENTOS =========
    @GetMapping("/eventos")
    public String listarEventos(@RequestParam(name = "cliente", required = false) String cliente,
                                @RequestParam(name = "fecha", required = false)
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                @RequestParam(name = "estado", required = false) String estado,
                                Model model,
                                jakarta.servlet.http.HttpSession session) {
        // Obtener el usuario de la sesión
        Usuario usuarioLogueado = sessionService.obtenerUsuarioDeSesion(session);
        String rolUsuario = sessionService.obtenerRolUsuario(session);
        boolean esCliente = "CLIENTE".equalsIgnoreCase(rolUsuario);
        
        // Obtener todas las reservas
        List<Reserva> todasLasReservas = reservaService.listarTodasLasReservas();
        
        // Si el usuario es CLIENTE, filtrar solo sus reservas
        // El filtro debe ser: UsuarioID de la reserva = UsuarioID del usuario logueado
        if (esCliente && usuarioLogueado != null) {
            todasLasReservas = todasLasReservas.stream()
                .filter(r -> r.getUsuarioID() != null && r.getUsuarioID().equals(usuarioLogueado.getUsuarioID()))
                .collect(Collectors.toList());
        }
        
        // Filtrar reservas
        List<Reserva> reservasFiltradas = todasLasReservas.stream()
            .filter(r -> {
                if (cliente != null && !cliente.isBlank()) {
                    Optional<Usuario> usuario = usuarioRepository.findById(r.getClienteID());
                    if (usuario.isEmpty() || !usuario.get().getNombreCompleto().equalsIgnoreCase(cliente)) {
                        return false;
                    }
                }
                if (fecha != null && r.getFechaEntrega() != null) {
                    if (!r.getFechaEntrega().toLocalDate().equals(fecha)) {
                        return false;
                    }
                }
                if (estado != null && !estado.isBlank()) {
                    if (r.getEstado() == null || !r.getEstado().equalsIgnoreCase(estado)) {
                        return false;
                    }
                }
                return true;
            })
            .collect(Collectors.toList());
        
        // Obtener lista de clientes únicos para el filtro
        // Si es CLIENTE, solo mostrar su propio nombre
        List<String> clientes;
        if (esCliente && usuarioLogueado != null) {
            clientes = List.of(usuarioLogueado.getNombreCompleto());
        } else {
            clientes = todasLasReservas.stream()
                .map(r -> {
                    Optional<Usuario> usuario = usuarioRepository.findById(r.getClienteID());
                    return usuario.map(Usuario::getNombreCompleto).orElse(null);
                })
                .filter(nombre -> nombre != null && !nombre.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        }
        
        // Obtener lista de estados únicos
        List<String> estados = todasLasReservas.stream()
            .map(Reserva::getEstado)
            .filter(e -> e != null && !e.isBlank())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        
        // Calcular monto total
        double montoTotal = reservasFiltradas.stream()
            .mapToDouble(r -> r.getMontoTotal() != null ? r.getMontoTotal().doubleValue() : 0.0)
            .sum();
        
        // Crear un mapa de ClienteID -> NombreCompleto para uso en la vista
        Map<Integer, String> nombresClientes = todasLasReservas.stream()
            .filter(r -> r.getClienteID() != null)
            .collect(Collectors.toMap(
                Reserva::getClienteID,
                r -> {
                    Optional<Usuario> usuario = usuarioRepository.findById(r.getClienteID());
                    return usuario.map(Usuario::getNombreCompleto).orElse("N/A");
                },
                (existing, replacement) -> existing
            ));
        
        // Crear un mapa de ReservaID -> puedeCalificar (verificar si está PAGADO y tiene EnvioReserva ENTREGADO)
        Map<Integer, Boolean> puedeCalificarMap = reservasFiltradas.stream()
            .collect(Collectors.toMap(
                Reserva::getReservaID,
                r -> {
                    // Verificar que la reserva esté PAGADA
                    if (!"PAGADO".equalsIgnoreCase(r.getEstado())) {
                        return false;
                    }
                    // Verificar que tenga un EnvioReserva con TipoEnvio=ENVIO y EstadoEnvio=ENTREGADO
                    List<com.tf.tf_daw_aym.entity.EnvioReserva> envios = envioReservaRepository.findAll().stream()
                        .filter(e -> e.getReservaID().equals(r.getReservaID()))
                        .filter(e -> e.getTipoEnvio() == com.tf.tf_daw_aym.entity.EnvioReserva.TipoEnvio.ENVIO)
                        .filter(e -> e.getEstadoEnvio() == com.tf.tf_daw_aym.entity.EnvioReserva.EstadoEnvio.ENTREGADO)
                        .collect(Collectors.toList());
                    return !envios.isEmpty();
                }
            ));
        
        // Crear un mapa de ReservaID -> calificacion del usuario logueado
        Map<Integer, com.tf.tf_daw_aym.entity.EventoCalificacion> calificacionMap = new HashMap<>();
        if (usuarioLogueado != null) {
            for (Reserva r : reservasFiltradas) {
                Optional<com.tf.tf_daw_aym.entity.EventoCalificacion> calificacion = 
                    eventoCalificacionRepository.findByUsuarioIDAndReservaID(usuarioLogueado.getUsuarioID(), r.getReservaID());
                if (calificacion.isPresent()) {
                    calificacionMap.put(r.getReservaID(), calificacion.get());
                }
            }
        }
        
        // Crear un mapa de ReservaID -> EstadoEnvio (obtener el estado del envío de tipo ENVIO)
        Map<Integer, com.tf.tf_daw_aym.entity.EnvioReserva.EstadoEnvio> estadoEnvioMap = new HashMap<>();
        for (Reserva r : reservasFiltradas) {
            List<com.tf.tf_daw_aym.entity.EnvioReserva> envios = envioReservaRepository.findAll().stream()
                .filter(e -> e.getReservaID().equals(r.getReservaID()))
                .filter(e -> e.getTipoEnvio() == com.tf.tf_daw_aym.entity.EnvioReserva.TipoEnvio.ENVIO)
                .collect(Collectors.toList());
            
            // Si hay envíos, tomar el primero (o el más reciente si hay múltiples)
            if (!envios.isEmpty()) {
                estadoEnvioMap.put(r.getReservaID(), envios.get(0).getEstadoEnvio());
            }
        }
        
        model.addAttribute("reservas", reservasFiltradas);
        model.addAttribute("nombresClientes", nombresClientes);
        model.addAttribute("clientes", clientes);
        model.addAttribute("estados", estados);
        model.addAttribute("clienteFiltro", cliente);
        model.addAttribute("fechaFiltro", fecha);
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("totalEventos", reservasFiltradas.size());
        model.addAttribute("montoTotal", montoTotal);
        model.addAttribute("puedeCalificarMap", puedeCalificarMap);
        model.addAttribute("calificacionMap", calificacionMap);
        model.addAttribute("estadoEnvioMap", estadoEnvioMap);
        return "ver-eventos";
    }
    
    /**
     * Endpoint AJAX para obtener los detalles de una reserva
     * @param reservaID ID de la reserva
     * @return Detalles de la reserva en JSON
     */
    @GetMapping("/api/reserva-detalle/{reservaID}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerDetalleReserva(@PathVariable Integer reservaID,
                                                                      jakarta.servlet.http.HttpSession session) {
        try {
            Optional<Reserva> reservaOpt = reservaService.obtenerReservaPorId(reservaID);
            if (reservaOpt.isEmpty()) {
                Map<String, Object> noEncontrado = new HashMap<>();
                noEncontrado.put("encontrado", false);
                return ResponseEntity.ok(noEncontrado);
            }
            
            Reserva reserva = reservaOpt.get();
            List<ReservaDetalle> detalles = reservaService.obtenerDetallesReserva(reservaID);
            
            // Obtener nombre del cliente
            String nombreCliente = "N/A";
            if (reserva.getClienteID() != null) {
                Optional<Usuario> usuario = usuarioRepository.findById(reserva.getClienteID());
                if (usuario.isPresent()) {
                    nombreCliente = usuario.get().getNombreCompleto();
                }
            }
            
            // Construir lista de detalles con nombres de productos
            List<Map<String, Object>> detallesConProductos = detalles.stream()
                .map(detalle -> {
                    String nombreProducto = "N/A";
                    Optional<Producto> producto = productoRepository.findById(detalle.getProductoID());
                    if (producto.isPresent()) {
                        nombreProducto = producto.get().getNombre();
                    }
                    
                    Map<String, Object> detalleMap = new HashMap<>();
                    detalleMap.put("productoNombre", nombreProducto);
                    detalleMap.put("cantidad", detalle.getCantidad());
                    detalleMap.put("precioUnitario", detalle.getPrecioUnitario() != null ? detalle.getPrecioUnitario() : java.math.BigDecimal.ZERO);
                    detalleMap.put("descuentoFijo", detalle.getDescuentoFijo() != null ? detalle.getDescuentoFijo() : java.math.BigDecimal.ZERO);
                    detalleMap.put("subtotal", detalle.getSubtotal() != null ? detalle.getSubtotal() : java.math.BigDecimal.ZERO);
                    detalleMap.put("montoDescuento", detalle.getMontoDescuento() != null ? detalle.getMontoDescuento() : java.math.BigDecimal.ZERO);
                    detalleMap.put("totalLinea", detalle.getTotalLinea() != null ? detalle.getTotalLinea() : java.math.BigDecimal.ZERO);
                    return detalleMap;
                })
                .collect(Collectors.toList());
            
            // Obtener calificación del usuario logueado si existe
            Map<String, Object> calificacionData = null;
            Usuario usuarioLogueado = sessionService.obtenerUsuarioDeSesion(session);
            if (usuarioLogueado != null) {
                Optional<com.tf.tf_daw_aym.entity.EventoCalificacion> calificacion = 
                    eventoCalificacionRepository.findByUsuarioIDAndReservaID(usuarioLogueado.getUsuarioID(), reservaID);
                if (calificacion.isPresent()) {
                    calificacionData = new HashMap<>();
                    calificacionData.put("estrellas", calificacion.get().getEstrellas());
                    calificacionData.put("comentario", calificacion.get().getComentario() != null ? calificacion.get().getComentario() : "");
                    calificacionData.put("fechaCalificacion", calificacion.get().getFechaCalificacion() != null ? calificacion.get().getFechaCalificacion().toString() : "");
                }
            }
            
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("encontrado", true);
            respuesta.put("reservaID", reserva.getReservaID());
            respuesta.put("cliente", nombreCliente);
            respuesta.put("lugar", reserva.getLugar() != null ? reserva.getLugar() : "");
            respuesta.put("contacto", reserva.getContacto() != null ? reserva.getContacto() : "");
            respuesta.put("telefonoContacto", reserva.getTelefonoContacto() != null ? reserva.getTelefonoContacto() : "");
            respuesta.put("estado", reserva.getEstado() != null ? reserva.getEstado() : "");
            respuesta.put("fechaEntrega", reserva.getFechaEntrega() != null ? reserva.getFechaEntrega().toString() : "");
            respuesta.put("horaEntrega", reserva.getHoraEntrega() != null ? reserva.getHoraEntrega().toString() : "");
            respuesta.put("fechaRecojo", reserva.getFechaRecojo() != null ? reserva.getFechaRecojo().toString() : "");
            respuesta.put("horaRecojo", reserva.getHoraRecojo() != null ? reserva.getHoraRecojo().toString() : "");
            respuesta.put("observaciones", reserva.getObservaciones() != null ? reserva.getObservaciones() : "");
            respuesta.put("montoTotal", reserva.getMontoTotal() != null ? reserva.getMontoTotal() : java.math.BigDecimal.ZERO);
            respuesta.put("detalles", detallesConProductos);
            if (calificacionData != null) {
                respuesta.put("calificacion", calificacionData);
            }
            
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            Map<String, Object> errorRespuesta = new HashMap<>();
            errorRespuesta.put("encontrado", false);
            errorRespuesta.put("error", e.getMessage());
            return ResponseEntity.ok(errorRespuesta);
        }
    }

    // ========= REGISTRO DE EVENTO =========
    @GetMapping("/evento")
    public String evento(Model model, jakarta.servlet.http.HttpSession session) {
        return registroEvento(null, null, null, null, null, null, null, model, session);
    }
    
    @GetMapping("/registro-evento")
    public String registroEvento(@RequestParam(value = "reservaID", required = false) Integer reservaIDParam,
                                 @RequestParam(value = "montoTotal", required = false) Double montoTotalParam,
                                 @RequestParam(value = "mostrarPago", required = false) Boolean mostrarPagoParam,
                                 @RequestParam(value = "cliente", required = false) String clienteParam,
                                 @RequestParam(value = "fechaEntrega", required = false) String fechaEntregaParam,
                                 @RequestParam(value = "horaEntrega", required = false) String horaEntregaParam,
                                 @RequestParam(value = "lugar", required = false) String lugarParam,
                                 Model modelObj,
                                 jakarta.servlet.http.HttpSession session) { 
        try {
            // Obtener el usuario logueado y verificar si es CLIENTE
            Usuario usuarioLogueado = sessionService.obtenerUsuarioDeSesion(session);
            String rolUsuario = sessionService.obtenerRolUsuario(session);
            boolean esCliente = "CLIENTE".equalsIgnoreCase(rolUsuario);
            
            // Cargar lista de clientes activos
            List<String> clientes = usuarioRepository.findClientesActivos();
            
            // Si el usuario es CLIENTE, verificar que esté activo y agregar su nombre a la lista si no está
            String clienteSeleccionado = null;
            if (esCliente && usuarioLogueado != null) {
                // Verificar que el usuario esté activo
                if (usuarioLogueado.getEstado() == Usuario.Estado.ACTIVO) {
                    String nombreUsuario = usuarioLogueado.getNombreCompleto();
                    // Si el nombre del usuario logueado no está en la lista, agregarlo
                    if (nombreUsuario != null && !nombreUsuario.isBlank()) {
                        // Verificar si el nombre está en la lista (comparación case-insensitive)
                        final String nombreFinal = nombreUsuario; // Variable final para usar en lambda
                        boolean existeEnLista = clientes.stream()
                            .anyMatch(c -> c != null && c.equalsIgnoreCase(nombreFinal));
                        
                        if (!existeEnLista) {
                            clientes.add(nombreUsuario);
                            // Ordenar la lista después de agregar
                            clientes = clientes.stream().sorted().collect(Collectors.toList());
                            clienteSeleccionado = nombreUsuario;
                        } else {
                            // Si existe pero con diferente capitalización, usar el de la lista
                            clienteSeleccionado = clientes.stream()
                                .filter(c -> c != null && c.equalsIgnoreCase(nombreFinal))
                                .findFirst()
                                .orElse(nombreUsuario);
                        }
                    }
                }
            }
            
            modelObj.addAttribute("clientes", clientes);
            
            // Pasar información al modelo
            modelObj.addAttribute("esCliente", esCliente);
            modelObj.addAttribute("clienteSeleccionado", clienteSeleccionado);
            
            // Cargar lista de productos disponibles
            List<String> productos = productoRepository.findProductosDisponiblesParaEventos();
            modelObj.addAttribute("productos", productos);
            
            
            // Prioridad: Flash attributes primero, luego parámetros URL
            // Pero si es CLIENTE, siempre usar su nombre como cliente
            if (modelObj.containsAttribute("mostrarPago")) {
                // Los flash attributes tienen prioridad
                // Asegurar que todos los atributos estén presentes desde flash
                // Si es CLIENTE, forzar el uso de su nombre
                if (esCliente && clienteSeleccionado != null) {
                    modelObj.addAttribute("cliente", clienteSeleccionado);
                } else if (!modelObj.containsAttribute("cliente")) {
                    modelObj.addAttribute("cliente", modelObj.getAttribute("cliente"));
                }
                if (!modelObj.containsAttribute("fechaEntrega")) {
                    modelObj.addAttribute("fechaEntrega", modelObj.getAttribute("fechaEntrega"));
                }
                if (!modelObj.containsAttribute("horaEntrega")) {
                    modelObj.addAttribute("horaEntrega", modelObj.getAttribute("horaEntrega"));
                }
                if (!modelObj.containsAttribute("lugar")) {
                    modelObj.addAttribute("lugar", modelObj.getAttribute("lugar"));
                }
            } else if (mostrarPagoParam != null && reservaIDParam != null && montoTotalParam != null) {
                // Si no hay flash attributes, usar parámetros URL
                modelObj.addAttribute("mostrarPago", mostrarPagoParam);
                modelObj.addAttribute("reservaID", reservaIDParam);
                modelObj.addAttribute("montoTotal", montoTotalParam);
                // Si es CLIENTE, forzar el uso de su nombre
                if (esCliente && clienteSeleccionado != null) {
                    modelObj.addAttribute("cliente", clienteSeleccionado);
                } else {
                    modelObj.addAttribute("cliente", clienteParam != null ? clienteParam : "");
                }
                modelObj.addAttribute("fechaEntrega", fechaEntregaParam != null ? fechaEntregaParam : "");
                modelObj.addAttribute("horaEntrega", horaEntregaParam != null ? horaEntregaParam : "");
                modelObj.addAttribute("lugar", lugarParam != null ? lugarParam : "");
            } else {
                // Inicializar valores por defecto si no hay flash attributes ni parámetros URL
                modelObj.addAttribute("mostrarPago", false);
                modelObj.addAttribute("reservaID", null);
                modelObj.addAttribute("montoTotal", null);
                // Si es CLIENTE, usar su nombre como cliente por defecto
                modelObj.addAttribute("cliente", clienteSeleccionado);
                modelObj.addAttribute("fechaEntrega", null);
                modelObj.addAttribute("horaEntrega", null);
                modelObj.addAttribute("lugar", null);
            }
            
        } catch (Exception e) {
            modelObj.addAttribute("clientes", new java.util.ArrayList<>());
            modelObj.addAttribute("productos", new java.util.ArrayList<>());
            modelObj.addAttribute("mostrarPago", false);
            modelObj.addAttribute("reservaID", null);
            modelObj.addAttribute("montoTotal", null);
        }
        return "registro-evento"; 
    }

    @PostMapping("/registro-evento")
    public String procesarRegistroEvento(@RequestParam(value = "cliente", required = false) String cliente,
                                         @RequestParam("lugar") String lugar,
                                         @RequestParam("fechaEnvio") String fechaEnvio,
                                         @RequestParam("horaEnvio") String horaEnvio,
                                         @RequestParam("fechaRecojo") String fechaRecojo,
                                         @RequestParam("horaRecojo") String horaRecojo,
                                         @RequestParam("contacto") String contacto,
                                         @RequestParam("telefonoContacto") String telefonoContacto,
                                         @RequestParam(value = "observaciones", required = false) String observaciones,
                                         @RequestParam(value = "productosJson", required = false) String productosJson,
                                         RedirectAttributes ra,
                                         jakarta.servlet.http.HttpSession session) {
        
        // Obtener el usuario logueado
        Usuario usuarioLogueado = sessionService.obtenerUsuarioDeSesion(session);
        String rolUsuario = sessionService.obtenerRolUsuario(session);
        boolean esCliente = "CLIENTE".equalsIgnoreCase(rolUsuario);
        
        // Si el usuario es CLIENTE y no se envió el cliente, usar el nombre del usuario logueado
        if (esCliente && usuarioLogueado != null && (cliente == null || cliente.isBlank())) {
            cliente = usuarioLogueado.getNombreCompleto();
        }
        
        // Validaciones básicas
        if (cliente == null || cliente.isBlank()) {
            ra.addFlashAttribute("error", "El nombre del cliente es obligatorio.");
            return "redirect:/registro-evento";
        }
        if (lugar == null || lugar.isBlank()) {
            ra.addFlashAttribute("error", "El lugar es obligatorio.");
            return "redirect:/registro-evento";
        }
        if (contacto == null || contacto.isBlank()) {
            ra.addFlashAttribute("error", "El contacto es obligatorio.");
            return "redirect:/registro-evento";
        }
        if (telefonoContacto == null || telefonoContacto.isBlank()) {
            ra.addFlashAttribute("error", "El teléfono de contacto es obligatorio.");
            return "redirect:/registro-evento";
        }
        if (fechaEnvio == null || fechaEnvio.isBlank()) {
            ra.addFlashAttribute("error", "La fecha de envío es obligatoria.");
            return "redirect:/registro-evento";
        }
        if (horaEnvio == null || horaEnvio.isBlank()) {
            ra.addFlashAttribute("error", "La hora de envío es obligatoria.");
            return "redirect:/registro-evento";
        }
        if (fechaRecojo == null || fechaRecojo.isBlank()) {
            ra.addFlashAttribute("error", "La fecha de recojo es obligatoria.");
            return "redirect:/registro-evento";
        }
        if (horaRecojo == null || horaRecojo.isBlank()) {
            ra.addFlashAttribute("error", "La hora de recojo es obligatoria.");
            return "redirect:/registro-evento";
        }
        
        // Validar que se hayan enviado productos
        if (productosJson == null || productosJson.isBlank()) {
            ra.addFlashAttribute("error", "Debe seleccionar al menos un producto para la reserva.");
            return "redirect:/registro-evento";
        }
        
        try {
            // Parsear los productos desde JSON
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.List<Map<String, Object>> productos = objectMapper.readValue(
                productosJson, 
                new com.fasterxml.jackson.core.type.TypeReference<java.util.List<Map<String, Object>>>() {}
            );
            
            if (productos == null || productos.isEmpty()) {
                ra.addFlashAttribute("error", "Debe seleccionar al menos un producto para la reserva.");
                return "redirect:/registro-evento";
            }
            
            // Validar que todos los productos tengan los campos necesarios
            for (Map<String, Object> producto : productos) {
                if (!producto.containsKey("nombre") || !producto.containsKey("cantidad") || 
                    !producto.containsKey("precio") || !producto.containsKey("descuento")) {
                    ra.addFlashAttribute("error", "Error en los datos de los productos. Por favor, vuelva a intentar.");
                    return "redirect:/registro-evento";
                }
            }
            
            // Parsear fechas y horas (ahora son obligatorias)
            LocalDate fechaEnvioParsed = LocalDate.parse(fechaEnvio);
            LocalTime horaEnvioParsed = LocalTime.parse(horaEnvio);
            LocalDate fechaRecojoParsed = LocalDate.parse(fechaRecojo);
            LocalTime horaRecojoParsed = LocalTime.parse(horaRecojo);
            
            // Validar que la fecha de envío sea mayor a hoy
            LocalDate hoy = LocalDate.now();
            if (!fechaEnvioParsed.isAfter(hoy)) {
                ra.addFlashAttribute("error", "La fecha de envío debe ser mayor a la fecha de hoy.");
                return "redirect:/registro-evento";
            }
            
            // Validar que la fecha de recojo sea mayor a la fecha de envío
            if (!fechaRecojoParsed.isAfter(fechaEnvioParsed)) {
                ra.addFlashAttribute("error", "La fecha de recojo debe ser mayor a la fecha de envío.");
                return "redirect:/registro-evento";
            }
            
            // Verificar que el usuario logueado existe (ya se obtuvo al inicio del método)
            if (usuarioLogueado == null) {
                ra.addFlashAttribute("error", "Debe estar logueado para crear una reserva.");
                return "redirect:/registro-evento";
            }
            
            // Crear la reserva usando el servicio con el UsuarioID del usuario logueado
            Reserva reservaCreada = reservaService.crearReserva(cliente, lugar,
                                       fechaEnvioParsed, horaEnvioParsed,
                                       fechaRecojoParsed, horaRecojoParsed,
                                       contacto, telefonoContacto, observaciones,
                                       productos, usuarioLogueado.getUsuarioID());
            
            // Guardar el ID de la reserva y el monto para el modal de pago
            Integer reservaIDValue = reservaCreada.getReservaID();
            Double montoTotalValue = reservaCreada.getMontoTotal() != null ? 
                                    reservaCreada.getMontoTotal().doubleValue() : 0.0;
            
            // Obtener información adicional de la reserva para el modal
            String clienteNombre = cliente;
            String fechaEntregaStr = fechaEnvioParsed.toString();
            String horaEntregaStr = horaEnvioParsed.toString();
            String lugarEvento = lugar;
            
            // Intentar establecer flash attributes
            ra.addFlashAttribute("reservaID", reservaIDValue);
            ra.addFlashAttribute("montoTotal", montoTotalValue);
            ra.addFlashAttribute("mostrarPago", Boolean.TRUE);
            ra.addFlashAttribute("cliente", clienteNombre);
            ra.addFlashAttribute("fechaEntrega", fechaEntregaStr);
            ra.addFlashAttribute("horaEntrega", horaEntregaStr);
            ra.addFlashAttribute("lugar", lugarEvento);
            ra.addFlashAttribute("msg", "Reserva confirmada exitosamente. Se han registrado los productos y actualizado el inventario.");
            
            // Como alternativa, también agregar parámetros URL (por si los flash attributes no funcionan)
            // Usar UriComponentsBuilder para construir la URL con parámetros
            String redirectUrl = String.format("/registro-evento?reservaID=%d&montoTotal=%.2f&mostrarPago=true&cliente=%s&fechaEntrega=%s&horaEntrega=%s&lugar=%s",
                    reservaIDValue, montoTotalValue, 
                    java.net.URLEncoder.encode(clienteNombre, java.nio.charset.StandardCharsets.UTF_8),
                    fechaEntregaStr, horaEntregaStr,
                    java.net.URLEncoder.encode(lugarEvento, java.nio.charset.StandardCharsets.UTF_8));
            return "redirect:" + redirectUrl;
            
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            ra.addFlashAttribute("error", "Error al procesar los datos de los productos: " + e.getMessage());
            return "redirect:/registro-evento";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/registro-evento";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al crear la reserva: " + e.getMessage());
            return "redirect:/registro-evento";
        }
    }
    
    /**
     * Endpoint AJAX para procesar el pago de una reserva
     * @param reservaID ID de la reserva
     * @param monto Monto del pago
     * @param medioPago Medio de pago
     * @param referencia Referencia del pago (opcional)
     * @param observacion Observación del pago (opcional)
     * @return Respuesta JSON con el resultado
     */
    @PostMapping("/api/procesar-pago")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> procesarPago(@RequestParam("reservaID") Integer reservaID,
                                                             @RequestParam("monto") java.math.BigDecimal monto,
                                                             @RequestParam("medioPago") String medioPago,
                                                             @RequestParam(value = "referencia", required = false) String referencia,
                                                             @RequestParam(value = "observacion", required = false) String observacion) {
        try {
            // Convertir el string del medio de pago a enum
            ReservaPago.MedioPago medioPagoEnum;
            try {
                medioPagoEnum = ReservaPago.MedioPago.valueOf(medioPago.toUpperCase());
            } catch (IllegalArgumentException e) {
                Map<String, Object> errorRespuesta = new HashMap<>();
                errorRespuesta.put("exito", false);
                errorRespuesta.put("mensaje", "Medio de pago inválido: " + medioPago);
                return ResponseEntity.badRequest().body(errorRespuesta);
            }
            
            // Registrar el pago (usuarioID = 1 por defecto, en producción debería venir de la sesión)
            reservaPagoService.registrarPago(reservaID, 1, monto, medioPagoEnum, referencia, observacion);
            
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("exito", true);
            respuesta.put("mensaje", "Pago registrado exitosamente.");
            return ResponseEntity.ok(respuesta);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorRespuesta = new HashMap<>();
            errorRespuesta.put("exito", false);
            errorRespuesta.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorRespuesta);
        } catch (Exception e) {
            Map<String, Object> errorRespuesta = new HashMap<>();
            errorRespuesta.put("exito", false);
            errorRespuesta.put("mensaje", "Error al procesar el pago: " + e.getMessage());
            return ResponseEntity.ok(errorRespuesta);
        }
    }
    
    /**
     * Endpoint AJAX para obtener precio del producto
     * @param nombreProducto Nombre del producto
     * @return Precio del producto en JSON
     */
    @GetMapping("/api/producto-precio")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerPrecioProducto(@RequestParam("nombreProducto") String nombreProducto) {
        try {
            Optional<Producto> producto = productoRepository.findByNombre(nombreProducto);
            
            Map<String, Object> respuesta = new HashMap<>();
            if (producto.isPresent()) {
                respuesta.put("precio", producto.get().getPrecio());
                respuesta.put("stock", producto.get().getStockTotal());
                respuesta.put("encontrado", true);
            } else {
                respuesta.put("precio", 0.0);
                respuesta.put("stock", 0);
                respuesta.put("encontrado", false);
            }
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            Map<String, Object> errorRespuesta = new HashMap<>();
            errorRespuesta.put("precio", 0.0);
            errorRespuesta.put("stock", 0);
            errorRespuesta.put("encontrado", false);
            return ResponseEntity.ok(errorRespuesta);
        }
    }
    
    // ========= PAGAR RESERVA =========
    @PostMapping("/api/reserva/{reservaID}/pagar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> pagarReserva(@PathVariable Integer reservaID) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Optional<Reserva> reservaOpt = reservaService.obtenerReservaPorId(reservaID);
            if (reservaOpt.isEmpty()) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Reserva no encontrada.");
                return ResponseEntity.ok(respuesta);
            }
            Reserva reserva = reservaOpt.get();
            
            if (!"PENDIENTE".equalsIgnoreCase(reserva.getEstado())) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Solo se pueden pagar reservas en estado PENDIENTE.");
                return ResponseEntity.ok(respuesta);
            }
            
            // Crear un pago automático con el monto total
            reservaPagoService.registrarPago(
                reservaID,
                1, // Usuario del sistema
                reserva.getMontoTotal(),
                com.tf.tf_daw_aym.entity.ReservaPago.MedioPago.EFECTIVO,
                null, // Referencia (opcional)
                "Pago procesado desde el listado de eventos"
            );
            
            respuesta.put("exito", true);
            respuesta.put("mensaje", "Pago procesado exitosamente.");
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            respuesta.put("exito", false);
            respuesta.put("mensaje", "Error al procesar el pago: " + e.getMessage());
            return ResponseEntity.ok(respuesta);
        }
    }
    
    // ========= ANULAR RESERVA =========
    @PostMapping("/api/reserva/{reservaID}/anular")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> anularReserva(@PathVariable Integer reservaID) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Optional<Reserva> reservaOpt = reservaService.obtenerReservaPorId(reservaID);
            if (reservaOpt.isEmpty()) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Reserva no encontrada.");
                return ResponseEntity.ok(respuesta);
            }
            Reserva reserva = reservaOpt.get();
            
            // Guardar el estado original antes de modificarlo
            String estadoOriginal = reserva.getEstado();
            
            // Solo se pueden anular reservas en estado PENDIENTE o PAGADO
            if (!"PENDIENTE".equalsIgnoreCase(estadoOriginal) && !"PAGADO".equalsIgnoreCase(estadoOriginal)) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Solo se pueden anular reservas en estado PENDIENTE o PAGADO.");
                return ResponseEntity.ok(respuesta);
            }
            
            // Obtener los detalles de la reserva
            List<ReservaDetalle> detalles = reservaService.obtenerDetallesReserva(reservaID);
            
            // Si la reserva está PAGADA, crear movimientos de inventario tipo DEVOLUCION
            if ("PAGADO".equalsIgnoreCase(estadoOriginal)) {
                for (ReservaDetalle detalle : detalles) {
                    inventarioMovimientoService.registrarMovimiento(
                        detalle.getProductoID(),
                        com.tf.tf_daw_aym.entity.InventarioMovimiento.Tipo.DEVOLUCION,
                        detalle.getCantidad(),
                        1, // Usuario del sistema
                        "Devolución por anulación de reserva PAGADA ID: " + reservaID,
                        reservaID
                    );
                }
            }
            // Si la reserva está PENDIENTE, no se crean movimientos porque aún no se han descontado del stock
            
            // Cambiar el estado a CANCELADO
            reserva.setEstado("CANCELADO");
            reservaService.actualizarReserva(reserva);
            
            String mensaje = "PAGADO".equalsIgnoreCase(estadoOriginal) 
                ? "Reserva anulada exitosamente. Los productos han sido devueltos al inventario."
                : "Reserva anulada exitosamente.";
            
            respuesta.put("exito", true);
            respuesta.put("mensaje", mensaje);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            respuesta.put("exito", false);
            respuesta.put("mensaje", "Error al anular la reserva: " + e.getMessage());
            return ResponseEntity.ok(respuesta);
        }
    }
    
    // ========= CALIFICAR EVENTO =========
    @PostMapping("/api/reserva/{reservaID}/calificar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> calificarEvento(
            @PathVariable Integer reservaID,
            @RequestParam Integer estrellas,
            @RequestParam(required = false) String comentario,
            jakarta.servlet.http.HttpSession session) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            // Obtener el usuario logueado
            Usuario usuarioLogueado = sessionService.obtenerUsuarioDeSesion(session);
            if (usuarioLogueado == null) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Debe estar logueado para calificar un evento.");
                return ResponseEntity.ok(respuesta);
            }
            
            // Verificar que la reserva existe
            Optional<Reserva> reservaOpt = reservaService.obtenerReservaPorId(reservaID);
            if (reservaOpt.isEmpty()) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Reserva no encontrada.");
                return ResponseEntity.ok(respuesta);
            }
            Reserva reserva = reservaOpt.get();
            
            // Verificar que la reserva esté PAGADA
            if (!"PAGADO".equalsIgnoreCase(reserva.getEstado())) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Solo se pueden calificar eventos PAGADOS.");
                return ResponseEntity.ok(respuesta);
            }
            
            // Verificar que tenga un EnvioReserva con TipoEnvio=ENVIO y EstadoEnvio=ENTREGADO
            List<com.tf.tf_daw_aym.entity.EnvioReserva> envios = envioReservaRepository.findAll().stream()
                .filter(e -> e.getReservaID().equals(reservaID))
                .filter(e -> e.getTipoEnvio() == com.tf.tf_daw_aym.entity.EnvioReserva.TipoEnvio.ENVIO)
                .filter(e -> e.getEstadoEnvio() == com.tf.tf_daw_aym.entity.EnvioReserva.EstadoEnvio.ENTREGADO)
                .collect(Collectors.toList());
            
            if (envios.isEmpty()) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Solo se pueden calificar eventos con envío ENTREGADO.");
                return ResponseEntity.ok(respuesta);
            }
            
            // Verificar que el usuario no haya calificado ya este evento
            Optional<com.tf.tf_daw_aym.entity.EventoCalificacion> calificacionExistente = 
                eventoCalificacionRepository.findByUsuarioIDAndReservaID(usuarioLogueado.getUsuarioID(), reservaID);
            if (calificacionExistente.isPresent()) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Ya has calificado este evento.");
                return ResponseEntity.ok(respuesta);
            }
            
            // Validar estrellas (debe estar entre 1 y 5)
            if (estrellas == null || estrellas < 1 || estrellas > 5) {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "Las estrellas deben estar entre 1 y 5.");
                return ResponseEntity.ok(respuesta);
            }
            
            // Crear la calificación
            com.tf.tf_daw_aym.entity.EventoCalificacion calificacion = new com.tf.tf_daw_aym.entity.EventoCalificacion();
            calificacion.setUsuarioID(usuarioLogueado.getUsuarioID());
            calificacion.setReservaID(reservaID);
            calificacion.setEstrellas(estrellas);
            if (comentario != null && !comentario.isBlank()) {
                calificacion.setComentario(comentario);
            }
            
            eventoCalificacionRepository.save(calificacion);
            
            respuesta.put("exito", true);
            respuesta.put("mensaje", "Calificación guardada exitosamente.");
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            respuesta.put("exito", false);
            respuesta.put("mensaje", "Error al guardar la calificación: " + e.getMessage());
            return ResponseEntity.ok(respuesta);
        }
    }
    
}
