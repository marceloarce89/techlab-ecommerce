package com.techlab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.dto.UsuarioRequest;
import com.techlab.exception.UsuarioNoEncontradoException;
import com.techlab.model.Producto;
import com.techlab.model.Usuario;
import com.techlab.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ProductoService productoService;

    public UsuarioService(UsuarioRepository usuarioRepository, ProductoService productoService) {
        this.usuarioRepository = usuarioRepository;
        this.productoService = productoService;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("No se encontró el usuario con ID " + id + "."));
    }

    public Usuario crearUsuario(UsuarioRequest request) {
        validarEmailDuplicado(request.getEmail());

        Usuario usuario = new Usuario(
                request.getNombre(),
                request.getEmail()
        );

        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarUsuario(Long id, UsuarioRequest request) {
        Usuario usuario = buscarUsuarioPorId(id);

        usuarioRepository.findByEmailIgnoreCase(request.getEmail())
                .ifPresent(usuarioExistente -> {
                    if (!usuarioExistente.getId().equals(id)) {
                        throw new IllegalArgumentException("Ya existe un usuario con ese email.");
                    }
                });

        usuario.actualizarDatos(
                request.getNombre(),
                request.getEmail()
        );

        return usuarioRepository.save(usuario);
    }

    public void eliminarUsuario(Long id) {
        Usuario usuario = buscarUsuarioPorId(id);
        usuarioRepository.delete(usuario);
    }

    public Usuario agregarProductoFavorito(Long usuarioId, Long productoId) {
        Usuario usuario = buscarUsuarioPorId(usuarioId);
        Producto producto = productoService.buscarProductoPorId(productoId);

        if (producto.getStock() <= 0) {
            throw new IllegalArgumentException("No se puede agregar a favoritos un producto sin stock.");
        }

        usuario.agregarProductoFavorito(producto);

        return usuarioRepository.save(usuario);
    }

    public Usuario quitarProductoFavorito(Long usuarioId, Long productoId) {
        Usuario usuario = buscarUsuarioPorId(usuarioId);

        productoService.buscarProductoPorId(productoId);

        usuario.quitarProductoFavorito(productoId);

        return usuarioRepository.save(usuario);
    }

    private void validarEmailDuplicado(String email) {
        usuarioRepository.findByEmailIgnoreCase(email)
                .ifPresent(usuario -> {
                    throw new IllegalArgumentException("Ya existe un usuario con ese email.");
                });
    }
}