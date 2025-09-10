package com.taskmanager.demo.repository;

import com.taskmanager.demo.model.Project;
import com.taskmanager.demo.model.Task;
import com.taskmanager.demo.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository per l'entità Task
 * 
 * Gestisce le operazioni CRUD sui task con metodi personalizzati
 * per filtrare i task per progetto e stato
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Trova tutti i task di un progetto specifico
     * Ordinati per data di creazione (più recenti prima)
     * 
     * @param project progetto contenitore dei task
     * @return lista dei task del progetto
     */
    List<Task> findByProjectOrderByCreatedAtDesc(Project project);

    /**
     * Trova un task per ID e progetto
     * Garantisce che si possa accedere solo ai task del progetto specificato
     * 
     * @param id ID del task
     * @param project progetto contenitore
     * @return Optional contenente il task se trovato e appartiene al progetto
     */
    Optional<Task> findByIdAndProject(Long id, Project project);

    /**
     * Trova task per stato in un progetto specifico
     * Utile per filtrare task per workflow (TODO, IN_PROGRESS, DONE)
     * 
     * @param status stato dei task da cercare
     * @param project progetto contenitore
     * @return lista dei task con lo stato specificato
     */
    List<Task> findByStatusAndProject(TaskStatus status, Project project);

    /**
     * Conta i task per stato in un progetto
     * Utile per statistiche e dashboard del progetto
     * 
     * @param status stato dei task da contare
     * @param project progetto contenitore
     * @return numero di task con lo stato specificato
     */
    long countByStatusAndProject(TaskStatus status, Project project);

    /**
     * Trova task per titolo (ricerca case-insensitive) in un progetto
     * Utile per funzionalità di ricerca nei task
     * 
     * @param title parte del titolo da cercare
     * @param project progetto contenitore
     * @return lista dei task che contengono il titolo specificato
     */
    List<Task> findByTitleContainingIgnoreCaseAndProject(String title, Project project);

    /**
     * Trova tutti i task di un progetto ordinati per stato e data
     * Prima i TODO, poi IN_PROGRESS, infine DONE
     * All'interno di ogni stato, ordinamento per data di creazione
     * 
     * @param project progetto contenitore
     * @return lista dei task ordinati per stato e data
     */
    List<Task> findByProjectOrderByStatusAscCreatedAtDesc(Project project);
}
