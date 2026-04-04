package com.cencosud.cencopay.api_demo_client_sbif.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Demo Client SBIF")
                        .description("API REST DEMO")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ICICAF Team")
                                .email("admin@icicaf.cl")));
    }
}