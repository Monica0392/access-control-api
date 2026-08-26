package com.accesscontrol.api.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI accessControlOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Access Control API")
                        .description("Microservicio de validación de acceso NFC con Clean Architecture")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Access Control Team")
                                .email("access-control@example.com")));
    }
}
