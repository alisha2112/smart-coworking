package com.coworking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Coworking API")
                        .version("1.0.0")
                        .description("Інтерактивна документація REST API для управління коворкінгом.")
                        .contact(new Contact()
                                .name("Твоє Ім'я")
                                .email("hello@smartcoworking.com")));
    }
}