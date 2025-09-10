package com.taskmanager.demo.service;

import com.taskmanager.demo.model.User;
import com.taskmanager.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementazione di UserDetailsService per Spring Security
 * 
 * Responsabile di caricare i dettagli dell'utente dal database
 * durante il processo di autenticazione
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;

    /**
     * Carica un utente per username per l'autenticazione
     * 
     * Chiamato da Spring Security durante:
     * - Login (username/password)
     * - Validazione token JWT (per ricaricare i dettagli utente)
     * 
     * @param username username dell'utente da caricare
     * @return UserDetails contenente informazioni utente e autorizzazioni
     * @throws UsernameNotFoundException se l'utente non esiste
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato: " + username));

        // La classe User implementa già UserDetails, quindi possiamo restituirla direttamente
        return user;
    }
}
