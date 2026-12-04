package com.casopractico.caso02.service;

import com.casopractico.caso02.domain.ItemCarrito;
import com.casopractico.caso02.domain.Pedido;
import com.casopractico.caso02.domain.Usuario;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

public interface CarritoService {

    List<ItemCarrito> leerCarritoDeSesion(HttpSession session);

    void guardarCarritoEnSesion(HttpSession session, List<ItemCarrito> carrito);

    void agregarPostre(List<ItemCarrito> carrito, Integer idPostre);

    ItemCarrito buscarItemCarrito(List<ItemCarrito> carrito, Integer idPostre);

    void quitarPostre(List<ItemCarrito> carrito, Integer idPostre);

    void cambiarCantidad(List<ItemCarrito> carrito, Integer idPostre, int nuevaCantidad);

    int contarPostres(List<ItemCarrito> carrito);

    BigDecimal calcularMontoCarrito(List<ItemCarrito> carrito);

    void vaciarCarrito(HttpSession session);

    Pedido confirmarPedido(List<ItemCarrito> carrito, Usuario usuario);
}
