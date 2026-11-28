package com.eventospro.usuarios.dto;

import com.eventospro.usuarios.domain.Rol;
import jakarta.validation.constraints.NotBlank;

public record RegistroRequest(
        @NotBlank String nombre,
        String empresa,
        @NotBlank String email,
        @NotBlank String password,
        String telefono,
        Rol rol) {
}
