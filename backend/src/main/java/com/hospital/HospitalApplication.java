package com.hospital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================================
 * HOSPITAL MANAGEMENT SYSTEM - Main Application Entry Point
 * ============================================================
 * 
 * @SpringBootApplication combines three annotations:
 * 1. @Configuration     - Marks this as a configuration class
 * 2. @EnableAutoConfiguration - Enables Spring Boot auto-configuration
 * 3. @ComponentScan     - Scans com.hospital package for components
 * 
 * When you run this class, Spring Boot:
 * 1. Starts the embedded Tomcat server on port 8080
 * 2. Scans for all @Component, @Service, @Repository, @Controller classes
 * 3. Creates and wires all beans (dependency injection)
 * 4. Sets up the database connection (H2)
 * 5. Applies security filters (JWT)
 * 6. Makes REST endpoints available
 */
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class HospitalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HospitalApplication.class, args);
    }
}
