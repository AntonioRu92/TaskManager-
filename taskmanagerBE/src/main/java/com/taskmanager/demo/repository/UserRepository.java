package com.taskmanager.demo.repository;

import com.taskmanager.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository per l'entità User
 * 
 * Estende JpaRepository per avere automaticamente i metodi CRUD base
 * Aggiunge metodi custom per le query specifiche dell'utente
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Trova un utente per username
     * Utilizzato per l'autenticazione e per verificare unicità
     * 
     * @param username username da cercare
     * @return Optional contenente l'utente se trovato, empty altrimenti
     */
    Optional<User> findByUsername(String username);

    /**
     * Verifica se esiste già un utente con lo username specificato
     * Utile per validare la registrazione di nuovi utenti
     * 
     * @param username username da verificare
     * @return true se esiste già un utente con questo username
     */
    boolean existsByUsername(String username);
}
