package com.casopractico.caso02.service.impl;

import com.casopractico.caso02.service.CarritoService;

import com.casopractico.caso02.domain.DetallePedido;
import com.casopractico.caso02.domain.EstadoPedido;
import com.casopractico.caso02.domain.ItemCarrito;
import com.casopractico.caso02.domain.Pedido;
import com.casopractico.caso02.domain.Postre;
import com.casopractico.caso02.domain.Usuario;
import com.casopractico.caso02.repository.DetallePedidoRepository;
import com.casopractico.caso02.repository.PedidoRepository;
import com.casopractico.caso02.repository.PostreRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CarritoServiceImpl implements CarritoService {
    private static final String SESION_CARRITO = "carrito";

    private final PostreRepository postreRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public CarritoServiceImpl(PostreRepository postreRepository, PedidoRepository pedidoRepository,
                          DetallePedidoRepository detallePedidoRepository) {
        this.postreRepository = postreRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    @Override
    public List<ItemCarrito> leerCarritoDeSesion(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute(SESION_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
        }
        return carrito;
    }

    @Override
    public void guardarCarritoEnSesion(HttpSession session, List<ItemCarrito> carrito) {
        session.setAttribute(SESION_CARRITO, carrito);
    }


    @Override
    public void agregarPostre(List<ItemCarrito> carrito, Integer idPostre) {
        Postre postre = postreRepository.findById(idPostre)
                .orElseThrow(() -> new RuntimeException("Postre no encontrado."));

        Optional<ItemCarrito> itemEnCarrito = carrito.stream()
                .filter(i -> i.getPostre().getIdPostre().equals(idPostre))
                .findFirst();

        int cantidad = 1;

        if (itemEnCarrito.isPresent()) {
            ItemCarrito item = itemEnCarrito.get();
            int nuevaCantidad = item.getCantidad() + cantidad;

            if (nuevaCantidad > postre.getExistencias()) {
                throw new RuntimeException("No hay existencias suficientes de " + postre.getNombre() + ".");
            }
            item.setCantidad(nuevaCantidad);
        } else {
            if (cantidad > postre.getExistencias()) {
                throw new RuntimeException("No hay existencias suficientes de " + postre.getNombre() + ".");
            }

            ItemCarrito itemNuevo = new ItemCarrito();
            itemNuevo.setPostre(postre);
            itemNuevo.setCantidad(cantidad);
            itemNuevo.setPrecioHistorico(postre.getPrecio()); // Capturar precio actual
            carrito.add(itemNuevo);
        }
    }

    @Override
    public ItemCarrito buscarItemCarrito(List<ItemCarrito> carrito, Integer idPostre) {
        if (carrito == null) {
            return null;
        }

        return carrito.stream()
                .filter(item -> item.getPostre().getIdPostre().equals(idPostre))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void quitarPostre(List<ItemCarrito> carrito, Integer idPostre) {
        carrito.removeIf(item -> item.getPostre().getIdPostre().equals(idPostre));
    }

    @Override
    public void cambiarCantidad(List<ItemCarrito> carrito, Integer idPostre, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            quitarPostre(carrito, idPostre);
            return;
        }

        Optional<ItemCarrito> itemEnCarrito = carrito.stream()
                .filter(i -> i.getPostre().getIdPostre().equals(idPostre))
                .findFirst();

        if (itemEnCarrito.isPresent()) {
            ItemCarrito item = itemEnCarrito.get();
            Postre postre = postreRepository.findById(idPostre)
                    .orElseThrow(() -> new RuntimeException("Postre no encontrado."));

            if (nuevaCantidad > postre.getExistencias()) {
                throw new RuntimeException("No hay existencias suficientes de " + postre.getNombre() + ".");
            }
            item.setCantidad(nuevaCantidad);
        }
    }

    @Override
    public int contarPostres(List<ItemCarrito> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            return 0;
        }
        return carrito.stream()
                .mapToInt(ItemCarrito::getCantidad)
                .sum();
    }

    @Override
    public BigDecimal calcularMontoCarrito(List<ItemCarrito> carrito) {
        return carrito.stream()
                .map(ItemCarrito::getMontoLinea)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public void vaciarCarrito(HttpSession session) {
        List<ItemCarrito> carrito = leerCarritoDeSesion(session);
        if (carrito != null) {
            carrito.clear();
        }
        guardarCarritoEnSesion(session, carrito);
    }


    @Transactional
    @Override
    public Pedido confirmarPedido(List<ItemCarrito> carrito, Usuario usuario) {
        if (carrito == null || carrito.isEmpty()) {
            throw new RuntimeException("El carrito está vacío para procesar la compra.");
        }

        // 1. CREAR Y PERSISTIR PEDIDO
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setSubtotal(calcularMontoCarrito(carrito));
        pedido.setImpuesto(BigDecimal.ZERO);
        pedido.setEnvio(BigDecimal.ZERO);
        pedido.setTotal(calcularMontoCarrito(carrito));
        pedido.setEstado(EstadoPedido.Pagado);
        pedido = pedidoRepository.save(pedido);

        for (ItemCarrito item : carrito) {
            Postre postre = postreRepository.findById(item.getPostre().getIdPostre())
                    .orElseThrow(() -> new RuntimeException("Postre no encontrado."));
            if (item.getCantidad() > postre.getExistencias()) {
                throw new RuntimeException("Fallo en la compra: el postre " + postre.getNombre() + " ya no tiene existencias suficientes.");
            }

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setPostre(postre);
            detalle.setPrecioHistorico(item.getPrecioHistorico());
            detalle.setCantidad(item.getCantidad());
            detallePedidoRepository.save(detalle);
            pedido.getDetalles().add(detalle);

            postre.setExistencias(postre.getExistencias() - item.getCantidad());
            postreRepository.save(postre);
        }

        return pedido;
    }
}
