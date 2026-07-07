package com.techlab.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.techlab.dto.ProductoRequest;
import com.techlab.model.Producto;
import com.techlab.service.ProductoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<Producto> listarProductos() {
        return productoService.listarProductos();
    }

    @GetMapping("/{id}")
    public Producto buscarProductoPorId(@PathVariable Long id) {
        return productoService.buscarProductoPorId(id);
    }

    @GetMapping("/buscar")
    public List<Producto> buscarProductosPorNombre(@RequestParam String nombre) {
        return productoService.buscarProductosPorNombre(nombre);
    }

    @GetMapping("/categoria/{categoriaId}")
    public List<Producto> listarProductosPorCategoria(@PathVariable Long categoriaId) {
        return productoService.listarProductosPorCategoria(categoriaId);
    }

    @PostMapping
    public ResponseEntity<Producto> crearProducto(@Valid @RequestBody ProductoRequest request) {
        Producto productoCreado = productoService.crearProducto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(productoCreado);
    }

    @PutMapping("/{id}")
    public Producto actualizarProducto(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizarProducto(id, request);
    }

    @PatchMapping("/{id}/precio")
    public Producto actualizarPrecio(@PathVariable Long id, @RequestParam Double precio) {
        return productoService.actualizarPrecio(id, precio);
    }

    @PatchMapping("/{id}/stock")
    public Producto actualizarStock(@PathVariable Long id, @RequestParam Integer stock) {
        return productoService.actualizarStock(id, stock);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }
}