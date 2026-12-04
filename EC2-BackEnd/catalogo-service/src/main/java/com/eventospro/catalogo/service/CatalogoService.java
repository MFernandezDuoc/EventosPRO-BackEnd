package com.eventospro.catalogo.service;

import com.eventospro.catalogo.domain.Categoria;
import com.eventospro.catalogo.domain.Orden;
import com.eventospro.catalogo.domain.OrdenItem;
import com.eventospro.catalogo.domain.Producto;
import com.eventospro.catalogo.dto.CategoriaRequest;
import com.eventospro.catalogo.dto.OrdenItemRequest;
import com.eventospro.catalogo.dto.OrdenRequest;
import com.eventospro.catalogo.dto.ProductoRequest;
import com.eventospro.catalogo.dto.ReporteTienda;
import com.eventospro.catalogo.repository.CategoriaRepository;
import com.eventospro.catalogo.repository.OrdenRepository;
import com.eventospro.catalogo.repository.ProductoRepository;
import com.eventospro.catalogo.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Service
@Transactional
public class CatalogoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final OrdenRepository ordenRepository;

    public CatalogoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           OrdenRepository ordenRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.ordenRepository = ordenRepository;
    }

    // ---------------- Productos ----------------

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto obtenerProducto(String idOCodigo) {
        return productoRepository.findById(idOCodigo)
                .orElseGet(() -> productoRepository.findByCodigo(idOCodigo)
                        .orElseThrow(() -> ApiException.notFound("Producto no encontrado")));
    }

    public List<Producto> listarOfertas() {
        return productoRepository.findByOfertaTrue();
    }

    public List<Producto> listarPorCategoria(String categoria) {
        return productoRepository.findByCategoriaIgnoreCase(categoria);
    }

    public Producto crearProducto(ProductoRequest request) {
        validarProducto(request);
        if (productoRepository.findByCodigo(request.getCodigo()).isPresent()) {
            throw ApiException.conflict("Código de producto ya existente");
        }
        Producto producto = new Producto();
        producto.setId(nextId("PRO-", 1, productoRepository::existsById));
        aplicarProducto(producto, request);
        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(String idOCodigo, ProductoRequest request) {
        Producto producto = obtenerProducto(idOCodigo);
        validarProducto(request);
        productoRepository.findByCodigo(request.getCodigo())
                .filter(otro -> !otro.getId().equals(producto.getId()))
                .ifPresent(otro -> {
                    throw ApiException.conflict("Código de producto ya existente");
                });
        aplicarProducto(producto, request);
        return productoRepository.save(producto);
    }

    public void eliminarProducto(String idOCodigo) {
        productoRepository.delete(obtenerProducto(idOCodigo));
    }

    private void aplicarProducto(Producto producto, ProductoRequest request) {
        producto.setCodigo(request.getCodigo().trim());
        producto.setNombre(request.getNombre().trim());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setCategoria(request.getCategoria());
        producto.setTipo(request.getTipo());
        producto.setCapacidad(request.getCapacidad());
        producto.setEquipamiento(request.getEquipamiento());
        producto.setImagen(request.getImagen());
        producto.setOferta(request.isOferta());
        producto.setDestacado(request.isDestacado());
    }

    private void validarProducto(ProductoRequest request) {
        if (request == null) {
            throw ApiException.badRequest("Producto requerido");
        }
        if (esBlanco(request.getCodigo())) {
            throw ApiException.badRequest("Código requerido");
        }
        if (esBlanco(request.getNombre())) {
            throw ApiException.badRequest("Nombre requerido");
        }
        if (request.getPrecio() < 0) {
            throw ApiException.badRequest("Precio inválido");
        }
        if (request.getStock() < 0) {
            throw ApiException.badRequest("Stock inválido");
        }
    }

    // ---------------- Categorías ----------------

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    public Categoria obtenerCategoria(String id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Categoría no encontrada"));
    }

    public Categoria crearCategoria(CategoriaRequest request) {
        validarCategoria(request);
        Categoria categoria = new Categoria();
        categoria.setId(nextId("CAT-", 5, categoriaRepository::existsById));
        aplicarCategoria(categoria, request);
        return categoriaRepository.save(categoria);
    }

    public Categoria actualizarCategoria(String id, CategoriaRequest request) {
        Categoria categoria = obtenerCategoria(id);
        validarCategoria(request);
        aplicarCategoria(categoria, request);
        return categoriaRepository.save(categoria);
    }

    public void eliminarCategoria(String id) {
        categoriaRepository.delete(obtenerCategoria(id));
    }

    private void aplicarCategoria(Categoria categoria, CategoriaRequest request) {
        categoria.setCodigo(request.getCodigo().trim());
        categoria.setNombre(request.getNombre().trim());
        categoria.setDescripcion(request.getDescripcion());
    }

    private void validarCategoria(CategoriaRequest request) {
        if (request == null) {
            throw ApiException.badRequest("Categoría requerida");
        }
        if (esBlanco(request.getCodigo())) {
            throw ApiException.badRequest("Código requerido");
        }
        if (esBlanco(request.getNombre())) {
            throw ApiException.badRequest("Nombre requerido");
        }
    }

    // ---------------- Órdenes ----------------

    public List<Orden> listarOrdenes() {
        return ordenRepository.findAll();
    }

    public Orden obtenerOrden(String id) {
        return ordenRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Orden no encontrada"));
    }

    public static final String ESTADO_DEVUELTA = "Devuelta";

    public Orden crearOrden(OrdenRequest request) {
        Orden orden = new Orden();
        orden.setId(nextId("BO-", 1001, ordenRepository::existsById));
        aplicarOrden(orden, request);
        descontarStock(orden.getItems());
        return ordenRepository.save(orden);
    }

    public Orden devolverOrden(String id) {
        Orden orden = obtenerOrden(id);
        if (ESTADO_DEVUELTA.equalsIgnoreCase(orden.getEstado())) {
            throw ApiException.conflict("La orden ya fue devuelta");
        }
        reponerStock(orden.getItems());
        orden.setEstado(ESTADO_DEVUELTA);
        return ordenRepository.save(orden);
    }

    public Orden actualizarOrden(String id, OrdenRequest request) {
        Orden orden = obtenerOrden(id);
        aplicarOrden(orden, request);
        return ordenRepository.save(orden);
    }

    public void eliminarOrden(String id) {
        ordenRepository.delete(obtenerOrden(id));
    }

    private void aplicarOrden(Orden orden, OrdenRequest request) {
        if (request == null) {
            throw ApiException.badRequest("Orden requerida");
        }
        if (request.getItems() == null) {
            throw ApiException.badRequest("Ítems requeridos");
        }

        List<OrdenItem> items = new ArrayList<>();
        long total = 0;
        for (OrdenItemRequest item : request.getItems()) {
            if (item == null) {
                continue;
            }
            if (item.getCantidad() <= 0) {
                throw ApiException.badRequest("Cantidad inválida");
            }
            if (item.getPrecio() < 0) {
                throw ApiException.badRequest("Precio inválido");
            }
            items.add(new OrdenItem(
                    valorOCadenaVacia(item.getCodigo()),
                    valorOCadenaVacia(item.getNombre()),
                    item.getCantidad(),
                    item.getPrecio()));
            total += item.getPrecio() * (long) item.getCantidad();
        }

        orden.setFecha(request.getFecha() == null ? LocalDate.now() : request.getFecha());
        orden.setCliente(valorOCadenaVacia(request.getCliente()));
        orden.setEmail(valorOCadenaVacia(request.getEmail()));
        orden.setEstado(valorOCadenaVacia(request.getEstado()));
        orden.setDireccion(valorOCadenaVacia(request.getDireccion()));
        orden.setItems(items);
        // El backend siempre recalcula el total; se ignora cualquier total enviado por el cliente.
        orden.setTotal(total);
    }

    // ---------------- Reportes ----------------

    public ReporteTienda reporteTienda() {
        List<Producto> productos = productoRepository.findAll();
        List<Orden> ordenes = ordenRepository.findAll();

        long totalVentas = ordenes.stream().mapToLong(Orden::getTotal).sum();
        long valorInventario = productos.stream()
                .mapToLong(producto -> producto.getPrecio() * (long) producto.getStock())
                .sum();

        List<Producto> criticos = productos.stream()
                .filter(producto -> producto.getStock() < 50)
                .toList();
        List<Producto> destacados = productos.stream()
                .filter(Producto::isDestacado)
                .toList();

        return new ReporteTienda(totalVentas, valorInventario, criticos, destacados,
                ordenes.size(), productos.size());
    }

    // ---------------- Stock ----------------

    private void descontarStock(List<OrdenItem> items) {
        Map<String, Integer> cantidades = cantidadesPorCodigo(items);

        // Primero se valida todo el pedido para no dejar stock descontado a medias.
        for (Map.Entry<String, Integer> entrada : cantidades.entrySet()) {
            Producto producto = buscarProducto(entrada.getKey());
            if (producto == null) {
                continue;
            }
            if (producto.getStock() < entrada.getValue()) {
                throw ApiException.conflict("Stock insuficiente para " + producto.getNombre()
                        + " (disponible: " + producto.getStock() + ", solicitado: " + entrada.getValue() + ")");
            }
        }

        for (Map.Entry<String, Integer> entrada : cantidades.entrySet()) {
            Producto producto = buscarProducto(entrada.getKey());
            if (producto == null) {
                continue;
            }
            producto.setStock(producto.getStock() - entrada.getValue());
            productoRepository.save(producto);
        }
    }

    private void reponerStock(List<OrdenItem> items) {
        for (Map.Entry<String, Integer> entrada : cantidadesPorCodigo(items).entrySet()) {
            Producto producto = buscarProducto(entrada.getKey());
            if (producto == null) {
                continue;
            }
            producto.setStock(producto.getStock() + entrada.getValue());
            productoRepository.save(producto);
        }
    }

    private Map<String, Integer> cantidadesPorCodigo(List<OrdenItem> items) {
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        if (items == null) {
            return cantidades;
        }
        for (OrdenItem item : items) {
            if (item == null || esBlanco(item.getCodigo())) {
                continue;
            }
            cantidades.merge(item.getCodigo(), item.getCantidad(), Integer::sum);
        }
        return cantidades;
    }

    private Producto buscarProducto(String codigo) {
        return productoRepository.findByCodigo(codigo)
                .or(() -> productoRepository.findById(codigo))
                .orElse(null);
    }

    // ---------------- Utilidades ----------------

    private String nextId(String prefijo, int desde, Predicate<String> existe) {
        int numero = desde;
        while (existe.test(prefijo + numero)) {
            numero++;
        }
        return prefijo + numero;
    }

    private boolean esBlanco(String valor) {
        return valor == null || valor.isBlank();
    }

    private String valorOCadenaVacia(String valor) {
        return valor == null ? "" : valor;
    }
}
