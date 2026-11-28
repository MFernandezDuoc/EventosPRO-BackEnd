package com.eventospro.eventos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI eventosOpenAPI() {
		String schemeName = "bearerAuth";
		return new OpenAPI()
			.info(new Info()
					.title("EventosPro - Eventos Service")
					.description("API de eventos, salones, servicios, proveedores y reportes")
					.version("1.0"))
			.components(new Components().addSecuritySchemes(schemeName,
					new SecurityScheme()
							.type(SecurityScheme.Type.HTTP)
							.scheme("bearer")
							.bearerFormat("JWT")))
			.addSecurityItem(new SecurityRequirement().addList(schemeName));
	}

}
