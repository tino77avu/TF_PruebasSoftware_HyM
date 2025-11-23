package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.InventarioMovimiento;
import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.repository.InventarioMovimientoRepository;
import com.tf.tf_daw_aym.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class InventarioMovimientoService {
    
    @Autowired
    private InventarioMovimientoRepository inventarioMovimientoRepository;
    
    @Autowired
    private ProductoRepository productoRepository;
    
    /**
     * Registra un movimiento de inventario y actualiza el stock del producto
     * @param productoID ID del producto
     * @param tipo Tipo de movimiento
     * @param cantidad Cantidad del movimiento
     * @param usuarioID ID del usuario que realiza el movimiento
     * @param observaciones Observaciones del movimiento
     * @param reservaID ID de la reserva (opcional)
     * @return El movimiento de inventario creado
     * @throws IllegalArgumentException Si el producto no existe o la cantidad es inválida
     */
    /**
     * Registra un movimiento de inventario y actualiza el stock del producto (sin reservaID)
     */
    @Transactional
    public InventarioMovimiento registrarMovimiento(Long productoID, InventarioMovimiento.Tipo tipo, 
                                                    Integer cantidad, Integer usuarioID, String observaciones) {
        return registrarMovimiento(productoID, tipo, cantidad, usuarioID, observaciones, null);
    }
    
    /**
     * Registra un movimiento de inventario y actualiza el stock del producto (con reservaID opcional)
     */
    @Transactional
    public InventarioMovimiento registrarMovimiento(Long productoID, InventarioMovimiento.Tipo tipo, 
                                                    Integer cantidad, Integer usuarioID, String observaciones, Integer reservaID) {
        // Validar que el producto existe
        Producto producto = productoRepository.findById(productoID)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + productoID));
        
        // Validar cantidad
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        
        // Crear el movimiento
        InventarioMovimiento movimiento = new InventarioMovimiento();
        movimiento.setProductoID(productoID);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setUsuarioID(usuarioID);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setObservaciones(observaciones);
        if (reservaID != null) {
            movimiento.setReservaID(reservaID);
        }
        
        // Actualizar el stock del producto según el tipo de movimiento
        Integer stockActual = producto.getStockTotal() != null ? producto.getStockTotal() : 0;
        Integer nuevoStock = stockActual;
        
        switch (tipo) {
            case ENTRADA:
            case DEVOLUCION:
            case AJUSTE_POS:
            case DESBLOQUEO:
                nuevoStock = stockActual + cantidad;
                break;
            case SALIDA:
            case AJUSTE_NEG:
            case BLOQUEO:
                nuevoStock = stockActual - cantidad;
                if (nuevoStock < 0) {
                    throw new IllegalArgumentException("No hay suficiente stock. Stock actual: " + stockActual);
                }
                break;
            case RESERVA:
                // Las reservas no afectan el stock total, solo se registran
                break;
        }
        
        // Actualizar el stock del producto
        producto.setStockTotal(nuevoStock);
        productoRepository.save(producto);
        
        // Guardar el movimiento
        return inventarioMovimientoRepository.save(movimiento);
    }
}

