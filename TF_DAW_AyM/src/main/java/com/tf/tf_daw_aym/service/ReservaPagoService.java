package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.ReservaPago;
import com.tf.tf_daw_aym.entity.Reserva;
import com.tf.tf_daw_aym.entity.ReservaDetalle;
import com.tf.tf_daw_aym.entity.InventarioMovimiento;
import com.tf.tf_daw_aym.repository.ReservaPagoRepository;
import com.tf.tf_daw_aym.repository.ReservaRepository;
import com.tf.tf_daw_aym.repository.ReservaDetalleRepository;
import com.tf.tf_daw_aym.service.InventarioMovimientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaPagoService {
    
    @Autowired
    private ReservaPagoRepository reservaPagoRepository;
    
    @Autowired
    private ReservaRepository reservaRepository;
    
    @Autowired
    private ReservaDetalleRepository reservaDetalleRepository;
    
    @Autowired
    private InventarioMovimientoService inventarioMovimientoService;
    
    /**
     * Registra un pago para una reserva
     * @param reservaID ID de la reserva
     * @param usuarioID ID del usuario que registra el pago
     * @param monto Monto del pago
     * @param medioPago Medio de pago utilizado
     * @param referencia Referencia del pago (opcional)
     * @param observacion Observación del pago (opcional)
     * @return El pago registrado
     * @throws IllegalArgumentException Si los datos son inválidos
     */
    @Transactional
    public ReservaPago registrarPago(Integer reservaID, Integer usuarioID, BigDecimal monto, 
                                     ReservaPago.MedioPago medioPago, String referencia, String observacion) {
        // Validar datos
        if (reservaID == null) {
            throw new IllegalArgumentException("El ID de la reserva es obligatorio");
        }
        if (usuarioID == null) {
            throw new IllegalArgumentException("El ID del usuario es obligatorio");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        if (medioPago == null) {
            throw new IllegalArgumentException("El medio de pago es obligatorio");
        }
        
        // Crear el pago
        ReservaPago pago = new ReservaPago();
        pago.setReservaID(reservaID);
        pago.setUsuarioID(usuarioID);
        pago.setMonto(monto);
        pago.setMedioPago(medioPago);
        pago.setFechaPago(LocalDateTime.now());
        pago.setEstado(ReservaPago.Estado.REGISTRADO);
        
        if (referencia != null && !referencia.isBlank()) {
            pago.setReferencia(referencia);
        }
        if (observacion != null && !observacion.isBlank()) {
            pago.setObservacion(observacion);
        }
        
        // Guardar el pago
        ReservaPago pagoGuardado = reservaPagoRepository.save(pago);
        
        // Actualizar el estado de la reserva a "PAGADO" y el monto pagado
        Reserva reserva = reservaRepository.findById(reservaID)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada con ID: " + reservaID));
        
        reserva.setEstado("PAGADO");
        // Actualizar MontoPagado igual al MontoTotal
        reserva.setMontoPagado(reserva.getMontoTotal() != null ? reserva.getMontoTotal() : BigDecimal.ZERO);
        reservaRepository.save(reserva);
        
        // Crear movimientos de inventario tipo SALIDA cuando se paga la reserva
        List<ReservaDetalle> detalles = reservaDetalleRepository.findByReservaID(reservaID);
        for (ReservaDetalle detalle : detalles) {
            inventarioMovimientoService.registrarMovimiento(
                detalle.getProductoID(),
                InventarioMovimiento.Tipo.SALIDA,
                detalle.getCantidad(),
                usuarioID,
                "Salida por pago de reserva ID: " + reservaID,
                reservaID
            );
        }
        
        return pagoGuardado;
    }
    
    /**
     * Obtiene todos los pagos de una reserva
     * @param reservaID ID de la reserva
     * @return Lista de pagos de la reserva
     */
    @Transactional(readOnly = true)
    public java.util.List<ReservaPago> obtenerPagosPorReserva(Integer reservaID) {
        return reservaPagoRepository.findByReservaID(reservaID);
    }
}

