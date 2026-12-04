package com.casopractico.caso02.controller;

import com.casopractico.caso02.domain.Usuario;
import com.casopractico.caso02.service.RegistroService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    //Muestra el formulario de registro
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "/registro/nuevo";
    }

    //Crea el usuario inactivo y envia el correo de activacion
    @PostMapping("/crearUsuario")
    public String registrarCliente(Model model, @Valid Usuario usuario, BindingResult bindingResult)
            throws MessagingException {
        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            bindingResult.rejectValue("password", "NotBlank", "La contraseña es obligatoria");
        }
        if (bindingResult.hasErrors()) {
            return "/registro/nuevo";
        }
        registroService.registrarCliente(model, usuario);
        return "/registro/salida";
    }

    //Enlace que llega en el correo: activa la cuenta con el token
    @GetMapping("/activar/{token}")
    public String activarCuenta(Model model, @PathVariable("token") String token) {
        registroService.activarCuenta(model, token);
        return "/registro/salida";
    }
}
