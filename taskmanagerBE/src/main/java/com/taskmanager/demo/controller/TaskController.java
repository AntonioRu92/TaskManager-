package com.taskmanager.demo.controller;

import com.taskmanager.demo.model.Project;
import com.taskmanager.demo.model.Task;
import com.taskmanager.demo.model.User;
import com.taskmanager.demo.repository.ProjectRepository;
import com.taskmanager.demo.repository.TaskRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller REST per la gestione dei task
 * 
 * Tutti gli endpoint richiedono autenticazione JWT
 * Gli utenti possono accedere solo ai task dei propri progetti
 * 
 * Endpoint disponibili:
 * - GET /api/projects/{projectId}/tasks - Lista task del progetto
 * - POST /api/projects/{projectId}/tasks - Crea nuovo task
 * - GET /api/projects/{projectId}/tasks/{taskId} - Dettagli task specifico
 * - PUT /api/projects/{projectId}/tasks/{taskId} - Aggiorna task
 * - DELETE /api/projects/{projectId}/tasks/{taskId} - Elimina task
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    /**
     * Recupera tutti i task di un progetto specifico
     * Ordinati per stato e data di creazione
     * 
     * @param projectId ID del progetto contenitore
     * @param authentication informazioni utente autenticato
     * @return lista dei task del progetto
     */
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks(@PathVariable Long projectId,
                                                Authentication authentication) {
        // Verifica che il progetto appartenga all'utente autenticato
        Optional<Project> project = getProjectIfOwned(projectId, authentication);
        if (project.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Recupera i task ordinati per stato e data
        List<Task> tasks = taskRepository.findByProjectOrderByStatusAscCreatedAtDesc(project.get());
        
        return ResponseEntity.ok(tasks);
    }

    /**
     * Crea un nuovo task in un progetto specifico
     * 
     * @param projectId ID del progetto contenitore
     * @param task dati del task da creare
     * @param authentication informazioni utente autenticato
     * @return task creato con ID generato
     */
    @PostMapping
    public ResponseEntity<Task> createTask(@PathVariable Long projectId,
                                         @Valid @RequestBody Task task,
                                         Authentication authentication) {
        // Verifica che il progetto appartenga all'utente autenticato
        Optional<Project> project = getProjectIfOwned(projectId, authentication);
        if (project.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Associa il task al progetto
        task.setProject(project.get());
        
        // Salva il task nel database
        Task savedTask = taskRepository.save(task);
        
        return ResponseEntity.ok(savedTask);
    }

    /**
     * Recupera un task specifico per ID
     * Verifica che il task appartenga a un progetto dell'utente
     * 
     * @param projectId ID del progetto contenitore
     * @param taskId ID del task da recuperare
     * @param authentication informazioni utente autenticato
     * @return task richiesto o 404 se non trovato/non autorizzato
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long projectId,
                                          @PathVariable Long taskId,
                                          Authentication authentication) {
        // Verifica che il progetto appartenga all'utente autenticato
        Optional<Project> project = getProjectIfOwned(projectId, authentication);
        if (project.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Cerca il task verificando che appartenga al progetto
        Optional<Task> task = taskRepository.findByIdAndProject(taskId, project.get());
        
        if (task.isPresent()) {
            return ResponseEntity.ok(task.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Aggiorna un task esistente
     * Solo se appartiene a un progetto dell'utente autenticato
     * 
     * @param projectId ID del progetto contenitore
     * @param taskId ID del task da aggiornare
     * @param taskDetails nuovi dati del task
     * @param authentication informazioni utente autenticato
     * @return task aggiornato o 404 se non trovato/non autorizzato
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<Task> updateTask(@PathVariable Long projectId,
                                         @PathVariable Long taskId,
                                         @Valid @RequestBody Task taskDetails,
                                         Authentication authentication) {
        // Verifica che il progetto appartenga all'utente autenticato
        Optional<Project> project = getProjectIfOwned(projectId, authentication);
        if (project.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Cerca il task verificando che appartenga al progetto
        Optional<Task> optionalTask = taskRepository.findByIdAndProject(taskId, project.get());
        
        if (optionalTask.isPresent()) {
            Task task = optionalTask.get();
            
            // Aggiorna i campi del task
            task.setTitle(taskDetails.getTitle());
            task.setDescription(taskDetails.getDescription());
            task.setStatus(taskDetails.getStatus());
            
            // Salva le modifiche
            Task updatedTask = taskRepository.save(task);
            
            return ResponseEntity.ok(updatedTask);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Elimina un task esistente
     * Solo se appartiene a un progetto dell'utente autenticato
     * 
     * @param projectId ID del progetto contenitore
     * @param taskId ID del task da eliminare
     * @param authentication informazioni utente autenticato
     * @return 204 No Content se eliminato, 404 se non trovato/non autorizzato
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable Long projectId,
                                      @PathVariable Long taskId,
                                      Authentication authentication) {
        // Verifica che il progetto appartenga all'utente autenticato
        Optional<Project> project = getProjectIfOwned(projectId, authentication);
        if (project.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Cerca il task verificando che appartenga al progetto
        Optional<Task> optionalTask = taskRepository.findByIdAndProject(taskId, project.get());
        
        if (optionalTask.isPresent()) {
            // Elimina il task
            taskRepository.delete(optionalTask.get());
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Metodo di utilità per verificare che un progetto appartenga all'utente autenticato
     * Evita duplicazione di codice nei vari endpoint
     * 
     * @param projectId ID del progetto da verificare
     * @param authentication informazioni utente autenticato
     * @return Optional contenente il progetto se appartiene all'utente, empty altrimenti
     */
    private Optional<Project> getProjectIfOwned(Long projectId, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return projectRepository.findByIdAndUser(projectId, currentUser);
    }
}
