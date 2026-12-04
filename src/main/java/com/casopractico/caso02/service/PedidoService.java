package com.casopractico.caso02.service;

import com.casopractico.caso02.domain.Pedido;
import java.util.List;

public interface PedidoService {

    Pedido buscarPedidoConDetalles(Integer idPedido);

    Pedido buscarPedidoDelCliente(Integer idPedido, String username);

    List<Pedido> listarPedidosDelCliente(String username);
}
