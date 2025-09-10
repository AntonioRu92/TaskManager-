package com.taskmanager.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object per la richiesta di login
 * 
 * Contiene le credenziali inviate dal frontend per l'autenticazione
 * Utilizzato nell'endpoint POST /api/auth/login
 */
public class LoginRequest {

    /**
     * Username fornito dall'utente
     * Validazione: campo obbligatorio, minimo 3 caratteri
     */
    @NotBlank(message = "Username è obbligatorio")
    @Size(min = 3, max = 50, message = "Username deve essere tra 3 e 50 caratteri")
    private String username;

    /**
     * Password fornita dall'utente
     * Validazione: campo obbligatorio, minimo 6 caratteri per sicurezza
     */
    @NotBlank(message = "Password è obbligatoria")
    @Size(min = 6, message = "Password deve essere di almeno 6 caratteri")
    private String password;

    // Costruttori
    public LoginRequest() {}

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters e Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
