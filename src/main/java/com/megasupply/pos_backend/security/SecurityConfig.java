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

import java.util.Arrays;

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
                // 1. Enable CORS using the customizer (Must be defined before authorization rules)
                .cors(Customizer.withDefaults())

                // 2. Disable CSRF protection as we are using stateless JWTs, not session cookies
                .csrf(csrf -> csrf.disable())

                // 3. Define endpoint access rules
                .authorizeHttpRequests(auth -> auth
                        // Allow unauthenticated access to the authentication endpoints (login/register)
                        .requestMatchers("/api/v1/auth/**").permitAll()

                        // 💡 NEW: Allow unauthenticated access to the public APIs (e.g., Customer Repair Tracking)
                        .requestMatchers("/api/v1/public/**").permitAll()

                        // Allow unauthenticated access to Swagger UI for API documentation
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // All other requests must be authenticated via JWT
                        .anyRequest().authenticated()
                )

                // 4. Configure session management to be strictly stateless (no HTTP sessions)
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 5. Inject our custom JWT filter BEFORE the standard Spring Security password filter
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
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));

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