package com.eventospro.eventos.config;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			JwtAuthenticationFilter jwtAuthenticationFilter,
			ObjectMapper objectMapper) throws Exception {
		http
			.csrf(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/eventos", "/api/eventos/*",
						"/api/eventos/salones", "/api/eventos/servicios").permitAll()
				.requestMatchers(HttpMethod.POST, "/api/eventos", "/api/eventos/disponibilidad").permitAll()
				.requestMatchers(HttpMethod.POST, "/api/eventos/*/siguiente-estado").hasRole("ADMIN")
				.requestMatchers(HttpMethod.PUT, "/api/eventos/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.DELETE, "/api/eventos/**").hasRole("ADMIN")
				.requestMatchers("/api/proveedores/**").hasAnyRole("ADMIN", "PROVEEDOR")
				.requestMatchers("/api/reportes/eventos/**").hasRole("ADMIN")
				.anyRequest().authenticated())
			.exceptionHandling(exceptions -> exceptions
				.authenticationEntryPoint((request, response, exception) ->
						writeError(response, objectMapper, 401, "No autorizado"))
				.accessDeniedHandler((request, response, exception) ->
						writeError(response, objectMapper, 403, "Acceso denegado")))
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	private static void writeError(jakarta.servlet.http.HttpServletResponse response,
			ObjectMapper objectMapper, int status, String message) throws java.io.IOException {
		response.setStatus(status);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		objectMapper.writeValue(response.getWriter(), Map.of("error", message));
	}

}
