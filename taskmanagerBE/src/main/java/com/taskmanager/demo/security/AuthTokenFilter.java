package com.taskmanager.demo.security;

import com.taskmanager.demo.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro per l'autenticazione JWT che viene eseguito per ogni richiesta HTTP
 * 
 * Responsabilità:
 * - Estrarre il token JWT dall'header Authorization
 * - Validare il token
 * - Impostare l'autenticazione nel SecurityContext se il token è valido
 * 
 * Estende OncePerRequestFilter per garantire una sola esecuzione per richiesta
 */
public class AuthTokenFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    /**
     * Metodo principale del filtro eseguito per ogni richiesta HTTP
     * 
     * @param request richiesta HTTP in arrivo
     * @param response risposta HTTP 
     * @param filterChain catena dei filtri da continuare
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        try {
            // Estrae il token JWT dalla richiesta
            String jwt = parseJwt(request);
            
            // Se il token esiste ed è valido, autentica l'utente
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                // Estrae username dal token
                String username = jwtUtils.getUserNameFromJwtToken(jwt);

                // Carica i dettagli dell'utente dal database
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                
                // Crea oggetto Authentication
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails,
                                                              null,
                                                              userDetails.getAuthorities());
                
                // Imposta dettagli aggiuntivi dalla richiesta
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Imposta l'autenticazione nel SecurityContext
                // Ora l'utente è considerato autenticato per questa richiesta
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Impossibile impostare autenticazione utente: {}", e);
        }

        // Continua con la catena dei filtri
        filterChain.doFilter(request, response);
    }

    /**
     * Estrae il token JWT dall'header Authorization della richiesta
     * 
     * L'header deve avere il formato: "Authorization: Bearer <token>"
     * 
     * @param request richiesta HTTP da cui estrarre il token
     * @return token JWT senza il prefisso "Bearer ", null se non presente
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        // Verifica che l'header esista e inizi con "Bearer "
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            // Rimuove il prefisso "Bearer " e restituisce il token
            return headerAuth.substring(7);
        }

        return null;
    }
}
