package com.casopractico.caso02.service.impl;

import com.casopractico.caso02.service.CategoriaPostreService;

import com.casopractico.caso02.domain.CategoriaPostre;
import com.casopractico.caso02.repository.CategoriaPostreRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaPostreServiceImpl implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaPostreRepository;

    @Transactional(readOnly = true)
    @Override
    public List<CategoriaPostre> listarCategorias(boolean soloActivas) {
        if (soloActivas) {
            return categoriaPostreRepository.findByActivoTrueOrderByNombreAsc();
        }
        return categoriaPostreRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<CategoriaPostre> buscarCategoria(Integer idCategoria) {
        return categoriaPostreRepository.findById(idCategoria);
    }

    @Transactional
    @Override
    public void guardarCategoria(CategoriaPostre categoriaPostre) {
        try {
            categoriaPostreRepository.save(categoriaPostre);
        } catch (DataIntegrityViolationException e) {

            throw new IllegalStateException(
                    "Ya existe una categoría con el nombre " + categoriaPostre.getNombre() + ".", e);
        }
    }

    @Transactional
    @Override
    public void eliminarCategoria(Integer idCategoria) {

        if (!categoriaPostreRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoría con ID " + idCategoria + " no existe.");
        }
        try {
            categoriaPostreRepository.deleteById(idCategoria);
            categoriaPostreRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la categoría porque tiene postres asociados.", e);
        }
    }
}
