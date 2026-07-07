package com.techlab.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.techlab.dto.UsuarioRequest;
import com.techlab.model.Producto;
import com.techlab.model.Usuario;
import com.techlab.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<Usuario> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @GetMapping("/{id}")
    public Usuario buscarUsuarioPorId(@PathVariable Long id) {
        return usuarioService.buscarUsuarioPorId(id);
    }

    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(@Valid @RequestBody UsuarioRequest request) {
        Usuario usuarioCreado = usuarioService.crearUsuario(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCreado);
    }

    @PutMapping("/{id}")
    public Usuario actualizarUsuario(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.actualizarUsuario(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/favoritos")
    public List<Producto> listarFavoritos(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(id);
        return usuario.getProductosFavoritos();
    }

    @PostMapping("/{usuarioId}/favoritos/{productoId}")
    public Usuario agregarFavorito(@PathVariable Long usuarioId, @PathVariable Long productoId) {
        return usuarioService.agregarProductoFavorito(usuarioId, productoId);
    }

    @DeleteMapping("/{usuarioId}/favoritos/{productoId}")
    public Usuario quitarFavorito(@PathVariable Long usuarioId, @PathVariable Long productoId) {
        return usuarioService.quitarProductoFavorito(usuarioId, productoId);
    }
}