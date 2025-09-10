import { Component } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { RouterModule, Router } from "@angular/router";
import { AuthService } from "../../services/auth.service";

/**
 * Componente per la pagina di login
 */
@Component({
  selector: "app-login",
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: "./login.component.html",
  styleUrls: ["./login.component.scss"],
})
export class LoginComponent {
  credentials = {
    username: "",
    password: "",
  };

  error: string = "";
  isLoading: boolean = false;

  constructor(private authService: AuthService, private router: Router) {}

  async onSubmit() {
    if (this.isLoading) return;

    this.error = "";
    this.isLoading = true;

    try {
      const loginRequest = {
        username: this.credentials.username,
        password: this.credentials.password,
      };

      this.authService.login(loginRequest).subscribe({
        next: (response) => {
          // Login riuscito - redirect alla dashboard
          this.router.navigate(["/dashboard"]);
          this.isLoading = false;
        },
        error: (error) => {
          console.error("Login error:", error);
          this.error = error.error?.message || "Credenziali non valide";
          this.isLoading = false;
        },
      });
    } catch (error) {
      this.error = "Errore di connessione. Riprova più tardi.";
      console.error("Login error:", error);
      this.isLoading = false;
    }
  }
}
