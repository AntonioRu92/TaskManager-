package com.taskmanager.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entità Project rappresenta i progetti nel sistema Task Manager
 * 
 * Ogni progetto appartiene a un utente e può contenere più task
 * Tiene traccia delle date di creazione e aggiornamento
 */
@Entity
@Table(name = "projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project {

    /**
     * ID univoco del progetto
     * Generato automaticamente dal database
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome del progetto
     * Validazione: non vuoto, lunghezza massima 100 caratteri
     */
    @NotBlank(message = "Nome progetto è obbligatorio")
    @Size(max = 100, message = "Nome progetto non può superare 100 caratteri")
    @Column(nullable = false)
    private String name;

    /**
     * Descrizione opzionale del progetto
     */
    @Size(max = 500, message = "Descrizione non può superare 500 caratteri")
    @Column(length = 500)
    private String description;

    /**
     * Utente proprietario del progetto
     * Relazione Many-to-One: più progetti possono appartenere allo stesso utente
     * JsonIgnore evita riferimenti circolari nella serializzazione JSON
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    /**
     * Lista dei task associati al progetto
     * Relazione One-to-Many: un progetto può avere più task
     * Cascade: quando elimino un progetto, elimino anche i suoi task
     */
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Task> tasks;

    /**
     * Data e ora di creazione del progetto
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
     * Costruttore di convenienza per creare un progetto con nome e utente
     * @param name nome del progetto
     * @param user utente proprietario
     */
    public Project(String name, User user) {
        this.name = name;
        this.user = user;
    }
}
