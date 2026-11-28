package com.eventospro.usuarios.mapper;

import com.eventospro.usuarios.domain.Usuario;
import com.eventospro.usuarios.dto.UsuarioDTO;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioDTO toDTO(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmpresa(),
                usuario.getEmail(),
                usuario.getRol(),
                usuario.getTelefono(),
                usuario.isActivo());
    }
}
