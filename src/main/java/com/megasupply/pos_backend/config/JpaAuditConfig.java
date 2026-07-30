package com.megasupply.pos_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class to enable JPA Auditing across the enterprise application.
 * Links the automated auditing mechanism with our custom AuditorAware implementation
 * to accurately track user modifications.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware") // Maps to the @Component("auditorAware") we created
public class JpaAuditConfig {
    // Configuration logic is fully handled by the annotations.
}