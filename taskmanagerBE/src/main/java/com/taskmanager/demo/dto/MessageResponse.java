package com.taskmanager.demo.dto;

/**
 * Data Transfer Object generico per le risposte API
 * 
 * Utilizzato per messaggi di successo, errori e altre comunicazioni
 * Fornisce una struttura consistente per tutte le risposte
 */
public class MessageResponse {

    /**
     * Messaggio da mostrare all'utente
     */
    private String message;

    // Costruttori
    public MessageResponse(String message) {
        this.message = message;
    }

    // Getters e Setters
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
