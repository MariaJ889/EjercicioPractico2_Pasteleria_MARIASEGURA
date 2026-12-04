package com.casopractico.caso02.service.impl;

import com.casopractico.caso02.service.RegistroService;
import com.casopractico.caso02.service.CorreoService;
import com.casopractico.caso02.service.UsuarioService;

import com.casopractico.caso02.domain.Usuario;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

import java.util.Locale;
import java.util.Optional;

@Service
public class RegistroServiceImpl implements RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public RegistroServiceImpl(CorreoService correoService, UsuarioService usuarioService, MessageSource messageSource) {
        this.correoService = correoService;
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @Transactional
    @Override
    public Model activarCuenta(Model model, String token) {
        Optional<Usuario> usuarioEncontrado = usuarioService.buscarPorTokenActivacion(token);
        model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, Locale.getDefault()));
        if (!usuarioEncontrado.isEmpty()) {  //Si estaba... se activa y se elimina el token para que no se use de nuevo
            Usuario usuario = usuarioEncontrado.get();
            usuario.setActivo(true);
            usuario.setTokenActivacion(null);
            usuarioService.guardarUsuario(usuario, false);
            model.addAttribute("mensaje", messageSource.getMessage("registro.activar.ok", null, Locale.getDefault()));
        } else { //hay que devolver error
            model.addAttribute("mensaje", messageSource.getMessage("registro.activar.error", null, Locale.getDefault()));
        }
        return model;
    }

    @Override
    public Model registrarCliente(Model model, Usuario usuario) throws MessagingException {
        String mensaje;
        try {
            String token = generarTokenActivacion();
            usuario.setTokenActivacion(token);
            usuario.setActivo(false);
            usuarioService.guardarUsuario(usuario, true); //La clave que digitó el usuario se encripta con BCrypt
            enviarCorreoActivacion(usuario, token);
            mensaje = String.format(messageSource.getMessage("registro.mensaje.activacion.ok", null, Locale.getDefault()), usuario.getCorreo());
        } catch (MessagingException | NoSuchMessageException | DataIntegrityViolationException e) {
            mensaje = String.format(messageSource.getMessage("registro.mensaje.usuario.o.correo", null, Locale.getDefault()), usuario.getUsername(), usuario.getCorreo());
        }
        model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, Locale.getDefault()));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    private String generarTokenActivacion() {
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUXYZabcdefghijklmnopqrstuvwxyz0123456789";
        String token = "";
        for (int i = 0; i < 40; i++) {
            token += caracteres.charAt((int) (Math.random() * caracteres.length()));
        }
        return token;
    }

    @Value("${servidor.http}")
    private String servidor;

    private void enviarCorreoActivacion(Usuario usuario, String token) throws MessagingException {
        String mensaje = messageSource.getMessage("registro.correo.activar", null, Locale.getDefault());
        mensaje = String.format(mensaje, usuario.getNombre(), usuario.getApellidos(), servidor, token);
        String asunto = messageSource.getMessage("registro.mensaje.activacion", null, Locale.getDefault());
        correoService.enviarMensajeHtml(usuario.getCorreo(), asunto, mensaje);
    }
}
