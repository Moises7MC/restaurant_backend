package com.restaurante.pedidos_api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("API Sistema de Pedidos - Restaurante")
                .version("1.0")
                .description("API REST para gestión de pedidos en restaurante. " +
                            "Permite gestionar platos, mesas, meseros y pedidos.")
                .contact(new Contact()
                    .name("Tu Nombre")
                    .email("tu@email.com")));
    }
}