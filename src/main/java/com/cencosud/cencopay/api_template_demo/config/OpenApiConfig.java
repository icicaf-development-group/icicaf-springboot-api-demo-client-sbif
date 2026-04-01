package com.cencosud.cencopay.api_template_demo.config;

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
                        .title("API Template Demo")
                        .description("API REST de CencoPay - template base")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("CencoPay Migration Team")
                                .email("cencopay@cencosud.com")));
    }
}