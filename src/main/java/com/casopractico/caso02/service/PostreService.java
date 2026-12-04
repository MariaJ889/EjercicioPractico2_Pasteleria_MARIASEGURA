package com.casopractico.caso02.service;

import com.casopractico.caso02.domain.Postre;
import com.casopractico.caso02.domain.ReporteVentaPostre;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PostreService {

    List<Postre> listarPostres(boolean soloActivos);

    Optional<Postre> buscarPostre(Integer idPostre);

    void guardarPostre(Postre postre);

    void eliminarPostre(Integer idPostre);

    // Consulta 1: derivada
    List<Postre> consultarActivosPorCategoria(Integer idCategoria);

    // Consulta 2: JPQL
    List<Postre> consultarDisponiblesPorRangoPrecio(BigDecimal precioMinimo, BigDecimal precioMaximo);

    // Consulta 3: SQL nativa
    List<ReporteVentaPostre> generarReporteVentas(LocalDate fechaInicio, LocalDate fechaFin);
}
