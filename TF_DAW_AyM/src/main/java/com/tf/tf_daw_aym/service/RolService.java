package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.Rol;
import com.tf.tf_daw_aym.repository.RolRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RolService {
    
    @Autowired
    private RolRepository rolRepository;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public List<Rol> obtenerTodosLosRoles() {
        return rolRepository.findAll();
    }
    
    public Optional<Rol> obtenerRolPorId(Integer id) {
        return rolRepository.findById(id);
    }
    
    public Rol guardarRol(Rol rol) {
        if (rol.getFechaCreacion() == null) {
            rol.setFechaCreacion(LocalDateTime.now());
        }
        return rolRepository.save(rol);
    }
    
    public Rol crearNuevoRol(String nombre, String descripcion, String estado) {
        // Verificar si ya existe un rol con el mismo nombre
        if (rolRepository.findByNombre(nombre).isPresent()) {
            throw new RuntimeException("Ya existe un rol con el nombre: " + nombre);
        }
        
        Rol rol = new Rol();
        rol.setNombre(nombre);
        rol.setDescripcion(descripcion);
        rol.setActivo(estado.equals("ACTIVO") ? Rol.Estado.ACTIVO : Rol.Estado.INACTIVO);
        rol.setFechaCreacion(LocalDateTime.now());
        rol.setFechaActualizacion(LocalDateTime.now());
        
        return rolRepository.save(rol);
    }
    
    public void eliminarRol(Integer id) {
        rolRepository.deleteById(id);
    }
    
    public Rol actualizarRol(Rol rol) {
        rol.setFechaActualizacion(LocalDateTime.now());
        return rolRepository.save(rol);
    }
    
    public List<Rol> buscarRoles(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return obtenerTodosLosRoles();
        }
        return rolRepository.findByNombreContainingIgnoreCase(termino);
    }
    
    public List<Rol> filtrarPorEstado(String estado) {
        if (estado == null || estado.equals("Todos")) {
            return obtenerTodosLosRoles();
        }
        Rol.Estado estadoEnum = estado.equals("ACTIVO") ? Rol.Estado.ACTIVO : Rol.Estado.INACTIVO;
        return rolRepository.findByActivo(estadoEnum);
    }
    
    @Transactional
    public Rol bloquearRol(Integer id) {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con ID: " + id));
        
        entityManager.refresh(rol);
        
        Rol.Estado estadoActual = rol.getActivo();
        
        if (estadoActual == null) {
            estadoActual = Rol.Estado.ACTIVO;
        }
        
        if (estadoActual == Rol.Estado.INACTIVO) {
            throw new RuntimeException("El rol ya está bloqueado");
        }
        
        rol.setActivo(Rol.Estado.INACTIVO);
        rol.setFechaActualizacion(LocalDateTime.now());
        
        return rolRepository.save(rol);
    }
    
    @Transactional
    public Rol activarRol(Integer id) {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con ID: " + id));
        
        entityManager.refresh(rol);
        
        Rol.Estado estadoActual = rol.getActivo();
        
        if (estadoActual == null) {
            estadoActual = Rol.Estado.INACTIVO;
        }
        
        if (estadoActual == Rol.Estado.ACTIVO) {
            throw new RuntimeException("El rol ya está activo");
        }
        
        rol.setActivo(Rol.Estado.ACTIVO);
        rol.setFechaActualizacion(LocalDateTime.now());
        
        return rolRepository.save(rol);
    }
}

