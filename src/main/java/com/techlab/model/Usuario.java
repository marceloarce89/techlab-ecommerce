package com.techlab.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del usuario es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "El email debe tener un formato válido.")
    @Size(max = 150, message = "El email no puede superar los 150 caracteres.")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuarios_productos_favoritos",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "producto_id")
    )
    private List<Producto> productosFavoritos = new ArrayList<>();

    public Usuario() {
        // Constructor requerido por JPA
    }

    public Usuario(String nombre, String email) {
        setNombre(nombre);
        setEmail(email);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public List<Producto> getProductosFavoritos() {
        return new ArrayList<>(productosFavoritos);
    }

    private void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del usuario no puede estar vacío.");
        }

        this.nombre = nombre.trim();
    }

    private void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El email del usuario no puede estar vacío.");
        }

        this.email = email.trim();
    }

    public void actualizarDatos(String nombre, String email) {
        setNombre(nombre);
        setEmail(email);
    }

    public boolean tieneProductoFavorito(Long productoId) {
        boolean existe = false;
        int i = 0;

        while (i < productosFavoritos.size() && !existe) {
            Producto producto = productosFavoritos.get(i);

            if (producto.getId().equals(productoId)) {
                existe = true;
            }

            i++;
        }

        return existe;
    }

    public void agregarProductoFavorito(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser null.");
        }

        if (tieneProductoFavorito(producto.getId())) {
            throw new IllegalArgumentException("El producto ya se encuentra en favoritos.");
        }

        productosFavoritos.add(producto);
    }

    public void quitarProductoFavorito(Long productoId) {
        Producto productoEncontrado = null;
        int i = 0;

        while (i < productosFavoritos.size() && productoEncontrado == null) {
            Producto producto = productosFavoritos.get(i);

            if (producto.getId().equals(productoId)) {
                productoEncontrado = producto;
            }

            i++;
        }

        if (productoEncontrado == null) {
            throw new IllegalArgumentException("El producto no se encuentra en favoritos.");
        }

        productosFavoritos.remove(productoEncontrado);
    }
}