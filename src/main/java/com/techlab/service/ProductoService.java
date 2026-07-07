package com.techlab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.dto.ProductoRequest;
import com.techlab.exception.ProductoNoEncontradoException;
import com.techlab.model.Categoria;
import com.techlab.model.Producto;
import com.techlab.repository.ProductoRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto buscarProductoPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException("No se encontró el producto con ID " + id + "."));
    }

    public List<Producto> buscarProductosPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre buscado no puede estar vacío.");
        }

        return productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
    }

    public List<Producto> listarProductosPorCategoria(Long categoriaId) {
        categoriaService.buscarCategoriaPorId(categoriaId);
        return productoRepository.findByCategoriaId(categoriaId);
    }

    public Producto crearProducto(ProductoRequest request) {
        Categoria categoria = categoriaService.buscarCategoriaPorId(request.getCategoriaId());

        Producto producto = new Producto(
                request.getNombre(),
                request.getDescripcion(),
                request.getPrecio(),
                request.getImagenUrl(),
                request.getStock(),
                categoria
        );

        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(Long id, ProductoRequest request) {
        Producto producto = buscarProductoPorId(id);
        Categoria categoria = categoriaService.buscarCategoriaPorId(request.getCategoriaId());

        producto.actualizarDatos(
                request.getNombre(),
                request.getDescripcion(),
                request.getPrecio(),
                request.getImagenUrl(),
                request.getStock(),
                categoria
        );

        return productoRepository.save(producto);
    }

    public void eliminarProducto(Long id) {
        Producto producto = buscarProductoPorId(id);
        productoRepository.delete(producto);
    }

    public Producto actualizarPrecio(Long id, Double nuevoPrecio) {
        Producto producto = buscarProductoPorId(id);
        producto.actualizarPrecio(nuevoPrecio);
        return productoRepository.save(producto);
    }

    public Producto actualizarStock(Long id, Integer nuevoStock) {
        Producto producto = buscarProductoPorId(id);
        producto.actualizarStock(nuevoStock);
        return productoRepository.save(producto);
    }
}