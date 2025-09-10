package com.taskmanager.demo.repository;

import com.taskmanager.demo.model.Project;
import com.taskmanager.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository per l'entità Project
 * 
 * Gestisce le operazioni CRUD sui progetti con metodi personalizzati
 * per filtrare i progetti per utente (sicurezza)
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Trova tutti i progetti di un utente specifico
     * Ordinati per data di creazione (più recenti prima)
     * 
     * @param user utente proprietario dei progetti
     * @return lista dei progetti dell'utente
     */
    List<Project> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Trova un progetto per ID e utente proprietario
     * Garantisce che un utente possa accedere solo ai suoi progetti
     * 
     * @param id ID del progetto
     * @param user utente proprietario
     * @return Optional contenente il progetto se trovato e appartiene all'utente
     */
    Optional<Project> findByIdAndUser(Long id, User user);

    /**
     * Conta il numero di progetti di un utente
     * Utile per statistiche e dashboard
     * 
     * @param user utente di cui contare i progetti
     * @return numero di progetti dell'utente
     */
    long countByUser(User user);

    /**
     * Trova progetti per nome (ricerca case-insensitive) di un utente
     * Utile per funzionalità di ricerca
     * 
     * @param name parte del nome da cercare
     * @param user utente proprietario
     * @return lista dei progetti che contengono il nome specificato
     */
    List<Project> findByNameContainingIgnoreCaseAndUser(String name, User user);
}
