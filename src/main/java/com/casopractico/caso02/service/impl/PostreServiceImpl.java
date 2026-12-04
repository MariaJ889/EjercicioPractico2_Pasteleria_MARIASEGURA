package com.casopractico.caso02.service.impl;

import com.casopractico.caso02.service.PostreService;

import com.casopractico.caso02.domain.Postre;
import com.casopractico.caso02.domain.ReporteVentaPostre;
import com.casopractico.caso02.repository.PostreRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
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
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;

    @Transactional(readOnly = true)
    @Override
    public List<Postre> listarPostres(boolean soloActivos) {
        if (soloActivos) {
            return postreRepository.findByActivoTrueOrderByNombreAsc();
        }
        return postreRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Postre> buscarPostre(Integer idPostre) {
        return postreRepository.findById(idPostre);
    }

    @Transactional
    @Override
    public void guardarPostre(Postre postre) {
        postreRepository.save(postre);
    }

    @Transactional
    @Override
    public void eliminarPostre(Integer idPostre) {

        if (!postreRepository.existsById(idPostre)) {
            throw new IllegalArgumentException("El postre con ID " + idPostre + " no existe.");
        }
        try {
            postreRepository.deleteById(idPostre);
            postreRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el postre porque forma parte de pedidos registrados.", e);
        }
    }

    // Consulta 1: derivada
    @Transactional(readOnly = true)
    @Override
    public List<Postre> consultarActivosPorCategoria(Integer idCategoria) {
        return postreRepository.findByCategoriaPostreIdCategoriaAndActivoTrueOrderByNombreAsc(idCategoria);
    }

    // Consulta 2: JPQL
    @Transactional(readOnly = true)
    @Override
    public List<Postre> consultarDisponiblesPorRangoPrecio(BigDecimal precioMinimo, BigDecimal precioMaximo) {
        if (precioMinimo == null || precioMaximo == null) {
            throw new IllegalArgumentException("Debe indicar el precio mínimo y el precio máximo.");
        }
        if (precioMinimo.compareTo(precioMaximo) > 0) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor que el precio máximo.");
        }
        return postreRepository.buscarDisponiblesPorRangoPrecio(precioMinimo, precioMaximo);
    }

    // Consulta 3: SQL nativa
    @Transactional(readOnly = true)
    @Override
    public List<ReporteVentaPostre> generarReporteVentas(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException("Debe indicar la fecha de inicio y la fecha de fin.");
        }
        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }
        return postreRepository.generarReporteVentas(
                fechaInicio.atStartOfDay(), fechaFin.atTime(23, 59, 59));
    }
}
