package com.bookworm.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Book Store E-Commerce API")
                        .version("1.0.0")
                        .description("Comprehensive Spring Boot 3 RESTful API for Book Store E-Commerce Application (\"Book Worm\").\n\n" +
                                     "Includes full CRUD support for Users, Categories, Books, Carts, Cart Items, Orders, and Payments.")
                        .contact(new Contact()
                                .name("Book Store API Support")
                                .email("support@bookworm.example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/v1").description("Local Development Server"),
                        new Server().url("https://api.bookworm.example.com/v1").description("Production Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter JWT Bearer token for authorized requests")));
    }
}
