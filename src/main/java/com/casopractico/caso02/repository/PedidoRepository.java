package com.casopractico.caso02.repository;

import com.casopractico.caso02.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    // Consulta para cargar el Pedido, su Usuario, sus Detalles y los Postres de esos detalles.
    @Query("SELECT p FROM Pedido p " +
            "LEFT JOIN FETCH p.usuario u " +       // Carga inmediata del Usuario
            "LEFT JOIN FETCH p.detalles d " +      // Carga inmediata de la lista de Detalles
            "LEFT JOIN FETCH d.postre po " +       // Carga inmediata del Postre en cada Detalle
            "WHERE p.idPedido = :idPedido")
    Optional<Pedido> findByIdPedidoConDetalle(@Param("idPedido") Integer idPedido);

    // Pedidos de un cliente, del mas reciente al mas antiguo (un cliente solo ve los suyos)
    List<Pedido> findByUsuarioUsernameOrderByFechaDesc(String username);
}
