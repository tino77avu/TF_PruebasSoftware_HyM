package com.tf.tf_daw_aym.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class EventoResumen {

    private Long id;
    private String cliente;
    private String direccion;
    private LocalDate fechaEvento;
    private LocalTime horaEvento;
    private String estado;
    private int cantidadProductos;
    private double montoEstimado;

    public EventoResumen() {
    }

    public EventoResumen(Long id, String cliente, String direccion, LocalDate fechaEvento,
                         LocalTime horaEvento, String estado, int cantidadProductos, double montoEstimado) {
        this.id = id;
        this.cliente = cliente;
        this.direccion = direccion;
        this.fechaEvento = fechaEvento;
        this.horaEvento = horaEvento;
        this.estado = estado;
        this.cantidadProductos = cantidadProductos;
        this.montoEstimado = montoEstimado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaEvento() {
        return fechaEvento;
    }

    public void setFechaEvento(LocalDate fechaEvento) {
        this.fechaEvento = fechaEvento;
    }

    public LocalTime getHoraEvento() {
        return horaEvento;
    }

    public void setHoraEvento(LocalTime horaEvento) {
        this.horaEvento = horaEvento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getCantidadProductos() {
        return cantidadProductos;
    }

    public void setCantidadProductos(int cantidadProductos) {
        this.cantidadProductos = cantidadProductos;
    }

    public double getMontoEstimado() {
        return montoEstimado;
    }

    public void setMontoEstimado(double montoEstimado) {
        this.montoEstimado = montoEstimado;
    }
}
