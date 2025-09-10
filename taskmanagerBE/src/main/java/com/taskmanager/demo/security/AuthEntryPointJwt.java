package com.taskmanager.demo.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Entry Point per gestire gli errori di autenticazione
 * 
 * Viene invocato quando un utente tenta di accedere a una risorsa protetta
 * senza essere autenticato o con credenziali non valide
 * 
 * Restituisce una risposta JSON strutturata invece del default HTML di Spring
 */
@Component
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);

    /**
     * Gestisce le eccezioni di autenticazione restituendo una risposta JSON
     * 
     * @param request richiesta HTTP che ha causato l'eccezione
     * @param response risposta HTTP da personalizzare
     * @param authException eccezione di autenticazione
     */
    @Override
    public void commence(HttpServletRequest request, 
                        HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {
        
        // Log dell'errore per debugging
        logger.error("Errore di autenticazione: {}", authException.getMessage());

        // Imposta il tipo di contenuto della risposta
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        // Imposta lo status HTTP 401 Unauthorized
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // Crea il corpo della risposta JSON con informazioni sull'errore
        final Map<String, Object> body = new HashMap<>();
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        body.put("error", "Unauthorized");
        body.put("message", "Token non valido o mancante");
        body.put("path", request.getServletPath());

        // Converte l'oggetto Map in JSON e lo scrive nella risposta
        final ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getOutputStream(), body);
    }
}
