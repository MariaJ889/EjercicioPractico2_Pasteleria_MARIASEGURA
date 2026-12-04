package com.casopractico.caso02.service;

import com.casopractico.caso02.domain.Usuario;
import jakarta.mail.MessagingException;
import org.springframework.ui.Model;

public interface RegistroService {

    Model activarCuenta(Model model, String token);

    Model registrarCliente(Model model, Usuario usuario) throws MessagingException;
}
