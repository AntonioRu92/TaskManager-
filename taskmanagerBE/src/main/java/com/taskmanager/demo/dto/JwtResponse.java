package com.taskmanager.demo.dto;

/**
 * Data Transfer Object per la risposta di login/registrazione
 * 
 * Contiene il token JWT e informazioni sull'utente autenticato
 * Inviato al frontend dopo login o registrazione successful
 */
public class JwtResponse {

    /**
     * Token JWT per le future richieste autenticate
     * Il frontend dovrà includerlo nell'header Authorization
     */
    private String token;

    /**
     * Tipo di token (sempre "Bearer" per JWT)
     */
    private String type = "Bearer";

    /**
     * ID univoco dell'utente autenticato
     */
    private Long id;

    /**
     * Username dell'utente autenticato
     */
    private String username;

    // Costruttori
    public JwtResponse(String accessToken, Long id, String username) {
        this.token = accessToken;
        this.id = id;
        this.username = username;
    }

    // Getters e Setters
    public String getAccessToken() {
        return token;
    }

    public void setAccessToken(String accessToken) {
        this.token = accessToken;
    }

    public String getTokenType() {
        return type;
    }

    public void setTokenType(String tokenType) {
        this.type = tokenType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
