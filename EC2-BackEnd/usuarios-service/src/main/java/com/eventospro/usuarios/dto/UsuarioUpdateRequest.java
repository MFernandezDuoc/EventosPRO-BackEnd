package com.eventospro.usuarios.dto;

import com.eventospro.usuarios.domain.Rol;

public record UsuarioUpdateRequest(
        String nombre,
        String empresa,
        String email,
        String password,
        String telefono,
        Rol rol,
        Boolean activo) {
}
