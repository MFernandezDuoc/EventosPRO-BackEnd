package com.eventospro.eventos.config;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenProvider {

	private final javax.crypto.SecretKey signingKey;

	public JwtTokenProvider(@Value("${jwt.secret}") String secret) {
		this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public AuthenticatedUser parse(String token) {
		Claims claims = Jwts.parser()
				.verifyWith(signingKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();

		String email = claims.getSubject();
		if (email == null || email.isBlank()) {
			throw new JwtException("Token sin sujeto");
		}

		Object rawUserId = claims.get("userId");
		String userId = rawUserId == null ? null : String.valueOf(rawUserId);

		List<GrantedAuthority> authorities = new ArrayList<>();
		Object rawRoles = claims.get("roles");
		if (rawRoles instanceof List<?> roles) {
			for (Object role : roles) {
				if (role == null) {
					continue;
				}
				String value = String.valueOf(role);
				String authority = value.startsWith("ROLE_") ? value : "ROLE_" + value;
				authorities.add(new SimpleGrantedAuthority(authority));
			}
		}
		return new AuthenticatedUser(email, userId, authorities);
	}

	public record AuthenticatedUser(String email, String userId, List<GrantedAuthority> authorities)
			implements Principal {

		@Override
		public String getName() {
			return email;
		}

		@Override
		public boolean equals(Object other) {
			if (this == other) {
				return true;
			}
			if (!(other instanceof AuthenticatedUser that)) {
				return false;
			}
			return Objects.equals(email, that.email);
		}

		@Override
		public int hashCode() {
			return Objects.hash(email);
		}
	}

}
