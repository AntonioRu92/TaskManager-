package com.taskmanager.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object per la richiesta di registrazione
 * 
 * Contiene i dati necessari per creare un nuovo utente
 * Utilizzato nell'endpoint POST /api/auth/register
 */
public class SignupRequest {

    /**
     * Username scelto dal nuovo utente
     * Deve essere univoco nel sistema
     */
    @NotBlank(message = "Username è obbligatorio")
    @Size(min = 3, max = 50, message = "Username deve essere tra 3 e 50 caratteri")
    private String username;

    /**
     * Password scelta dal nuovo utente
     * Verrà criptata prima del salvataggio
     */
    @NotBlank(message = "Password è obbligatoria")
    @Size(min = 6, max = 100, message = "Password deve essere tra 6 e 100 caratteri")
    private String password;

    // Costruttori
    public SignupRequest() {}

    public SignupRequest(String username, String password) {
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
