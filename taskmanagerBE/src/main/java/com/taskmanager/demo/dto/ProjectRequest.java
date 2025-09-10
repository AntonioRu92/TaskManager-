package com.taskmanager.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object per la richiesta di creazione/aggiornamento progetto
 * 
 * Contiene i dati del progetto inviati dal frontend
 * Utilizzato negli endpoint POST /api/projects e PUT /api/projects/{id}
 */
public class ProjectRequest {

    /**
     * Nome del progetto
     * Validazione: campo obbligatorio, massimo 100 caratteri
     */
    @NotBlank(message = "Nome progetto è obbligatorio")
    @Size(max = 100, message = "Nome progetto non può superare 100 caratteri")
    private String name;

    /**
     * Descrizione del progetto (opzionale)
     * Validazione: massimo 500 caratteri
     */
    @Size(max = 500, message = "Descrizione non può superare 500 caratteri")
    private String description;

    // Costruttori
    public ProjectRequest() {
    }

    public ProjectRequest(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getter e Setter
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "ProjectRequest{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
