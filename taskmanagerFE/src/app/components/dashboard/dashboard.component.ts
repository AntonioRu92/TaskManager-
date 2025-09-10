import { Component, OnInit, OnDestroy } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { RouterModule, Router } from "@angular/router";
import { Subject } from "rxjs";
import { takeUntil, finalize } from "rxjs/operators";
import { ProjectService } from "../../services/project.service";
import { AuthService } from "../../services/auth.service";
import { Project } from "../../models/project.model";
import { TaskStatus } from "../../models/project.model";

/**
 * Componente per la dashboard principale
 */
@Component({
  selector: "app-dashboard",
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: "./dashboard.component.html",
  styleUrls: ["./dashboard.component.scss"],
})
export class DashboardComponent implements OnInit, OnDestroy {
  /** Subject per gestire la sottoscrizione dei componenti */
  private destroy$ = new Subject<void>();

  /** Lista dei progetti dell'utente */
  projects: Project[] = [];

  /** Flag per mostrare lo stato di caricamento */
  isLoading = false;

  /** Flag per mostrare il form di creazione progetto */
  showCreateForm = false;

  /** Nome del nuovo progetto da creare */
  newProjectName = "";

  /** Descrizione del nuovo progetto da creare */
  newProjectDescription = "";

  /** Flag per lo stato di creazione progetto */
  isCreatingProject = false;

  /** Messaggio di errore da mostrare */
  errorMessage = "";

  /** Nome dell'utente corrente */
  currentUser = "";

  constructor(private projectService: ProjectService, private authService: AuthService, private router: Router) {}

  /**
   * Inizializzazione del componente
   */
  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    this.currentUser = user?.username || "";
    this.loadProjects();
  }

  /**
   * Cleanup delle sottoscrizioni
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Carica la lista dei progetti dell'utente
   */
  loadProjects(): void {
    this.isLoading = true;
    this.errorMessage = "";

    this.projectService
      .getUserProjects()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => (this.isLoading = false))
      )
      .subscribe({
        next: (projects: Project[]) => {
          this.projects = projects;
          console.log("Projects loaded:", projects);
        },
        error: (error: any) => {
          console.error("Error loading projects:", error);
          if (error.status === 401) {
            this.authService.logout();
            this.router.navigate(["/login"]);
          } else {
            this.errorMessage = "Errore nel caricamento dei progetti";
          }
        },
      });
  }

  /**
   * Mostra/nasconde il form di creazione progetto
   */
  toggleCreateForm(): void {
    this.showCreateForm = !this.showCreateForm;
    if (!this.showCreateForm) {
      this.resetCreateForm();
    }
  }

  /**
   * Resetta il form di creazione progetto
   */
  private resetCreateForm(): void {
    this.newProjectName = "";
    this.newProjectDescription = "";
    this.errorMessage = "";
  }

  /**
   * Crea un nuovo progetto
   */
  createProject(): void {
    if (!this.newProjectName.trim()) {
      this.errorMessage = "Il nome del progetto è obbligatorio";
      return;
    }

    this.isCreatingProject = true;
    this.errorMessage = "";

    const projectData = {
      name: this.newProjectName.trim(),
      description: this.newProjectDescription.trim(),
    };

    this.projectService
      .createProject(projectData)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => (this.isCreatingProject = false))
      )
      .subscribe({
        next: (project) => {
          console.log("Project created:", project);
          this.projects.push(project);
          this.resetCreateForm();
          this.showCreateForm = false;
        },
        error: (error) => {
          console.error("Error creating project:", error);
          if (error.status === 401) {
            this.authService.logout();
            this.router.navigate(["/login"]);
          } else {
            this.errorMessage = error.error?.message || "Errore nella creazione del progetto";
          }
        },
      });
  }

  /**
   * Naviga ai dettagli di un progetto
   *
   * @param projectId ID del progetto
   */
  viewProject(projectId: number): void {
    this.router.navigate(["/projects", projectId]);
  }

  /**
   * Elimina un progetto
   *
   * @param project progetto da eliminare
   */
  deleteProject(project: Project, event: Event): void {
    event.stopPropagation(); // Previene la navigazione al progetto

    if (!confirm(`Sei sicuro di voler eliminare il progetto "${project.name}"?`)) {
      return;
    }

    this.projectService
      .deleteProject(project.id!)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          console.log("Project deleted:", project.id);
          this.projects = this.projects.filter((p) => p.id !== project.id);
        },
        error: (error) => {
          console.error("Error deleting project:", error);
          if (error.status === 401) {
            this.authService.logout();
            this.router.navigate(["/login"]);
          } else {
            this.errorMessage = "Errore nell'eliminazione del progetto";
          }
        },
      });
  }

  /**
   * Esegue il logout dell'utente
   */
  logout(): void {
    this.authService.logout();
    this.router.navigate(["/login"]);
  }

  /**
   * Getter per il numero totale di task
   */
  get totalTasks(): number {
    return this.projects.reduce((total, project) => total + (project.tasks?.length || 0), 0);
  }

  /**
   * Getter per il numero di task completate
   */
  get completedTasks(): number {
    return this.projects.reduce((total, project) => {
      return total + (project.tasks?.filter((task) => task.status === TaskStatus.DONE).length || 0);
    }, 0);
  }

  /**
   * Getter per il numero di progetti attivi
   */
  get activeProjects(): number {
    return this.projects.filter(
      (project) => project.tasks?.some((task) => task.status !== TaskStatus.DONE) || !project.tasks?.length
    ).length;
  }

  /**
   * TrackBy function per ottimizzare il rendering della lista progetti
   */
  trackByProjectId(index: number, project: Project): number {
    return project.id || index;
  }

  /**
   * Calcola il numero di task completati per un progetto
   */
  getCompletedTasksCount(project: Project): number {
    return project.tasks?.filter((task) => task.status === TaskStatus.DONE).length || 0;
  }

  /**
   * Calcola la percentuale di progresso di un progetto
   */
  getProgressPercentage(project: Project): number {
    const totalTasks = project.tasks?.length || 0;
    if (totalTasks === 0) return 0;

    const completedTasks = this.getCompletedTasksCount(project);
    return Math.round((completedTasks / totalTasks) * 100);
  }

  /**
   * Determina il colore della barra di progresso
   */
  getProgressColor(project: Project): "primary" | "accent" | "warn" {
    const percentage = this.getProgressPercentage(project);
    if (percentage >= 80) return "accent";
    if (percentage >= 50) return "primary";
    return "warn";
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
