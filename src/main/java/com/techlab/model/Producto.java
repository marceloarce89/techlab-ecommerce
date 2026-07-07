package com.techlab.model;

import com.techlab.exception.StockInsuficienteException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del producto es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "La descripción del producto es obligatoria.")
    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres.")
    @Column(nullable = false, length = 255)
    private String descripcion;

    @NotNull(message = "El precio es obligatorio.")
    @Positive(message = "El precio debe ser mayor a cero.")
    @Column(nullable = false)
    private Double precio;

    @Size(max = 500, message = "La URL de imagen no puede superar los 500 caracteres.")
    @Column(length = 500)
    private String imagenUrl;

    @NotNull(message = "El stock es obligatorio.")
    @Min(value = 0, message = "El stock no puede ser negativo.")
    @Column(nullable = false)
    private Integer stock;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    public Producto() {
        // Constructor requerido por JPA
    }

    public Producto(
            String nombre,
            String descripcion,
            Double precio,
            String imagenUrl,
            Integer stock,
            Categoria categoria
    ) {
        setNombre(nombre);
        setDescripcion(descripcion);
        setPrecio(precio);
        setImagenUrl(imagenUrl);
        setStock(stock);
        setCategoria(categoria);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Double getPrecio() {
        return precio;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public Integer getStock() {
        return stock;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    private void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }

        this.nombre = nombre.trim();
    }

    private void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del producto no puede estar vacía.");
        }

        if (descripcion.length() > 255) {
            throw new IllegalArgumentException("La descripción no puede superar los 255 caracteres.");
        }

        this.descripcion = descripcion.trim();
    }

    private void setPrecio(Double precio) {
        if (precio == null || precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero.");
        }

        this.precio = precio;
    }

    private void setImagenUrl(String imagenUrl) {
        if (imagenUrl != null && imagenUrl.length() > 500) {
            throw new IllegalArgumentException("La URL de imagen no puede superar los 500 caracteres.");
        }

        this.imagenUrl = imagenUrl;
    }

    private void setStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }

        this.stock = stock;
    }

    private void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }

        this.categoria = categoria;
    }

    public void actualizarDatos(
            String nombre,
            String descripcion,
            Double precio,
            String imagenUrl,
            Integer stock,
            Categoria categoria
    ) {
        setNombre(nombre);
        setDescripcion(descripcion);
        setPrecio(precio);
        setImagenUrl(imagenUrl);
        setStock(stock);
        setCategoria(categoria);
    }

    public void actualizarPrecio(Double nuevoPrecio) {
        setPrecio(nuevoPrecio);
    }

    public void actualizarStock(Integer nuevoStock) {
        setStock(nuevoStock);
    }

    public boolean tieneStock(Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        return stock >= cantidad;
    }

    public void descontarStock(Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        if (!tieneStock(cantidad)) {
            throw new StockInsuficienteException("No hay stock suficiente para el producto: " + nombre);
        }

        stock -= cantidad;
    }

    public void aumentarStock(Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        stock += cantidad;
    }
}