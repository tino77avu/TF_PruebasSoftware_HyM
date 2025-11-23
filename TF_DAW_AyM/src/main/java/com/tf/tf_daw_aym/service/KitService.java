package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.Categoria;
import com.tf.tf_daw_aym.entity.KitDetalleProducto;
import com.tf.tf_daw_aym.entity.KitProducto;
import com.tf.tf_daw_aym.entity.KitProductoView;
import com.tf.tf_daw_aym.entity.Producto;
import com.tf.tf_daw_aym.model.KitDetalleDto;
import com.tf.tf_daw_aym.model.KitDetalleProductoDto;
import com.tf.tf_daw_aym.model.KitDetalleRequest;
import com.tf.tf_daw_aym.repository.CategoriaRepository;
import com.tf.tf_daw_aym.repository.KitProductoRepository;
import com.tf.tf_daw_aym.repository.KitProductoViewRepository;
import com.tf.tf_daw_aym.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class KitService {

    private static final Path KITS_IMAGE_PATH = Paths.get("src/main/resources/static/images/kits");

    @Autowired
    private KitProductoViewRepository kitProductoViewRepository;

    @Autowired
    private KitProductoRepository kitProductoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public List<KitProductoView> obtenerKits() {
        return kitProductoViewRepository.findAll()
            .stream()
            .peek(kit -> kit.setImagen(normalizarRutaImagen(kit.getImagen())))
            .sorted(Comparator
                .comparing(KitProductoView::getCategoriaNombre, Comparator.nullsLast(String::compareToIgnoreCase))
                .thenComparing(KitProductoView::getNombre, Comparator.nullsLast(String::compareToIgnoreCase)))
            .collect(Collectors.toList());
    }

    public java.util.Map<Long, Boolean> obtenerEstadosKits(List<KitProductoView> kits) {
        if (kits == null || kits.isEmpty()) {
            return java.util.Collections.emptyMap();
        }

        java.util.List<Integer> ids = kits.stream()
            .map(KitProductoView::getKitProductoID)
            .filter(java.util.Objects::nonNull)
            .map(Long::intValue)
            .toList();

        if (ids.isEmpty()) {
            return java.util.Collections.emptyMap();
        }

        return kitProductoRepository.findAllById(ids).stream()
            .collect(java.util.stream.Collectors.toMap(
                kit -> kit.getKitProductoID().longValue(),
                kit -> Boolean.TRUE.equals(kit.getActivo())
            ));
    }

    public List<String> obtenerCategoriasDisponibles(List<KitProductoView> kits) {
        if (kits == null) {
            kits = kitProductoViewRepository.findAll();
        }
        Set<String> categorias = kits.stream()
            .map(KitProductoView::getCategoriaNombre)
            .filter(nombre -> nombre != null && !nombre.isBlank())
            .collect(Collectors.toCollection(java.util.TreeSet::new));
        return categorias.stream().toList();
    }

    public BigDecimal calcularMontoPromedio(List<KitProductoView> kits) {
        if (kits == null || kits.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal suma = kits.stream()
            .map(KitProductoView::getTotalFinal)
            .filter(total -> total != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return suma.divide(BigDecimal.valueOf(kits.size()), 2, java.math.RoundingMode.HALF_UP);
    }

    @Transactional
    public KitProducto crearKit(String nombre,
                                String descripcion,
                                Integer categoriaId,
                                BigDecimal descuentoPct,
                                Boolean activo,
                                MultipartFile imagen,
                                List<KitDetalleRequest> detalles) {

        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("Debe registrar al menos un producto en el kit.");
        }

        Categoria categoria = categoriaRepository.findById(categoriaId)
            .orElseThrow(() -> new IllegalArgumentException("La categoría seleccionada no existe."));

        KitProducto kit = new KitProducto();
        kit.setCodigo(generarCodigoTemporal());
        kit.setNombre(nombre);
        kit.setDescripcion(descripcion);
        kit.setCategoria(categoria);
        kit.setActivo(activo != null ? activo : Boolean.TRUE);
        kit.setDescuentoPct(descuentoPct != null ? descuentoPct : BigDecimal.ZERO);

        String imagenUrl = almacenarImagen(imagen);
        kit.setImagen(imagenUrl);

        BigDecimal total = BigDecimal.ZERO;

        for (KitDetalleRequest detalleRequest : detalles) {
            if (detalleRequest.getProductoId() == null) {
                throw new IllegalArgumentException("El detalle del kit debe incluir el producto seleccionado.");
            }
            Producto producto = productoRepository.findById(detalleRequest.getProductoId())
                .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado no existe."));

            Integer cantidad = detalleRequest.getCantidad();
            if (cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
            }

            BigDecimal precioUnitario = producto.getPrecio() != null
                ? BigDecimal.valueOf(producto.getPrecio())
                : BigDecimal.ZERO;
            BigDecimal subtotalCalculado = precioUnitario.multiply(BigDecimal.valueOf(cantidad));

            KitDetalleProducto detalle = new KitDetalleProducto();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);

            kit.agregarDetalle(detalle);
            total = total.add(subtotalCalculado);
        }

        kit.setPrecioTotal(total);

        KitProducto kitGuardado = kitProductoRepository.save(kit);
        kitGuardado.setCodigo(generarCodigoPorId(kitGuardado.getKitProductoID()));
        kitGuardado = kitProductoRepository.save(kitGuardado);
        kitProductoRepository.flush();
        return kitGuardado;
    }

    private String generarCodigoTemporal() {
        return "PEND-" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    private String generarCodigoPorId(Integer id) {
        return String.format("KIT%06d", id != null ? id : 0);
    }

    @Transactional(readOnly = true)
    public KitDetalleDto obtenerDetalleKit(Integer kitId) {
        KitProducto kit = kitProductoRepository.findById(kitId)
            .orElseThrow(() -> new IllegalArgumentException("El kit solicitado no existe."));

        List<KitDetalleProductoDto> productos = kit.getDetalles().stream().map(detalle -> {
            Double precioProducto = detalle.getPrecioUnitario() != null ? detalle.getPrecioUnitario().doubleValue() : 0.0;
            java.math.BigDecimal subtotal = detalle.getSubtotal() != null
                ? detalle.getSubtotal()
                : java.math.BigDecimal.valueOf(precioProducto).multiply(java.math.BigDecimal.valueOf(detalle.getCantidad()));

            return new KitDetalleProductoDto(
                detalle.getProducto() != null ? detalle.getProducto().getProductoID() : null,
                detalle.getProducto() != null ? detalle.getProducto().getNombre() : "Producto",
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                subtotal
            );
        }).toList();

        java.math.BigDecimal total = kit.getPrecioTotal() != null ? kit.getPrecioTotal() : java.math.BigDecimal.ZERO;
        java.math.BigDecimal descuentoPorcentaje = kit.getDescuentoPct() != null ? kit.getDescuentoPct() : java.math.BigDecimal.ZERO;
        java.math.BigDecimal descuentoMonto = total.multiply(descuentoPorcentaje).divide(java.math.BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        java.math.BigDecimal precioFinal = total.subtract(descuentoMonto);
        String imagenNormalizada = normalizarRutaImagen(kit.getImagen());

        return new KitDetalleDto(
            kit.getKitProductoID(),
            kit.getCodigo(),
            kit.getNombre(),
            kit.getDescripcion(),
            kit.getCategoria() != null ? kit.getCategoria().getNombre() : "Sin categoría",
            total,
            descuentoPorcentaje,
            descuentoMonto,
            precioFinal,
            kit.getActivo(),
            imagenNormalizada,
            productos
        );
    }

    private String almacenarImagen(MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) {
            return null;
        }

        if (imagen.getContentType() == null || !imagen.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("El archivo seleccionado debe ser una imagen válida.");
        }

        if (imagen.getSize() > 2 * 1024 * 1024L) {
            throw new IllegalArgumentException("La imagen supera el tamaño máximo permitido (2 MB).");
        }

        try {
            Files.createDirectories(KITS_IMAGE_PATH);
            String extension = obtenerExtension(imagen.getOriginalFilename());
            String nombreArchivo = UUID.randomUUID() + (extension != null ? extension : "");
            Path destino = KITS_IMAGE_PATH.resolve(nombreArchivo);
            Files.copy(imagen.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/images/kits/" + nombreArchivo;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen del kit.", e);
        }
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo == null) {
            return null;
        }
        int indice = nombreArchivo.lastIndexOf('.');
        if (indice >= 0) {
            return nombreArchivo.substring(indice);
        }
        return null;
    }

    private String normalizarRutaImagen(String rutaImagen) {
        if (!StringUtils.hasText(rutaImagen)) {
            return null;
        }

        String ruta = rutaImagen.trim()
            .replace("\\", "/");

        if (ruta.startsWith("http://") || ruta.startsWith("https://") || ruta.startsWith("data:")) {
            return ruta;
        }

        if (ruta.startsWith("file:")) {
            ruta = ruta.substring("file:".length());
            ruta = ruta.replace("\\", "/");
        }

        int indiceStatic = ruta.indexOf("/static/");
        if (indiceStatic >= 0) {
            ruta = ruta.substring(indiceStatic + "/static".length());
        }

        int indiceImagenes = ruta.indexOf("/images/");
        if (indiceImagenes >= 0) {
            ruta = ruta.substring(indiceImagenes);
        } else {
            indiceImagenes = ruta.indexOf("images/");
            if (indiceImagenes >= 0) {
                ruta = "/" + ruta.substring(indiceImagenes);
            }
        }

        if (ruta.startsWith("/img/") || ruta.startsWith("/images/")) {
            return ruta.replaceAll("/+", "/");
        }

        if (ruta.startsWith("img/") || ruta.startsWith("images/")) {
            ruta = "/" + ruta;
            return ruta.replaceAll("/+", "/");
        }

        ruta = "/images/kits/" + ruta;
        return ruta.replaceAll("/+", "/");
    }

    @Transactional
    public boolean cambiarEstadoKit(Integer kitId, boolean activo) {
        KitProducto kit = kitProductoRepository.findById(kitId)
            .orElseThrow(() -> new IllegalArgumentException("El kit solicitado no existe."));
        
        Boolean estadoActual = kit.getActivo();
        if (estadoActual == null) {
            estadoActual = true;
        }
        
        if (estadoActual.equals(activo)) {
            if (activo) {
                throw new IllegalStateException("El kit ya está activo.");
            } else {
                throw new IllegalStateException("El kit ya está bloqueado.");
            }
        }
        
        kit.setActivo(activo);
        kitProductoRepository.save(kit);
        return activo;
    }
}
