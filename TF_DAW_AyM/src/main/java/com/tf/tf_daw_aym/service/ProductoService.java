package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.entity.Categoria;
import com.tf.tf_daw_aym.entity.InventarioMovimiento;
import com.tf.tf_daw_aym.repository.ProductoRepository;
import com.tf.tf_daw_aym.repository.CategoriaRepository;
import com.tf.tf_daw_aym.repository.InventarioMovimientoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Autowired
    private InventarioMovimientoRepository inventarioMovimientoRepository;
    
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Registra un nuevo producto en el sistema
     * @param nombre Nombre del producto
     * @param descripcion Descripción del producto
     * @param stockTotal Stock total del producto
     * @param stockMinimo Stock mínimo del producto
     * @param categoriaID ID de la categoría
     * @param activo Estado del producto
     * @param precio Precio del producto
     * @param imagenUrl URL de la imagen del producto
     * @return Producto El producto creado
     * @throws IllegalArgumentException Si la categoría no existe o el nombre ya existe en la categoría
     */
    @Transactional
    public Producto registrarProducto(String nombre, String descripcion, Integer stockTotal, 
                                     Integer stockMinimo, Integer categoriaID, Boolean activo, Double precio, String imagenUrl) {
        // Verificar que la categoría existe
        Optional<Categoria> categoriaOpt = categoriaRepository.findById(categoriaID);
        if (!categoriaOpt.isPresent()) {
            throw new IllegalArgumentException("La categoría seleccionada no existe");
        }
        
        // Verificar que el nombre no existe en la misma categoría
        if (productoRepository.findByNombreAndCategoriaID(nombre, categoriaID).isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto con ese nombre en la categoría seleccionada");
        }
        
        // Validar stock
        if (stockTotal < 0) {
            throw new IllegalArgumentException("El stock total no puede ser negativo");
        }
        if (stockMinimo < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        if (stockMinimo > stockTotal) {
            throw new IllegalArgumentException("El stock mínimo no puede ser mayor al stock total");
        }
        
        // Validar precio
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        
        // Crear nuevo producto
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setStockTotal(stockTotal);
        producto.setStockMinimo(stockMinimo);
        producto.setCategoria(categoriaOpt.get()); // Usar el objeto Categoria completo
        producto.setActivo(activo);
        producto.setPrecio(precio); // Establecer el precio
        producto.setImagenUrl(imagenUrl); // Establecer la URL de la imagen
        // Las fechas y usuarioCreador se establecen automáticamente en el constructor

        // Guardar el producto primero para obtener su ID
        Producto productoGuardado = productoRepository.save(producto);
        
        // Si el stock total es mayor a 0, registrar un movimiento de inventario de tipo ENTRADA
        if (stockTotal != null && stockTotal > 0) {
            InventarioMovimiento movimiento = new InventarioMovimiento();
            movimiento.setProductoID(productoGuardado.getProductoID());
            movimiento.setTipo(InventarioMovimiento.Tipo.ENTRADA);
            movimiento.setCantidad(stockTotal);
            movimiento.setUsuarioID(1); // Usuario por defecto (puedes ajustar esto según tu lógica de autenticación)
            movimiento.setFecha(LocalDateTime.now());
            movimiento.setObservaciones("Carga inicial producto id " + productoGuardado.getProductoID());
            
            inventarioMovimientoRepository.save(movimiento);
        }
        
        return productoGuardado;
    }

    /**
     * Obtiene todos los productos
     * @return Lista de todos los productos
     */
    @Transactional(readOnly = true)
    public List<Producto> obtenerTodosLosProductos() {
        return productoRepository.findAll();
    }

    /**
     * Obtiene productos activos
     * @return Lista de productos activos
     */
    @Transactional(readOnly = true)
    public List<Producto> obtenerProductosActivos() {
        return productoRepository.findByActivo(true);
    }

    /**
     * Busca un producto por ID
     * @param productoID ID del producto
     * @return Optional del producto si existe
     */
    @Transactional(readOnly = true)
    public Optional<Producto> buscarPorId(Long productoID) {
        return productoRepository.findById(productoID);
    }

    /**
     * Busca productos por categoría
     * @param categoriaID ID de la categoría
     * @return Lista de productos de la categoría
     */
    @Transactional(readOnly = true)
    public List<Producto> buscarPorCategoria(Integer categoriaID) {
        return productoRepository.findByCategoriaID(categoriaID);
    }

    /**
     * Actualiza un producto existente
     * @param producto El producto con los datos actualizados
     * @return Producto El producto actualizado
     */
    @Transactional
    public Producto actualizarProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    /**
     * Cambia el estado de un producto (activo/inactivo)
     * @param productoID ID del producto
     * @param activo Nuevo estado
     * @return Producto El producto actualizado
     * @throws IllegalArgumentException Si el producto no existe
     */
    @Transactional
    public Producto cambiarEstadoProducto(Long productoID, Boolean activo) {
        Producto producto = productoRepository.findById(productoID)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + productoID));
        producto.setActivo(activo);
        return productoRepository.save(producto);
    }

    /**
     * Obtiene todas las categorías ordenadas por nombre
     * @return Lista de categorías ordenadas por nombre
     */
    @Transactional(readOnly = true)
    public List<Categoria> obtenerCategoriasOrdenadas() {
        try {
            // Obtener todas las categorías
            List<Categoria> categorias = categoriaRepository.findAll();
            
            // Si no hay categorías, crear algunas de prueba
            if (categorias.isEmpty()) {
                crearCategoriasDePrueba();
                categorias = categoriaRepository.findAll();
            }
            
            // Ordenar por nombre
            categorias.sort((c1, c2) -> c1.getNombre().compareToIgnoreCase(c2.getNombre()));
            
            return categorias;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Crea categorías de prueba si no existen
     */
    @Transactional
    public void crearCategoriasDePrueba() {
        try {
            // Verificar si ya existen categorías
            if (categoriaRepository.count() > 0) {
                return;
            }
            
            // Crear categorías de prueba
            Categoria categoria1 = new Categoria("General", "Categoría general para todos los productos");
            Categoria categoria2 = new Categoria("Bodas", "Productos y servicios para bodas");
            Categoria categoria3 = new Categoria("Cumpleaños", "Productos para celebraciones de cumpleaños");
            Categoria categoria4 = new Categoria("Eventos Corporativos", "Productos para eventos empresariales");
            Categoria categoria5 = new Categoria("Decoración General", "Productos de decoración general");
            
            categoriaRepository.save(categoria1);
            categoriaRepository.save(categoria2);
            categoriaRepository.save(categoria3);
            categoriaRepository.save(categoria4);
            categoriaRepository.save(categoria5);
        } catch (Exception e) {
        }
    }

    /**
     * Busca productos con stock bajo
     * @return Lista de productos con stock bajo
     */
    @Transactional(readOnly = true)
    public List<Producto> obtenerProductosConStockBajo() {
        return productoRepository.findProductosConStockBajo();
    }

    /**
     * Cuenta productos activos
     * @return Número de productos activos
     */
    @Transactional(readOnly = true)
    public long contarProductosActivos() {
        return productoRepository.countProductosActivos();
    }
    
    /**
     * Bloquea un producto cambiando su estado activo a false
     * @param id ID del producto a bloquear
     * @return Producto El producto bloqueado
     * @throws RuntimeException Si el producto no existe o ya está bloqueado
     */
    @Transactional
    public Producto bloquearProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        
        entityManager.refresh(producto);
        
        Boolean activoActual = producto.getActivo();
        
        if (activoActual == null || activoActual == false) {
            throw new RuntimeException("El producto ya está bloqueado");
        }
        
        producto.setActivo(false);
        producto.setFechaActualizacion(LocalDateTime.now());
        producto.setUsuarioModificador("Admin");
        
        return productoRepository.save(producto);
    }
    
    /**
     * Activa un producto cambiando su estado activo a true
     * @param id ID del producto a activar
     * @return Producto El producto activado
     * @throws RuntimeException Si el producto no existe o ya está activo
     */
    @Transactional
    public Producto activarProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        
        entityManager.refresh(producto);
        
        Boolean activoActual = producto.getActivo();
        
        if (activoActual == null) {
            activoActual = false;
        }
        
        if (activoActual == true) {
            throw new RuntimeException("El producto ya está activo");
        }
        
        producto.setActivo(true);
        producto.setFechaActualizacion(LocalDateTime.now());
        producto.setUsuarioModificador("Admin");
        
        return productoRepository.save(producto);
    }
    
    /**
     * Elimina un producto del sistema
     * @param id ID del producto a eliminar
     * @throws RuntimeException Si el producto no existe
     */
    @Transactional
    public void eliminarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado con ID: " + id);
        }
        productoRepository.deleteById(id);
    }
}
