package com.casopractico.caso02.service.impl;

import com.casopractico.caso02.service.PedidoService;

import com.casopractico.caso02.domain.Pedido;
import com.casopractico.caso02.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoServiceImpl(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public Pedido buscarPedidoConDetalles(Integer idPedido) {

        return pedidoRepository.findByIdPedidoConDetalle(idPedido)
                .orElseThrow(() -> new NoSuchElementException("Pedido con ID " + idPedido + " no encontrado."));

    }

    @Transactional(readOnly = true)
    @Override
    public Pedido buscarPedidoDelCliente(Integer idPedido, String username) {
        Pedido pedido = buscarPedidoConDetalles(idPedido);
        if (!pedido.getUsuario().getUsername().equals(username)) {
            throw new NoSuchElementException("Pedido con ID " + idPedido + " no encontrado.");
        }
        return pedido;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Pedido> listarPedidosDelCliente(String username) {
        return pedidoRepository.findByUsuarioUsernameOrderByFechaDesc(username);
    }
}
