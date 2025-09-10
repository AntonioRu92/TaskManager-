package com.taskmanager.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Utility per la gestione dei JSON Web Token (JWT)
 * 
 * Responsabile di:
 * - Generare token JWT per utenti autenticati
 * - Validare token ricevuti nelle richieste
 * - Estrarre informazioni dai token (username, scadenza)
 */
@Component
public class JwtUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    /**
     * Chiave segreta per firmare i JWT
     * Configurabile tramite application.properties
     * Default: chiave di esempio (DA CAMBIARE IN PRODUZIONE!)
     */
    @Value("${taskmanager.jwtSecret:mySecretKey}")
    private String jwtSecret;

    /**
     * Durata del token in millisecondi
     * Default: 86400000ms = 24 ore
     */
    @Value("${taskmanager.jwtExpirationMs:86400000}")
    private int jwtExpirationMs;

    /**
     * Genera un token JWT per un utente autenticato
     * 
     * @param authentication oggetto Authentication di Spring Security
     * @return token JWT come stringa
     */
    public String generateJwtToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        
        return Jwts.builder()
                .setSubject(userPrincipal.getUsername()) // Username come subject
                .setIssuedAt(new Date()) // Data di creazione
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs)) // Scadenza
                .signWith(key(), SignatureAlgorithm.HS512) // Firma con algoritmo HS512
                .compact();
    }

    /**
     * Crea la chiave di firma dai bytes della secret key
     * 
     * @return chiave per firmare/verificare i JWT
     */
    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    /**
     * Estrae lo username dal token JWT
     * 
     * @param token token JWT da cui estrarre l'username
     * @return username contenuto nel token
     */
    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Valida un token JWT verificando:
     * - Firma corretta
     * - Token non scaduto
     * - Formato valido
     * 
     * @param authToken token da validare
     * @return true se il token è valido, false altrimenti
     */
    public boolean validateJwtToken(String authToken) {
        try {
            // Tenta di parsare il token - se valido non solleva eccezioni
            Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Token JWT malformato: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("Token JWT scaduto: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("Token JWT non supportato: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string è vuoto: {}", e.getMessage());
        }
        return false;
    }
}
