package com.taskmanager.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principale dell'applicazione Task Manager
 * 
 * Avvia l'applicazione Spring Boot con tutte le configurazioni:
 * - Sicurezza JWT
 * - Database PostgreSQL 
 * - API REST per progetti e task
 * - CORS per frontend Angular
 */
@SpringBootApplication
public class TaskManagerApplication {

    /**
     * Entry point dell'applicazione
     * 
     * @param args argomenti della linea di comando
     */
    public static void main(String[] args) {
        SpringApplication.run(TaskManagerApplication.class, args);
    }
}
