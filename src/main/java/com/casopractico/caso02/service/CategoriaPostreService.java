package com.casopractico.caso02.service;

import com.casopractico.caso02.domain.CategoriaPostre;
import java.util.List;
import java.util.Optional;

public interface CategoriaPostreService {

    List<CategoriaPostre> listarCategorias(boolean soloActivas);

    Optional<CategoriaPostre> buscarCategoria(Integer idCategoria);

    void guardarCategoria(CategoriaPostre categoriaPostre);

    void eliminarCategoria(Integer idCategoria);
}
