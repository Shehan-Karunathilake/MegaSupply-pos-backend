package com.megasupply.pos_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * The primary entry point for the Mega Supply POS Backend System.
 * This class bootstraps the Spring context, initializes auto-configurations,
 * and starts the embedded web server.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@SpringBootApplication
@EnableScheduling // Enables Spring's scheduled task execution for automated background jobs (e.g., Inventory alerts)
@EnableCaching    // Enables Spring's annotation-driven cache management capability to optimize API performance
public class PosBackendApplication {

	/**
	 * Main method to launch the Spring Boot application.
	 *
	 * @param args Command line arguments passed during application startup.
	 */
	public static void main(String[] args) {
		SpringApplication.run(PosBackendApplication.class, args);
	}

}