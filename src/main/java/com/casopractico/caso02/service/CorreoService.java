package com.casopractico.caso02.service;

import jakarta.mail.MessagingException;

public interface CorreoService {

    void enviarMensajeHtml(String para, String asunto, String contenido) throws MessagingException;
}
