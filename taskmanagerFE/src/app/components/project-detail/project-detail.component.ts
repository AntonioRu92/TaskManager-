import { Component, OnInit, OnDestroy } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { ActivatedRoute, Router, RouterModule } from "@angular/router";
import { Subject } from "rxjs";
import { takeUntil, finalize, switchMap } from "rxjs/operators";
import { ProjectService } from "../../services/project.service";
import { TaskService } from "../../services/task.service";
import { AuthService } from "../../services/auth.service";
import { Project, Task, TaskStatus } from "../../models/project.model";

/**
 * Componente per la visualizzazione e gestione dei dettagli di un progetto
 */
@Component({
  selector: "app-project-detail",
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: "./project-detail.component.html",
  styleUrls: ["./project-detail.component.scss"],
})
export class ProjectDetailComponent implements OnInit, OnDestroy {
  /** Subject per gestire le sottoscrizioni */
  private destroy$ = new Subject<void>();

  /** Progetto corrente */
  project: Project | null = null;

  /** ID del progetto */
  projectId!: number;

  /** Flag per lo stato di caricamento */
  isLoading = false;

  /** Flag per mostrare il form di creazione task */
  showCreateTaskForm = false;

  /** Flag per lo stato di creazione task */
  isCreatingTask = false;

  /** Dati del nuovo task */
  newTask: Partial<Task> = {
    title: "",
    description: "",
    status: TaskStatus.TODO,
  };

  /** Task in fase di modifica */
  editingTask: Task | null = null;

  /** Messaggio di errore */
  errorMessage = "";

  /** Enum per il template */
  TaskStatus = TaskStatus;

  /** Lista dei possibili stati dei task */
  taskStatuses = [
    { value: TaskStatus.TODO, label: "Da Fare", color: "#ff6b6b", icon: "radio_button_unchecked" },
    { value: TaskStatus.IN_PROGRESS, label: "In Corso", color: "#4ecdc4", icon: "schedule" },
    { value: TaskStatus.DONE, label: "Completato", color: "#51cf66", icon: "task_alt" },
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private projectService: ProjectService,
    private taskService: TaskService,
    private authService: AuthService
  ) {}

  /**
   * Inizializzazione del componente
   */
  ngOnInit(): void {
    this.route.params.pipe(takeUntil(this.destroy$)).subscribe((params) => {
      this.projectId = +params["id"];
      if (isNaN(this.projectId)) {
        this.router.navigate(["/dashboard"]);
        return;
      }
      this.loadProject();
    });
  }

  /**
   * Cleanup delle sottoscrizioni
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Carica i dettagli del progetto
   */
  private loadProject(): void {
    this.isLoading = true;
    this.errorMessage = "";

    this.projectService
      .getProject(this.projectId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => (this.isLoading = false))
      )
      .subscribe({
        next: (project: Project) => {
          this.project = project;
          console.log("Project loaded:", project);
        },
        error: (error: any) => {
          console.error("Error loading project:", error);
          if (error.status === 404) {
            this.errorMessage = "Progetto non trovato";
            setTimeout(() => this.router.navigate(["/dashboard"]), 2000);
          } else if (error.status === 401) {
            this.authService.logout();
            this.router.navigate(["/login"]);
          } else {
            this.errorMessage = "Errore nel caricamento del progetto";
          }
        },
      });
  }

  /**
   * Mostra/nasconde il form di creazione task
   */
  toggleCreateTaskForm(): void {
    this.showCreateTaskForm = !this.showCreateTaskForm;
    if (!this.showCreateTaskForm) {
      this.resetTaskForm();
    }
  }

  /**
   * Resetta il form del task
   */
  private resetTaskForm(): void {
    this.newTask = {
      title: "",
      description: "",
      status: TaskStatus.TODO,
    };
    this.errorMessage = "";
  }

  /**
   * Crea un nuovo task
   */
  createTask(): void {
    if (!this.newTask.title?.trim()) {
      this.errorMessage = "Il titolo del task è obbligatorio";
      return;
    }

    this.isCreatingTask = true;
    this.errorMessage = "";

    const taskData = {
      title: this.newTask.title!.trim(),
      description: this.newTask.description?.trim() || "",
      status: this.newTask.status!,
    };

    this.taskService
      .createTask(this.projectId, taskData)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => (this.isCreatingTask = false))
      )
      .subscribe({
        next: (task: Task) => {
          console.log("Task created:", task);
          if (this.project) {
            this.project.tasks = this.project.tasks || [];
            this.project.tasks.push(task);
          }
          this.resetTaskForm();
          this.showCreateTaskForm = false;
        },
        error: (error: any) => {
          console.error("Error creating task:", error);
          this.errorMessage = error.error?.message || "Errore nella creazione del task";
        },
      });
  }

  /**
   * Inizia la modifica di un task
   */
  startEditTask(task: Task): void {
    this.editingTask = { ...task };
  }

  /**
   * Annulla la modifica del task
   */
  cancelEditTask(): void {
    this.editingTask = null;
  }

  /**
   * Salva le modifiche del task
   */
  saveTask(): void {
    if (!this.editingTask || !this.editingTask.title?.trim()) {
      return;
    }

    const taskData = {
      title: this.editingTask.title.trim(),
      description: this.editingTask.description?.trim() || "",
      status: this.editingTask.status,
    };

    this.taskService
      .updateTask(this.projectId, this.editingTask.id!, taskData)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (updatedTask: Task) => {
          console.log("Task updated:", updatedTask);
          if (this.project?.tasks) {
            const index = this.project.tasks.findIndex((t) => t.id === updatedTask.id);
            if (index !== -1) {
              this.project.tasks[index] = updatedTask;
            }
          }
          this.editingTask = null;
        },
        error: (error: any) => {
          console.error("Error updating task:", error);
          this.errorMessage = "Errore nell'aggiornamento del task";
        },
      });
  }

  /**
   * Elimina un task
   */
  deleteTask(task: Task): void {
    if (!confirm(`Sei sicuro di voler eliminare il task "${task.title}"?`)) {
      return;
    }

    this.taskService
      .deleteTask(this.projectId, task.id!)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          console.log("Task deleted:", task.id);
          if (this.project?.tasks) {
            this.project.tasks = this.project.tasks.filter((t) => t.id !== task.id);
          }
        },
        error: (error: any) => {
          console.error("Error deleting task:", error);
          this.errorMessage = "Errore nell'eliminazione del task";
        },
      });
  }

  /**
   * Cambia lo stato di un task
   */
  changeTaskStatus(task: Task, newStatus: TaskStatus): void {
    const taskData = {
      title: task.title,
      description: task.description || "",
      status: newStatus,
    };

    this.taskService
      .updateTask(this.projectId, task.id!, taskData)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (updated: Task) => {
          console.log("Task status updated:", updated);
          if (this.project?.tasks) {
            const index = this.project.tasks.findIndex((t) => t.id === updated.id);
            if (index !== -1) {
              this.project.tasks[index] = updated;
            }
          }
        },
        error: (error: any) => {
          console.error("Error updating task status:", error);
          this.errorMessage = "Errore nell'aggiornamento dello stato";
        },
      });
  }

  /**
   * Ritorna alla dashboard
   */
  goBack(): void {
    this.router.navigate(["/dashboard"]);
  }

  /**
   * Ottiene le informazioni sullo stato del task
   */
  getTaskStatusInfo(status: TaskStatus) {
    return this.taskStatuses.find((s) => s.value === status);
  }

  /**
   * Calcola la percentuale di completamento
   */
  get completionPercentage(): number {
    if (!this.project?.tasks?.length) return 0;
    const completed = this.project.tasks.filter((t) => t.status === TaskStatus.DONE).length;
    return Math.round((completed / this.project.tasks.length) * 100);
  }

  /**
   * Raggruppa i task per stato
   */
  get tasksByStatus() {
    if (!this.project?.tasks) return { TODO: [], IN_PROGRESS: [], DONE: [] };

    return {
      TODO: this.project.tasks.filter((t) => t.status === TaskStatus.TODO),
      IN_PROGRESS: this.project.tasks.filter((t) => t.status === TaskStatus.IN_PROGRESS),
      DONE: this.project.tasks.filter((t) => t.status === TaskStatus.DONE),
    };
  }

  /**
   * TrackBy function per ottimizzare il rendering della lista task
   */
  trackByTaskId(index: number, task: Task): number {
    return task.id || index;
  }

  /**
   * Formatta una data per la visualizzazione
   */
  formatDate(date: string | Date): string {
    if (!date) return "N/A";

    const d = new Date(date);
    return d.toLocaleDateString("it-IT", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
    });
  }
}
