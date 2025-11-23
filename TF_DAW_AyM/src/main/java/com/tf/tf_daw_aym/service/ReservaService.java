package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.Reserva;
import com.tf.tf_daw_aym.entity.ReservaDetalle;
import com.tf.tf_daw_aym.entity.InventarioMovimiento;
import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.repository.ReservaRepository;
import com.tf.tf_daw_aym.repository.ReservaDetalleRepository;
import com.tf.tf_daw_aym.repository.ProductoRepository;
import com.tf.tf_daw_aym.repository.UsuarioRepository;
import com.tf.tf_daw_aym.service.InventarioMovimientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ReservaService {
    
    @Autowired
    private ReservaRepository reservaRepository;
    
    @Autowired
    private ReservaDetalleRepository reservaDetalleRepository;
    
    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private InventarioMovimientoService inventarioMovimientoService;
    
    /**
     * Crea una reserva con sus detalles y registra los movimientos de inventario
     * @param nombreCliente Nombre completo del cliente
     * @param lugar Lugar del evento
     * @param fechaEnvio Fecha de envío (obligatorio)
     * @param horaEnvio Hora de envío (obligatorio)
     * @param fechaRecojo Fecha de recojo (obligatorio)
     * @param horaRecojo Hora de recojo (obligatorio)
     * @param contacto Nombre de contacto (obligatorio)
     * @param telefonoContacto Teléfono de contacto (obligatorio)
     * @param observaciones Observaciones adicionales (opcional)
     * @param productos Lista de productos con sus cantidades, precios y descuentos
     * @param usuarioID ID del usuario que crea la reserva
     * @return La reserva creada
     */
    @Transactional
    public Reserva crearReserva(String nombreCliente, String lugar,
                                LocalDate fechaEnvio, LocalTime horaEnvio,
                                LocalDate fechaRecojo, LocalTime horaRecojo,
                                String contacto, String telefonoContacto, String observaciones,
                                List<Map<String, Object>> productos, Integer usuarioID) {
        // Obtener el ClienteID desde el nombre del cliente (solo clientes activos)
        java.util.List<Integer> clienteIDs = usuarioRepository.findUsuarioIDsByNombreCompleto(nombreCliente);
        Integer clienteID = null;
        
        if (clienteIDs == null || clienteIDs.isEmpty()) {
            throw new IllegalArgumentException("Cliente no encontrado: " + nombreCliente);
        } else if (clienteIDs.size() > 1) {
            throw new IllegalArgumentException("Existen múltiples clientes activos con el nombre: " + nombreCliente + ". Por favor, contacte al administrador para resolver la duplicidad.");
        } else {
            clienteID = clienteIDs.get(0);
        }
        
        // Validar campos obligatorios
        if (lugar == null || lugar.isBlank()) {
            throw new IllegalArgumentException("El lugar es obligatorio.");
        }
        if (fechaEnvio == null || horaEnvio == null) {
            throw new IllegalArgumentException("La fecha y hora de envío son obligatorias.");
        }
        if (fechaRecojo == null || horaRecojo == null) {
            throw new IllegalArgumentException("La fecha y hora de recojo son obligatorias.");
        }
        if (contacto == null || contacto.isBlank()) {
            throw new IllegalArgumentException("El contacto es obligatorio.");
        }
        if (telefonoContacto == null || telefonoContacto.isBlank()) {
            throw new IllegalArgumentException("El teléfono de contacto es obligatorio.");
        }
        
        // Validar que la fecha de envío sea mayor a hoy
        LocalDate hoy = LocalDate.now();
        if (!fechaEnvio.isAfter(hoy)) {
            throw new IllegalArgumentException("La fecha de envío debe ser mayor a la fecha de hoy.");
        }
        
        // Validar que la fecha de recojo sea mayor a la fecha de envío
        if (!fechaRecojo.isAfter(fechaEnvio)) {
            throw new IllegalArgumentException("La fecha de recojo debe ser mayor a la fecha de envío.");
        }
        
        // Crear la reserva
        Reserva reserva = new Reserva();
        reserva.setClienteID(clienteID);
        reserva.setUsuarioID(usuarioID);
        reserva.setEstado("PENDIENTE");
        reserva.setLugar(lugar);
        
        // Establecer FechaEntrega (datetime) combinando fechaEnvio + horaEnvio
        reserva.setFechaEntrega(LocalDateTime.of(fechaEnvio, horaEnvio));
        reserva.setHoraEntrega(horaEnvio);
        
        // Establecer FechaRecojo (datetime) combinando fechaRecojo + horaRecojo
        reserva.setFechaRecojo(LocalDateTime.of(fechaRecojo, horaRecojo));
        reserva.setHoraRecojo(horaRecojo);
        
        // Establecer Contacto y TelefonoContacto
        reserva.setContacto(contacto);
        reserva.setTelefonoContacto(telefonoContacto);
        
        // Establecer Observaciones
        reserva.setObservaciones(observaciones);
        
        // Calcular el monto total
        BigDecimal montoTotal = BigDecimal.ZERO;
        
        // Guardar la reserva primero para obtener el ID
        reserva = reservaRepository.save(reserva);
        
        // Crear los detalles de la reserva y registrar movimientos de inventario
        for (Map<String, Object> productoData : productos) {
            String nombreProducto = (String) productoData.get("nombre");
            
            // Convertir cantidad (puede venir como Integer o Number)
            Integer cantidad;
            Object cantidadObj = productoData.get("cantidad");
            if (cantidadObj instanceof Integer) {
                cantidad = (Integer) cantidadObj;
            } else if (cantidadObj instanceof Number) {
                cantidad = ((Number) cantidadObj).intValue();
            } else {
                cantidad = Integer.parseInt(cantidadObj.toString());
            }
            
            // Convertir precios a BigDecimal
            BigDecimal precioUnitario = new BigDecimal(productoData.get("precio").toString());
            BigDecimal descuento = new BigDecimal(productoData.get("descuento").toString());
            
            // Calcular subtotal y total línea para el monto total de la reserva
            BigDecimal subtotalCalculado = precioUnitario.multiply(new BigDecimal(cantidad));
            BigDecimal totalLineaCalculado = subtotalCalculado.subtract(descuento);
            
            // Obtener el producto
            Producto producto = productoRepository.findByNombre(nombreProducto)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + nombreProducto));
            
            // Validar stock
            if (producto.getStockTotal() < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente para el producto: " + nombreProducto + 
                    ". Stock disponible: " + producto.getStockTotal() + ", solicitado: " + cantidad);
            }
            
            // Crear el detalle de la reserva
            // Nota: Subtotal, MontoDescuento y TotalLinea son columnas generadas en la BD,
            // por lo que no se deben establecer manualmente
            ReservaDetalle detalle = new ReservaDetalle();
            detalle.setReservaID(reserva.getReservaID());
            detalle.setProductoID(producto.getProductoID());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setDescuentoPct(BigDecimal.ZERO); // No se maneja porcentaje de descuento en este flujo
            detalle.setDescuentoFijo(descuento);
            // Subtotal, MontoDescuento y TotalLinea son columnas generadas, se calculan automáticamente en la BD
            
            reservaDetalleRepository.save(detalle);
            
            // NOTA: Los movimientos de inventario tipo SALIDA se crearán cuando se pague la reserva
            // No se crean aquí para evitar afectar el stock antes del pago
            
            // Sumar al monto total usando el total línea calculado
            montoTotal = montoTotal.add(totalLineaCalculado);
        }
        
        // Actualizar el monto total de la reserva
        reserva.setMontoTotal(montoTotal);
        reserva = reservaRepository.save(reserva);
        
        return reserva;
    }
    
    /**
     * Obtiene todas las reservas
     * @return Lista de todas las reservas
     */
    @Transactional(readOnly = true)
    public List<Reserva> listarTodasLasReservas() {
        return reservaRepository.findAll();
    }
    
    /**
     * Obtiene los detalles de una reserva
     * @param reservaID ID de la reserva
     * @return Lista de detalles de la reserva
     */
    @Transactional(readOnly = true)
    public List<ReservaDetalle> obtenerDetallesReserva(Integer reservaID) {
        return reservaDetalleRepository.findByReservaID(reservaID);
    }
    
    /**
     * Obtiene una reserva por ID
     * @param reservaID ID de la reserva
     * @return Optional de la reserva
     */
    @Transactional(readOnly = true)
    public Optional<Reserva> obtenerReservaPorId(Integer reservaID) {
        return reservaRepository.findById(reservaID);
    }
    
    /**
     * Actualiza una reserva
     * @param reserva Reserva a actualizar
     * @return La reserva actualizada
     */
    @Transactional
    public Reserva actualizarReserva(Reserva reserva) {
        return reservaRepository.save(reserva);
    }
}

