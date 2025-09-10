import { Routes } from "@angular/router";
import { LoginComponent } from "./components/login/login.component";
import { RegisterComponent } from "./components/register/register.component";
import { DashboardComponent } from "./components/dashboard/dashboard.component";
import { ProjectDetailComponent } from "./components/project-detail/project-detail.component";
import { AuthGuard } from "./guards/auth.guard";

export const routes: Routes = [
  // Redirect root to login
  { path: "", redirectTo: "/login", pathMatch: "full" },

  // Public routes
  { path: "login", component: LoginComponent },
  { path: "register", component: RegisterComponent },

  // Protected routes
  {
    path: "dashboard",
    component: DashboardComponent,
    canActivate: [AuthGuard],
  },
  {
    path: "projects/:id",
    component: ProjectDetailComponent,
    canActivate: [AuthGuard],
  },

  // Wildcard route - must be last
  { path: "**", redirectTo: "/login" },
];
