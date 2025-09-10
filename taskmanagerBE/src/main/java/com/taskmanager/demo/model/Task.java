package com.taskmanager.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entità Task rappresenta i singoli compiti all'interno di un progetto
 * 
 * Ogni task appartiene a un progetto e ha un stato (TODO, IN_PROGRESS, DONE)
 * Tiene traccia delle date di creazione e aggiornamento
 */
@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    /**
     * ID univoco del task
     * Generato automaticamente dal database
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Titolo del task
     * Validazione: non vuoto, lunghezza massima 200 caratteri
     */
    @NotBlank(message = "Titolo task è obbligatorio")
    @Size(max = 200, message = "Titolo non può superare 200 caratteri")
    @Column(nullable = false)
    private String title;

    /**
     * Descrizione dettagliata del task
     * Campo opzionale per fornire più dettagli
     */
    @Size(max = 1000, message = "Descrizione non può superare 1000 caratteri")
    @Column(length = 1000)
    private String description;

    /**
     * Stato attuale del task
     * Enum: TODO, IN_PROGRESS, DONE
     * Default: TODO per i nuovi task
     */
    @NotNull(message = "Status è obbligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.TODO;

    /**
     * Progetto a cui appartiene il task
     * Relazione Many-to-One: più task possono appartenere allo stesso progetto
     * JsonIgnore evita riferimenti circolari nella serializzazione JSON
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    @JsonIgnore
    private Project project;

    /**
     * Data e ora di creazione del task
     * Impostata automaticamente alla persistenza
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Data e ora dell'ultimo aggiornamento
     * Aggiornata automaticamente ad ogni modifica
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Callback eseguito prima di persistere l'entità
     * Imposta la data di creazione e aggiornamento
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Callback eseguito prima di aggiornare l'entità
     * Aggiorna la data di modifica
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Costruttore di convenienza per creare un task con titolo e progetto
     * @param title titolo del task
     * @param project progetto di appartenenza
     */
    public Task(String title, Project project) {
        this.title = title;
        this.project = project;
        this.status = TaskStatus.TODO;
    }

    /**
     * Costruttore completo per creare un task con tutti i dettagli
     * @param title titolo del task
     * @param description descrizione del task
     * @param status stato del task
     * @param project progetto di appartenenza
     */
    public Task(String title, String description, TaskStatus status, Project project) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.project = project;
    }
}
