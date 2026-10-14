package com.megasupply.pos_backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpMethod;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;

/**
 * Main security configuration class for the POS backend.
 * Defines access rules, password encoding, CORS policies, and registers the custom JWT filter.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Activates method-level security annotations like @PreAuthorize across the application
public class SecurityConfig {

    private final JwtRequestFilter jwtRequestFilter;
    private final CustomUserDetailsService customUserDetailsService;

    // Comma-separated list of browser addresses allowed to call this API (set app.cors.allowed-origins for production)
    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private String allowedOrigins;

    // Constructor injection for our custom security components
    public SecurityConfig(JwtRequestFilter jwtRequestFilter, CustomUserDetailsService customUserDetailsService) {
        this.jwtRequestFilter = jwtRequestFilter;
        this.customUserDetailsService = customUserDetailsService;
    }

    /**
     * Configures the core security filter chain.
     * Determines which endpoints are public and which require JWT authentication.
     *
     * @param http The HttpSecurity builder.
     * @return The configured SecurityFilterChain.
     * @throws Exception If an error occurs during configuration.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Public: only login and token refresh
                        .requestMatchers("/api/v1/auth/login", "/api/v1/auth/refresh-token", "/api/v1/auth/logout").permitAll()
                        .requestMatchers("/api/v1/public/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // Admin only: creating users and processing refunds
                        .requestMatchers("/api/v1/auth/register", "/api/v1/user/**", "/api/v1/returns/**").hasRole("ADMIN")

                        // Inventory (phones, accessories, categories) can only be CHANGED by admins.
                        // Cashiers can still read it, because billing needs the item list.
                        .requestMatchers(HttpMethod.POST, "/api/v1/mobile-phone/**", "/api/v1/accessory/**", "/api/v1/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/mobile-phone/**", "/api/v1/accessory/**", "/api/v1/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/mobile-phone/**", "/api/v1/accessory/**", "/api/v1/categories/**").hasRole("ADMIN")

                        // Everything else needs a valid login
                        .anyRequest().authenticated()
                )
                // Missing/expired token -> 401 (so the Angular interceptor can refresh it)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configures global CORS (Cross-Origin Resource Sharing) settings.
     * Allows the Angular frontend to communicate with this backend without browser security blocks.
     *
     * @return The configured CorsConfigurationSource.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Allow requests specifically from the Angular development server
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(",")).map(String::trim).filter(origin -> !origin.isEmpty()).toList());

        // Allow all standard HTTP methods, importantly including OPTIONS for preflight requests
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Allow essential headers, specifically the Authorization header containing the JWT
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));

        // Allow credentials to ensure tokens pass through successfully
        configuration.setAllowCredentials(true);

        // Apply these settings to all API paths
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /**
     * Configures the BCrypt password encoder for secure password hashing.
     *
     * @return The PasswordEncoder instance.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes the standard AuthenticationManager as a Bean for use in controllers.
     *
     * @param authenticationConfiguration The global authentication configuration.
     * @return The AuthenticationManager.
     * @throws Exception If the manager cannot be retrieved.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}