package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.Categoria;
import com.tf.tf_daw_aym.repository.CategoriaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CategoriaService {
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public List<Categoria> obtenerTodasLasCategorias() {
        return categoriaRepository.findAll();
    }
    
    public Optional<Categoria> obtenerCategoriaPorId(Integer id) {
        return categoriaRepository.findById(id);
    }
    
    public Categoria guardarCategoria(Categoria categoria) {
        // Establecer fechas y usuario si no están establecidas
        if (categoria.getFechaCreacion() == null) {
            categoria.setFechaCreacion(LocalDateTime.now());
        }
        categoria.setFechaActualizacion(LocalDateTime.now());
        
        return categoriaRepository.save(categoria);
    }
    
    public Categoria crearNuevaCategoria(String nombre, String descripcion, String estado, String usuarioCreador) {
        // Verificar si ya existe una categoría con el mismo nombre
        if (categoriaRepository.findByNombre(nombre).isPresent()) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + nombre);
        }
        
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        categoria.setEstado(estado.equals("ACTIVO") ? Categoria.Estado.ACTIVO : Categoria.Estado.INACTIVO);
        categoria.setActivo(estado.equals("ACTIVO"));
        categoria.setUsuarioCreador(usuarioCreador);
        categoria.setFechaCreacion(LocalDateTime.now());
        categoria.setFechaActualizacion(LocalDateTime.now());
        
        return categoriaRepository.save(categoria);
    }
    
    public void eliminarCategoria(Integer id) {
        categoriaRepository.deleteById(id);
    }
    
    public Categoria actualizarCategoria(Categoria categoria) {
        categoria.setFechaActualizacion(LocalDateTime.now());
        return categoriaRepository.save(categoria);
    }
    
    public List<Categoria> buscarCategorias(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return obtenerTodasLasCategorias();
        }
        return categoriaRepository.findByNombreContainingIgnoreCase(termino);
    }
    
    public List<Categoria> filtrarPorEstado(String estado) {
        if (estado == null || estado.equals("Todos")) {
            return obtenerTodasLasCategorias();
        }
        Boolean activo = estado.equals("ACTIVO");
        return categoriaRepository.findByActivo(activo);
    }
    
    @Transactional
    public Categoria bloquearCategoria(Integer id) {
        // Obtener la categoría desde la base de datos
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));
        
        // Forzar la recarga desde la base de datos para obtener el valor actual
        entityManager.refresh(categoria);
        
        // Verificar el estado actual desde la base de datos
        // En la BD: activo = 1 (true) significa activo, activo = 0 (false) significa bloqueado
        Boolean activoActual = categoria.getActivo();
        
        // Validación explícita: Si activo es null, asumir que está activo (por defecto = 1)
        if (activoActual == null) {
            activoActual = true; // Equivale a activo = 1 en la BD
        }
        
        // Validación: Si activo = 0 (false) en la BD, la categoría ya está bloqueada
        if (activoActual == false || activoActual.equals(false)) {
            // activo = 0 en la BD significa que ya está bloqueada
            throw new RuntimeException("La categoría ya está bloqueada");
        }
        
        // Si llegamos aquí, activo = 1 (true), entonces procedemos a bloquear
        // Sincronizar ambos campos: Activo y Estado
        // Cambiar activo de 1 a 0 en la BD (false = 0)
        categoria.setActivo(false); // false = 0 en la BD
        // Cambiar estado a INACTIVO (sincronizado con Activo)
        categoria.setEstado(Categoria.Estado.INACTIVO);
        categoria.setFechaActualizacion(LocalDateTime.now());
        
        return categoriaRepository.save(categoria);
    }
    
    @Transactional
    public Categoria activarCategoria(Integer id) {
        // Obtener la categoría desde la base de datos
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));
        
        // Forzar la recarga desde la base de datos para obtener el valor actual
        entityManager.refresh(categoria);
        
        // Verificar el estado actual desde la base de datos
        // En la BD: activo = 1 (true) significa activo, activo = 0 (false) significa bloqueado
        Boolean activoActual = categoria.getActivo();
        
        // Validación explícita: Si activo es null, asumir que está inactivo
        if (activoActual == null) {
            activoActual = false; // Equivale a activo = 0 en la BD
        }
        
        // Validación: Si activo = 1 (true) en la BD, la categoría ya está activa
        if (activoActual == true || activoActual.equals(true)) {
            // activo = 1 en la BD significa que ya está activa
            throw new RuntimeException("La categoría ya está activa");
        }
        
        // Si llegamos aquí, activo = 0 (false), entonces procedemos a activar
        // Sincronizar ambos campos: Activo y Estado
        // Cambiar activo de 0 a 1 en la BD (true = 1)
        categoria.setActivo(true); // true = 1 en la BD
        // Cambiar estado a ACTIVO (sincronizado con Activo)
        categoria.setEstado(Categoria.Estado.ACTIVO);
        categoria.setFechaActualizacion(LocalDateTime.now());
        
        return categoriaRepository.save(categoria);
    }
}
