package com.taskmanager.demo.config;

import com.taskmanager.demo.security.AuthEntryPointJwt;
import com.taskmanager.demo.security.AuthTokenFilter;
import com.taskmanager.demo.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Configurazione della sicurezza dell'applicazione
 * 
 * Configura:
 * - Autenticazione JWT
 * - CORS per permettere richieste dal frontend
 * - Autorizzazioni per endpoint pubblici e protetti
 * - Password encoding con BCrypt
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // Abilita @PreAuthorize, @PostAuthorize
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    /**
     * Crea il filtro JWT per l'autenticazione basata su token
     * 
     * @return istanza del filtro JWT
     */
    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    /**
     * Provider per l'autenticazione DAO (Data Access Object)
     * Collega UserDetailsService e PasswordEncoder per l'autenticazione
     * 
     * @return provider di autenticazione configurato
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Authentication Manager per gestire il processo di autenticazione
     * Utilizzato nei controller per autenticare username/password
     * 
     * @param authConfig configurazione di autenticazione
     * @return authentication manager
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Encoder per le password utilizzando BCrypt
     * BCrypt è un algoritmo di hashing sicuro con salt automatico
     * 
     * @return encoder BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configurazione principale della security chain
     * Definisce quali endpoint sono pubblici/protetti e configura JWT
     * 
     * @param http oggetto HttpSecurity per la configurazione
     * @return catena di filtri di sicurezza
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
            // Gestione degli errori di autenticazione
            .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()
            // Gestione sessioni: STATELESS per JWT (no sessioni server)
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
            // Configurazione autorizzazioni
            .authorizeHttpRequests(authz -> authz
                // Endpoint pubblici (non richiedono autenticazione)
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                // Tutti gli altri endpoint richiedono autenticazione
                .anyRequest().authenticated()
            );

        // Configura il provider di autenticazione
        http.authenticationProvider(authenticationProvider());

        // Aggiunge il filtro JWT prima del filtro standard di autenticazione
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configurazione CORS per permettere richieste dal frontend
     * Necessario quando frontend e backend sono su domini/porte diverse
     * 
     * @return configurazione CORS
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Domini consentiti (frontend)
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        
        // Metodi HTTP consentiti
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        
        // Headers consentiti
        configuration.setAllowedHeaders(Arrays.asList("*"));
        
        // Permette l'invio di credenziali (cookies, authorization headers)
        configuration.setAllowCredentials(true);

        // Applica la configurazione a tutti gli endpoint
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
