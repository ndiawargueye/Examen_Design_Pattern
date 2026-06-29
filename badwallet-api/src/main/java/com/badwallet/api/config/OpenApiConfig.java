package com.badwallet.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI badWalletOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BadWallet API")
                        .description("API de portefeuille électronique - Examen Design Patterns L3 S2 2026")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("BadWallet Team")
                                .email("douvewane85@gmail.com"))
                        .license(new License().name("MIT")));
    }
}
