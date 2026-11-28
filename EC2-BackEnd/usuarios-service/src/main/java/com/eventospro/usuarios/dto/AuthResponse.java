package com.eventospro.usuarios.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UsuarioDTO usuario) {

    public static AuthResponse of(String accessToken, String refreshToken, long expiresIn, UsuarioDTO usuario) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresIn, usuario);
    }
}
