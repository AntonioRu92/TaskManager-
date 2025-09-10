import { HttpInterceptorFn } from "@angular/common/http";
import { inject } from "@angular/core";
import { catchError, throwError } from "rxjs";
import { AuthService } from "../services/auth.service";
import { Router } from "@angular/router";

/**
 * Interceptor funzionale per l'aggiunta automatica del token JWT alle richieste
 *
 * Responsabilità:
 * - Aggiunge il token JWT all'header Authorization delle richieste autenticate
 * - Gestisce errori di autenticazione (401)
 * - Esclude endpoint pubblici come login e register
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Lista degli endpoint pubblici che non richiedono autenticazione
  const publicEndpoints = ["/api/auth/login", "/api/auth/register"];

  // Verifica se l'endpoint è pubblico
  const isPublicEndpoint = publicEndpoints.some((endpoint) => req.url.includes(endpoint));

  // Se è un endpoint pubblico, procedi senza modifiche
  if (isPublicEndpoint) {
    return next(req);
  }

  // Ottieni il token JWT
  const token = authService.getToken();

  // Se c'è un token, aggiungilo all'header Authorization
  let authReq = req;
  if (token) {
    authReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    });
  }

  // Processa la richiesta e gestisce errori di autenticazione
  return next(authReq).pipe(
    catchError((error) => {
      if (error.status === 401) {
        // Token scaduto o non valido - effettua logout
        console.log("Token expired or invalid, logging out...");
        authService.logout();
        router.navigate(["/login"]);
      }
      return throwError(() => error);
    })
  );
};
