package com.cencosud.cencopay.api_demo_client_sbif;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ApiDemoClientSbifApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiDemoClientSbifApplication.class, args);
	}

}
