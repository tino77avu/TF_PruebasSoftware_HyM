package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.EnvioReserva;
import com.tf.tf_daw_aym.entity.Reserva;
import com.tf.tf_daw_aym.entity.ReservaDetalle;
import com.tf.tf_daw_aym.entity.InventarioMovimiento;
import com.tf.tf_daw_aym.repository.EnvioReservaRepository;
import com.tf.tf_daw_aym.repository.ReservaRepository;
import com.tf.tf_daw_aym.repository.ReservaDetalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EnvioReservaService {
    
    @Autowired
    private EnvioReservaRepository envioReservaRepository;
    
    @Autowired
    private ReservaRepository reservaRepository;
    
    @Autowired
    private ReservaDetalleRepository reservaDetalleRepository;
    
    @Autowired
    private InventarioMovimientoService inventarioMovimientoService;
    
    /**
     * Obtiene todos los envíos pendientes de tipo ENVIO
     * @return Lista de envíos pendientes
     */
    @Transactional(readOnly = true)
    public List<EnvioReserva> obtenerEnviosPendientes() {
        return envioReservaRepository.findByTipoEnvioAndEstadoEnvio(
            EnvioReserva.TipoEnvio.ENVIO,
            EnvioReserva.EstadoEnvio.PENDIENTE
        );
    }
    
    /**
     * Obtiene todos los envíos de tipo ENVIO (todos los estados)
     * @return Lista de todos los envíos
     */
    @Transactional(readOnly = true)
    public List<EnvioReserva> obtenerTodosLosEnvios() {
        return envioReservaRepository.findAll().stream()
            .filter(envio -> envio.getTipoEnvio() == EnvioReserva.TipoEnvio.ENVIO)
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene todos los envíos entregados y finalizados de tipo ENVIO
     * @return Lista de envíos entregados y finalizados
     */
    @Transactional(readOnly = true)
    public List<EnvioReserva> obtenerEnviosEntregados() {
        return envioReservaRepository.findAll().stream()
            .filter(envio -> envio.getTipoEnvio() == EnvioReserva.TipoEnvio.ENVIO)
            .filter(envio -> envio.getEstadoEnvio() == EnvioReserva.EstadoEnvio.ENTREGADO 
                          || envio.getEstadoEnvio() == EnvioReserva.EstadoEnvio.FINALIZADO)
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene un mapa de ReservaID a Reserva para facilitar el acceso a los datos de la reserva
     * @param reservaIDs Lista de IDs de reservas
     * @return Mapa de ReservaID a Reserva
     */
    @Transactional(readOnly = true)
    public Map<Integer, Reserva> obtenerReservasPorIDs(List<Integer> reservaIDs) {
        List<Reserva> reservas = reservaRepository.findAllById(reservaIDs);
        return reservas.stream()
            .collect(Collectors.toMap(Reserva::getReservaID, reserva -> reserva));
    }
    
    /**
     * Cambia el estado de un envío
     * @param envioID ID del envío
     * @param nuevoEstado Nuevo estado del envío
     * @return El envío actualizado
     * @throws IllegalArgumentException Si el envío no existe
     */
    @Transactional
    public EnvioReserva cambiarEstadoEnvio(Integer envioID, EnvioReserva.EstadoEnvio nuevoEstado) {
        EnvioReserva envio = envioReservaRepository.findById(envioID)
            .orElseThrow(() -> new IllegalArgumentException("Envío no encontrado con ID: " + envioID));
        
        envio.setEstadoEnvio(nuevoEstado);
        return envioReservaRepository.save(envio);
    }
    
    /**
     * Cancela un envío y regresa los productos al stock
     * @param envioID ID del envío
     * @param usuarioID ID del usuario que realiza la cancelación
     * @return El envío cancelado
     * @throws IllegalArgumentException Si el envío no existe
     */
    @Transactional
    public EnvioReserva cancelarEnvio(Integer envioID, Integer usuarioID) {
        EnvioReserva envio = envioReservaRepository.findById(envioID)
            .orElseThrow(() -> new IllegalArgumentException("Envío no encontrado con ID: " + envioID));
        
        // Cambiar estado a CANCELADO
        envio.setEstadoEnvio(EnvioReserva.EstadoEnvio.CANCELADO);
        envio = envioReservaRepository.save(envio);
        
        // Obtener los detalles de la reserva
        List<ReservaDetalle> detalles = reservaDetalleRepository.findByReservaID(envio.getReservaID());
        
        // Regresar productos al stock
        for (ReservaDetalle detalle : detalles) {
            inventarioMovimientoService.registrarMovimiento(
                detalle.getProductoID(),
                InventarioMovimiento.Tipo.DEVOLUCION,
                detalle.getCantidad(),
                usuarioID,
                "Evento Cancelado",
                envio.getReservaID()
            );
        }
        
        return envio;
    }
    
    /**
     * Obtiene un envío por ID
     * @param envioID ID del envío
     * @return El envío encontrado
     */
    @Transactional(readOnly = true)
    public EnvioReserva obtenerEnvioPorID(Integer envioID) {
        return envioReservaRepository.findById(envioID)
            .orElseThrow(() -> new IllegalArgumentException("Envío no encontrado con ID: " + envioID));
    }
    
    /**
     * Procesa la devolución de mercadería de un envío entregado
     * Regresa los productos al stock y cambia el estado a FINALIZADO
     * @param envioID ID del envío
     * @param usuarioID ID del usuario que realiza la devolución
     * @return El envío actualizado
     * @throws IllegalArgumentException Si el envío no existe o no está entregado
     */
    @Transactional
    public EnvioReserva procesarDevolucionMercaderia(Integer envioID, Integer usuarioID) {
        EnvioReserva envio = envioReservaRepository.findById(envioID)
            .orElseThrow(() -> new IllegalArgumentException("Envío no encontrado con ID: " + envioID));
        
        // Verificar que el envío esté entregado
        if (envio.getEstadoEnvio() != EnvioReserva.EstadoEnvio.ENTREGADO) {
            throw new IllegalArgumentException("Solo se pueden procesar devoluciones de envíos entregados");
        }
        
        // Obtener los detalles de la reserva
        List<ReservaDetalle> detalles = reservaDetalleRepository.findByReservaID(envio.getReservaID());
        
        // Regresar productos al stock
        for (ReservaDetalle detalle : detalles) {
            inventarioMovimientoService.registrarMovimiento(
                detalle.getProductoID(),
                InventarioMovimiento.Tipo.DEVOLUCION,
                detalle.getCantidad(),
                usuarioID,
                "Devolución de Mercadería",
                envio.getReservaID()
            );
        }
        
        // Cambiar estado a FINALIZADO
        envio.setEstadoEnvio(EnvioReserva.EstadoEnvio.FINALIZADO);
        envio = envioReservaRepository.save(envio);
        
        return envio;
    }
}

