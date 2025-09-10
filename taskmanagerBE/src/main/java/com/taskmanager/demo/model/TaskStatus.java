package com.taskmanager.demo.model;

/**
 * Enum che rappresenta i possibili stati di un task
 * 
 * Stati del workflow:
 * - TODO: Task da iniziare
 * - IN_PROGRESS: Task in corso di lavorazione  
 * - DONE: Task completato
 */
public enum TaskStatus {
    TODO("Da fare"),
    IN_PROGRESS("In corso"), 
    DONE("Completato");

    private final String displayName;

    /**
     * Costruttore per associare un nome visualizzabile allo stato
     * @param displayName nome da mostrare nell'interfaccia utente
     */
    TaskStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Restituisce il nome visualizzabile dello stato
     * @return stringa da mostrare all'utente
     */
    public String getDisplayName() {
        return displayName;
    }
}
