package com.megasupply.pos_backend.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for setting up the ModelMapper library.
 *
 * In a Spring Boot application, we strictly separate Database representations (Entities)
 * from the data we send to the Client/Frontend (DTOs - Data Transfer Objects).
 *
 * ModelMapper acts as an automated "Smart Translator". It automatically copies matching
 * data fields from an Entity to a DTO (and vice-versa), saving us from writing
 * hundreds of lines of repetitive getter and setter methods.
 *
 * The @Configuration annotation tells Spring that this class contains setup instructions.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Configuration
public class ModelMapperConfig {

    /**
     * Creates and registers the ModelMapper instance into the Spring Application Context.
     *
     * The @Bean annotation acts as an instruction to the Spring Boot framework:
     * "Run this method, take the object it returns (the ModelMapper), and keep it in your memory.
     * Whenever any other Service or Controller in the application asks for a ModelMapper,
     * provide them with this exact instance." (This is known as Dependency Injection).
     *
     * @return A newly initialized ModelMapper object ready for application-wide use.
     */
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}