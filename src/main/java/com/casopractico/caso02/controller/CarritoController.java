package com.casopractico.caso02.controller;

import com.casopractico.caso02.domain.ItemCarrito;
import com.casopractico.caso02.domain.Pedido;
import com.casopractico.caso02.domain.Usuario;
import com.casopractico.caso02.service.CarritoService;
import com.casopractico.caso02.service.PedidoService;
import com.casopractico.caso02.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;

    public CarritoController(CarritoService carritoService,
                             UsuarioService usuarioService,
                             PedidoService pedidoService) {
        this.carritoService = carritoService;
        this.usuarioService = usuarioService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/carrito/listado")
    public String verCarrito(HttpSession session, Model model) {
        List<ItemCarrito> carrito = carritoService.leerCarritoDeSesion(session);
        model.addAttribute("itemsCarrito", carrito);
        model.addAttribute("montoCarrito", carritoService.calcularMontoCarrito(carrito));
        model.addAttribute("unidadesCarrito", carritoService.contarPostres(carrito));
        return "/carrito/listado";
    }

    @PostMapping("/carrito/agregar")
    public String agregarAlCarrito(@RequestParam Integer idPostre,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        List<ItemCarrito> carrito = carritoService.leerCarritoDeSesion(session);
        try {
            carritoService.agregarPostre(carrito, idPostre);
            carritoService.guardarCarritoEnSesion(session, carrito);
            redirectAttributes.addFlashAttribute("todoOk", "Postre agregado al carrito.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/listado";
    }

    @GetMapping("/carrito/modificar/{idPostre}")
    public String editarItem(@PathVariable Integer idPostre,
                            HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        ItemCarrito item = carritoService.buscarItemCarrito(carritoService.leerCarritoDeSesion(session), idPostre);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "El postre no está en el carrito.");
            return "redirect:/carrito/listado";
        }
        model.addAttribute("item", item);
        return "/carrito/modifica";
    }

    @PostMapping("/carrito/eliminar/{idPostre}")
    public String quitarDelCarrito(@PathVariable Integer idPostre,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        List<ItemCarrito> carrito = carritoService.leerCarritoDeSesion(session);
        carritoService.quitarPostre(carrito, idPostre);
        carritoService.guardarCarritoEnSesion(session, carrito);
        redirectAttributes.addFlashAttribute("todoOk", "Postre eliminado del carrito.");
        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/actualizar")
    public String cambiarCantidad(@RequestParam Integer idPostre,
                                     @RequestParam int cantidad,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        List<ItemCarrito> carrito = carritoService.leerCarritoDeSesion(session);
        try {
            carritoService.cambiarCantidad(carrito, idPostre, cantidad);
            carritoService.guardarCarritoEnSesion(session, carrito);
            redirectAttributes.addFlashAttribute("todoOk", "Carrito actualizado.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/vaciar")
    public String vaciarCarrito(HttpSession session, RedirectAttributes redirectAttributes) {
        carritoService.vaciarCarrito(session);
        redirectAttributes.addFlashAttribute("todoOk", "Carrito vaciado.");
        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/confirmar")
    public String confirmarPedido(HttpSession session,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        try {
            List<ItemCarrito> carrito = carritoService.leerCarritoDeSesion(session);
            Usuario usuario = usuarioService.buscarPorUsername(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario autenticado."));

            Pedido pedido = carritoService.confirmarPedido(carrito, usuario);
            carritoService.vaciarCarrito(session);
            return "redirect:/carrito/verPedido/" + pedido.getIdPedido();
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo procesar el pedido: " + e.getMessage());
            return "redirect:/carrito/listado";
        }
    }

    @GetMapping("/carrito/verPedido/{idPedido}")
    public String mostrarPedido(@PathVariable Integer idPedido,
                            Authentication authentication,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        try {
            Pedido pedido = pedidoService.buscarPedidoDelCliente(idPedido, authentication.getName());
            model.addAttribute("pedido", pedido);
            return "/carrito/verPedido";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo encontrar el pedido solicitado.");
            return "redirect:/carrito/listado";
        }
    }

    // Pedidos anteriores del cliente (solo los suyos)
    @GetMapping("/pedidos/mis-pedidos")
    public String misPedidos(Authentication authentication, Model model) {
        model.addAttribute("pedidos", pedidoService.listarPedidosDelCliente(authentication.getName()));
        return "/carrito/misPedidos";
    }
}
