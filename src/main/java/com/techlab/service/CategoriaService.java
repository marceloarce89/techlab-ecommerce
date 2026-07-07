package com.techlab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.dto.CategoriaRequest;
import com.techlab.exception.CategoriaNoEncontradaException;
import com.techlab.model.Categoria;
import com.techlab.repository.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarCategoriaPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNoEncontradaException("No se encontró la categoría con ID " + id + "."));
    }

    public Categoria crearCategoria(CategoriaRequest request) {
        validarNombreDuplicado(request.getNombre());

        Categoria categoria = new Categoria(
                request.getNombre(),
                request.getDescripcion()
        );

        return categoriaRepository.save(categoria);
    }

    public Categoria actualizarCategoria(Long id, CategoriaRequest request) {
        Categoria categoria = buscarCategoriaPorId(id);

        categoriaRepository.findByNombreIgnoreCase(request.getNombre())
                .ifPresent(categoriaExistente -> {
                    if (!categoriaExistente.getId().equals(id)) {
                        throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
                    }
                });

        categoria.actualizarDatos(
                request.getNombre(),
                request.getDescripcion()
        );

        return categoriaRepository.save(categoria);
    }

    public void eliminarCategoria(Long id) {
        Categoria categoria = buscarCategoriaPorId(id);
        categoriaRepository.delete(categoria);
    }

    private void validarNombreDuplicado(String nombre) {
        categoriaRepository.findByNombreIgnoreCase(nombre)
                .ifPresent(categoria -> {
                    throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
                });
    }
}