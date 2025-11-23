package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.model.EventoResumen;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class EventService {

    private static final List<String> ESTADOS_PREDETERMINADOS = List.of(
        "PROGRAMADO",
        "EN PROCESO",
        "COMPLETADO",
        "CANCELADO"
    );

    private final List<EventoResumen> eventos = new CopyOnWriteArrayList<>();
    private final AtomicLong secuencia = new AtomicLong(1);

    public EventService() {
        // Datos de ejemplo para la grilla inicial
        registrarEventoDemo("María Rodríguez", "Av. Primavera 456", LocalDate.now().plusDays(5), LocalTime.of(19, 0), "PROGRAMADO", 6, 1250.00);
        registrarEventoDemo("Carlos Pérez", "Jr. Las Camelias 234", LocalDate.now().plusDays(2), LocalTime.of(17, 30), "EN PROCESO", 4, 780.50);
        registrarEventoDemo("Ana Torres", "Calle Los Olivos 321", LocalDate.now().minusDays(1), LocalTime.of(15, 0), "COMPLETADO", 8, 1520.90);
        registrarEventoDemo("Luis Gómez", "Av. La Marina 789", LocalDate.now().plusDays(10), LocalTime.of(20, 0), "PROGRAMADO", 5, 960.00);
    }

    private void registrarEventoDemo(String cliente, String direccion, LocalDate fecha, LocalTime hora,
                                     String estado, int productos, double monto) {
        EventoResumen evento = new EventoResumen(
            secuencia.getAndIncrement(),
            cliente,
            direccion,
            fecha,
            hora,
            estado,
            productos,
            monto
        );
        eventos.add(evento);
    }

    public EventoResumen registrarEvento(String cliente, String direccion, LocalDate fecha, LocalTime hora,
                                         int productos, double montoEstimado) {
        EventoResumen evento = new EventoResumen(
            secuencia.getAndIncrement(),
            cliente,
            direccion,
            fecha,
            hora,
            "PROGRAMADO",
            productos,
            montoEstimado
        );
        eventos.add(evento);
        return evento;
    }

    public List<EventoResumen> listarEventos(String clienteFiltro, LocalDate fechaFiltro, String estadoFiltro) {
        return eventos.stream()
            .filter(evento -> clienteFiltro == null || clienteFiltro.isBlank()
                || evento.getCliente().equalsIgnoreCase(clienteFiltro))
            .filter(evento -> fechaFiltro == null || fechaFiltro.equals(evento.getFechaEvento()))
            .filter(evento -> estadoFiltro == null || estadoFiltro.isBlank()
                || evento.getEstado().equalsIgnoreCase(estadoFiltro))
            .sorted(Comparator
                .comparing(EventoResumen::getFechaEvento, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(EventoResumen::getHoraEvento, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(EventoResumen::getId))
            .collect(Collectors.toList());
    }

    public List<String> obtenerClientesDisponibles() {
        Set<String> clientes = eventos.stream()
            .map(EventoResumen::getCliente)
            .filter(nombre -> nombre != null && !nombre.isBlank())
            .collect(Collectors.toCollection(java.util.TreeSet::new));
        return new ArrayList<>(clientes);
    }

    public List<String> obtenerEstadosDisponibles() {
        return new ArrayList<>(ESTADOS_PREDETERMINADOS);
    }

    public double obtenerMontoTotal(List<EventoResumen> eventosFiltrados) {
        return eventosFiltrados.stream()
            .mapToDouble(EventoResumen::getMontoEstimado)
            .sum();
    }

    public long contarPorEstado(List<EventoResumen> eventosFiltrados, String estado) {
        if (estado == null || estado.isBlank()) {
            return eventosFiltrados.size();
        }
        return eventosFiltrados.stream()
            .filter(evento -> estado.equalsIgnoreCase(evento.getEstado()))
            .count();
    }

    public List<EventoResumen> obtenerTodos() {
        return Collections.unmodifiableList(eventos);
    }
}
