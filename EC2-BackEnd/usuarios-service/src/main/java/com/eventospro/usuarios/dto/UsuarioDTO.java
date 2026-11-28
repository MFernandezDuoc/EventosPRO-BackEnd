package com.eventospro.usuarios.dto;

import com.eventospro.usuarios.domain.Rol;

public record UsuarioDTO(
        String id,
        String nombre,
        String empresa,
        String email,
        Rol rol,
        String telefono,
        boolean activo) {
}
