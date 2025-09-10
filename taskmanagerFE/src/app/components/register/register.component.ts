import { Component } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { RouterModule, Router } from "@angular/router";
import { AuthService } from "../../services/auth.service";

/**
 * Componente per la pagina di registrazione
 */
@Component({
  selector: "app-register",
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: "./register.component.html",
  styleUrls: ["./register.component.scss"],
})
export class RegisterComponent {
  credentials = {
    username: "",
    email: "",
    password: "",
  };

  confirmPassword = "";
  error: string = "";
  successMessage: string = "";
  isLoading: boolean = false;

  constructor(private authService: AuthService, private router: Router) {}

  async onSubmit() {
    if (this.isLoading) return;

    this.error = "";
    this.successMessage = "";
    this.isLoading = true;

    if (this.credentials.password !== this.confirmPassword) {
      this.error = "Le password non corrispondono";
      this.isLoading = false;
      return;
    }

    try {
      const signupRequest = {
        username: this.credentials.username,
        email: this.credentials.email,
        password: this.credentials.password,
      };

      this.authService.register(signupRequest).subscribe({
        next: (response) => {
          this.successMessage = "Registrazione completata con successo! Ora puoi effettuare il login.";
          this.isLoading = false;

          // Reindirizza al login dopo 2 secondi
          setTimeout(() => {
            this.router.navigate(["/login"]);
          }, 2000);
        },
        error: (error) => {
          console.error("Register error:", error);
          this.error = error.error?.message || "Errore durante la registrazione";
          this.isLoading = false;
        },
      });
    } catch (error) {
      this.error = "Errore di connessione. Riprova più tardi.";
      console.error("Register error:", error);
      this.isLoading = false;
    }
  }
}
