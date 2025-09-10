package com.taskmanager.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Entità User rappresenta gli utenti del sistema Task Manager
 * 
 * Implementa UserDetails per l'integrazione con Spring Security
 * Contiene informazioni di autenticazione e autorizzazione
 */
@Entity
@Table(name = "users") // "user" è una parola riservata in PostgreSQL
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    /**
     * ID univoco dell'utente
     * Generato automaticamente dal database
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Username univoco per il login
     * Validazione: non vuoto, lunghezza minima 3 caratteri
     */
    @NotBlank(message = "Username è obbligatorio")
    @Size(min = 3, max = 50, message = "Username deve essere tra 3 e 50 caratteri")
    @Column(unique = true, nullable = false)
    private String username;

    /**
     * Password criptata dell'utente
     * Viene hashata prima di essere salvata nel database
     */
    @NotBlank(message = "Password è obbligatoria")
    @Column(nullable = false)
    private String password;

    /**
     * Lista dei progetti associati all'utente
     * Relazione One-to-Many: un utente può avere più progetti
     * Cascade: quando elimino un utente, elimino anche i suoi progetti
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Project> projects;

    /**
     * Costruttore per la creazione di un nuovo utente
     * @param username username dell'utente
     * @param password password criptata
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Implementazione dei metodi di UserDetails per Spring Security

    /**
     * Restituisce le autorizzazioni dell'utente
     * Al momento tutti gli utenti hanno gli stessi permessi
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(); // Per semplicità, nessun ruolo specifico
    }

    /**
     * Indica se l'account è non scaduto
     * @return sempre true (account mai scaduti)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indica se l'account è non bloccato
     * @return sempre true (nessun blocco account)
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Indica se le credenziali sono non scadute
     * @return sempre true (credenziali mai scadute)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indica se l'utente è abilitato
     * @return sempre true (tutti gli utenti abilitati)
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
