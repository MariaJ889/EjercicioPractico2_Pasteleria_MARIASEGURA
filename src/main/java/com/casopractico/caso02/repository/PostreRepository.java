package com.casopractico.caso02.repository;

import com.casopractico.caso02.domain.Postre;
import com.casopractico.caso02.domain.ReporteVentaPostre;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostreRepository extends JpaRepository<Postre, Integer> {

    List<Postre> findByActivoTrueOrderByNombreAsc();

    // Consulta 1 derivada
    List<Postre> findByCategoriaPostreIdCategoriaAndActivoTrueOrderByNombreAsc(Integer idCategoria);

    // Consulta 2 JPQL
    @Query("SELECT p FROM Postre p " + "WHERE p.existencias > 0 " + "AND p.precio BETWEEN :precioMinimo AND :precioMaximo " + "ORDER BY p.precio ASC")
    List<Postre> buscarDisponiblesPorRangoPrecio(
            @Param("precioMinimo") BigDecimal precioMinimo,
            @Param("precioMaximo") BigDecimal precioMaximo);

    // Consulta 3 SQL nativa
    @Query(value = "SELECT p.nombre AS nombre, "
            + "CAST(SUM(d.cantidad) AS SIGNED) AS unidadesVendidas, "
            + "SUM(d.cantidad * d.precio_historico) AS montoTotal "
            + "FROM postre p "
            + "INNER JOIN detalle_pedido d ON d.id_postre = p.id_postre "
            + "INNER JOIN pedido pe ON pe.id_pedido = d.id_pedido "
            + "WHERE pe.estado <> 'Anulado' "
            + "AND pe.fecha BETWEEN :fechaInicio AND :fechaFin "
            + "GROUP BY p.id_postre, p.nombre "
            + "ORDER BY montoTotal DESC",
            nativeQuery = true)
    List<ReporteVentaPostre> generarReporteVentas(
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);
}
