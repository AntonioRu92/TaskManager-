package com.taskmanager.demo.controller;

import com.taskmanager.demo.dto.ProjectRequest;
import com.taskmanager.demo.model.Project;
import com.taskmanager.demo.model.User;
import com.taskmanager.demo.repository.ProjectRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controller REST per la gestione dei progetti
 * 
 * Tutti gli endpoint richiedono autenticazione JWT
 * Gli utenti possono accedere solo ai propri progetti
 * 
 * Endpoint disponibili:
 * - GET /api/projects - Lista progetti dell'utente
 * - POST /api/projects - Crea nuovo progetto
 * - GET /api/projects/{id} - Dettagli progetto specifico
 * - PUT /api/projects/{id} - Aggiorna progetto
 * - DELETE /api/projects/{id} - Elimina progetto
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectRepository projectRepository;

    /**
     * Recupera tutti i progetti dell'utente autenticato
     * Ordinati per data di creazione (più recenti prima)
     * 
     * @param authentication informazioni utente autenticato
     * @return lista dei progetti dell'utente
     */
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects(Authentication authentication) {
        // Estrae l'utente autenticato dal token JWT
        User currentUser = (User) authentication.getPrincipal();
        
        // Recupera solo i progetti di questo utente
        List<Project> projects = projectRepository.findByUserOrderByCreatedAtDesc(currentUser);
        
        return ResponseEntity.ok(projects);
    }

    /**
     * Crea un nuovo progetto per l'utente autenticato
     * 
     * @param projectRequest dati del progetto da creare
     * @param authentication informazioni utente autenticato
     * @return progetto creato con ID generato
     */
    @PostMapping
    public ResponseEntity<Project> createProject(@Valid @RequestBody ProjectRequest projectRequest, 
                                               Authentication authentication) {
        // Estrae l'utente autenticato
        User currentUser = (User) authentication.getPrincipal();
        
        // Crea un nuovo progetto con i dati della request
        Project project = new Project();
        project.setName(projectRequest.getName());
        project.setDescription(projectRequest.getDescription());
        project.setUser(currentUser);
        
        // Salva il progetto nel database
        Project savedProject = projectRepository.save(project);
        
        return ResponseEntity.ok(savedProject);
    }

    /**
     * Recupera un progetto specifico per ID
     * Verifica che il progetto appartenga all'utente autenticato
     * 
     * @param id ID del progetto da recuperare
     * @param authentication informazioni utente autenticato
     * @return progetto richiesto o 404 se non trovato/non autorizzato
     */
    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id, 
                                                Authentication authentication) {
        // Estrae l'utente autenticato
        User currentUser = (User) authentication.getPrincipal();
        
        // Cerca il progetto verificando che appartenga all'utente
        Optional<Project> project = projectRepository.findByIdAndUser(id, currentUser);
        
        if (project.isPresent()) {
            return ResponseEntity.ok(project.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Aggiorna un progetto esistente
     * 
     * @param id ID del progetto da aggiornare
     * @param projectRequest dati del progetto aggiornati
     * @param authentication informazioni utente autenticato
     * @return il progetto aggiornato o 404 se non trovato/non autorizzato
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id,
                                         @RequestBody ProjectRequest projectRequest,
                                         Authentication authentication) {
        // Estrae l'utente autenticato
        User currentUser = (User) authentication.getPrincipal();
        
        // Cerca il progetto verificando che appartenga all'utente
        Optional<Project> optionalProject = projectRepository.findByIdAndUser(id, currentUser);
        
        if (optionalProject.isPresent()) {
            Project project = optionalProject.get();
            
            // Aggiorna i campi del progetto
            project.setName(projectRequest.getName());
            project.setDescription(projectRequest.getDescription());
            project.setUpdatedAt(LocalDateTime.now());
            
            // Salva il progetto aggiornato
            Project updatedProject = projectRepository.save(project);
            
            return ResponseEntity.ok(updatedProject);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Elimina un progetto esistente
     * Solo se appartiene all'utente autenticato
     * Elimina automaticamente tutti i task associati (cascade)
     * 
     * @param id ID del progetto da eliminare
     * @param authentication informazioni utente autenticato
     * @return 204 No Content se eliminato, 404 se non trovato/non autorizzato
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Long id, 
                                         Authentication authentication) {
        // Estrae l'utente autenticato
        User currentUser = (User) authentication.getPrincipal();
        
        // Cerca il progetto verificando che appartenga all'utente
        Optional<Project> optionalProject = projectRepository.findByIdAndUser(id, currentUser);
        
        if (optionalProject.isPresent()) {
            // Elimina il progetto (e tutti i suoi task per cascade)
            projectRepository.delete(optionalProject.get());
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
