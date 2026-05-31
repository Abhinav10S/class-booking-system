package com.booking.system.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger UI configuration.
 * Access Swagger UI at: http://localhost:8080/api/swagger-ui.html
 * Access raw JSON at:   http://localhost:8080/api/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Global Class Offering Booking System")
                        .description("""
                            ## Overview
                            A backend service for a global live-learning platform where teachers
                            conduct online classes for students across different countries and timezones.
                            
                            ## Key Features
                            - **Timezone-aware**: All session times are stored in UTC and converted
                              to the viewer's local timezone on display.
                            - **Conflict detection**: A parent cannot book overlapping offerings.
                            - **Concurrency-safe**: Simultaneous booking attempts are handled safely
                              using DB-level pessimistic locking and optimistic version control.
                            - **Capacity control**: Offerings can have a maximum student capacity.
                            
                            ## Timezone Format
                            All timezones must be valid **IANA timezone identifiers**, e.g.:
                            - `America/New_York`
                            - `Asia/Kolkata`
                            - `Europe/London`
                            - `UTC`
                            
                            ## Time Format
                            All times in request bodies must be in **ISO-8601 UTC** format, e.g.:
                            `2025-06-07T10:00:00Z`
                            
                            ## Workflow
                            1. Create courses (`POST /v1/courses`)
                            2. Register a teacher (`POST /v1/teachers/register`)
                            3. Teacher creates an offering (`POST /v1/teachers/{id}/offerings`)
                            4. Teacher adds sessions (`POST /v1/teachers/{id}/offerings/{id}/sessions/bulk`)
                            5. Register a parent (`POST /v1/parents/register`)
                            6. Parent browses offerings (`GET /v1/parents/{id}/offerings`)
                            7. Parent books an offering (`POST /v1/parents/{id}/bookings`)
                            8. Parent views bookings in their local timezone (`GET /v1/parents/{id}/bookings`)
                            """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Engineering Team")
                                .email("engineering@bookingsystem.com"))
                        .license(new License()
                                .name("MIT License")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080/api")
                                .description("Local Development Server")
                ))
                .components(new Components());
    }
}
