package com.taskmanager.demo.controller;

import com.taskmanager.demo.dto.JwtResponse;
import com.taskmanager.demo.dto.LoginRequest;
import com.taskmanager.demo.dto.MessageResponse;
import com.taskmanager.demo.dto.SignupRequest;
import com.taskmanager.demo.model.User;
import com.taskmanager.demo.repository.UserRepository;
import com.taskmanager.demo.security.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Controller per la gestione dell'autenticazione
 * 
 * Gestisce:
 * - Login utenti esistenti (POST /api/auth/login)
 * - Registrazione nuovi utenti (POST /api/auth/register)
 * 
 * Endpoint pubblici (non richiedono autenticazione JWT)
 */
@CrossOrigin(origins = "*", maxAge = 3600) // Permette richieste da qualsiasi origine
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    /**
     * Endpoint per il login degli utenti
     * 
     * Processo:
     * 1. Valida le credenziali con AuthenticationManager
     * 2. Genera token JWT per l'utente autenticato
     * 3. Restituisce token e info utente
     * 
     * @param loginRequest credenziali di login (username, password)
     * @return JwtResponse con token e dati utente
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        
        try {
            // Debug: verifica se l'utente esiste
            boolean userExists = userRepository.existsByUsername(loginRequest.getUsername());
            System.out.println("DEBUG: Tentativo login per utente: " + loginRequest.getUsername() + " (esiste: " + userExists + ")");
            
            // Autentica l'utente con Spring Security
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(), 
                            loginRequest.getPassword()));

            System.out.println("DEBUG: Autenticazione riuscita per: " + loginRequest.getUsername());

            // Imposta l'autenticazione nel SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Genera token JWT per l'utente autenticato
            String jwt = jwtUtils.generateJwtToken(authentication);

            // Recupera i dettagli dell'utente autenticato
            User userDetails = (User) authentication.getPrincipal();

            // Restituisce la risposta con token e informazioni utente
            return ResponseEntity.ok(new JwtResponse(jwt,
                                                   userDetails.getId(),
                                                   userDetails.getUsername()));
        } catch (Exception e) {
            System.out.println("DEBUG: Errore durante login: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            return ResponseEntity.status(401).body("Credenziali non valide: " + e.getMessage());
        }
    }

    /**
     * Endpoint per la registrazione di nuovi utenti
     * 
     * Processo:
     * 1. Verifica che l'username non sia già in uso
     * 2. Cripta la password
     * 3. Salva il nuovo utente nel database
     * 4. Restituisce messaggio di successo
     * 
     * @param signUpRequest dati di registrazione (username, password)
     * @return MessageResponse con esito della registrazione
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        
        // Verifica che l'username non sia già utilizzato
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Errore: Username già in uso!"));
        }

        // Crea nuovo utente con password criptata
        User user = new User(signUpRequest.getUsername(),
                            encoder.encode(signUpRequest.getPassword()));

        // Salva l'utente nel database
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("Utente registrato con successo!"));
    }

    /**
     * Endpoint pubblico per testare se il backend è online
     */
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Task Manager Backend è online! ✅");
    }

    /**
     * Endpoint di debug per verificare se un utente esiste
     */
    @GetMapping("/debug/{username}")
    public ResponseEntity<String> debugUser(@PathVariable String username) {
        boolean exists = userRepository.existsByUsername(username);
        return ResponseEntity.ok("Utente '" + username + "' esiste: " + exists);
    }
}
