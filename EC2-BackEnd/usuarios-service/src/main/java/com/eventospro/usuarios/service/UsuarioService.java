package com.eventospro.usuarios.service;

import com.eventospro.usuarios.domain.Rol;
import com.eventospro.usuarios.domain.Usuario;
import com.eventospro.usuarios.dto.RegistroRequest;
import com.eventospro.usuarios.dto.UsuarioDTO;
import com.eventospro.usuarios.dto.UsuarioUpdateRequest;
import com.eventospro.usuarios.exception.ApiException;
import com.eventospro.usuarios.mapper.UsuarioMapper;
import com.eventospro.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscar(String id) {
        return usuarioRepository.findById(id)
                .map(UsuarioMapper::toDTO)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND.value(), "Usuario no encontrado"));
    }

    public UsuarioDTO crear(RegistroRequest request) {
        if (request == null || esBlanco(request.nombre()) || esBlanco(request.email()) || esBlanco(request.password())) {
            throw new ApiException(HttpStatus.BAD_REQUEST.value(), "Datos inválidos");
        }

        String email = normalizar(request.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT.value(), "El email ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setId(UUID.randomUUID().toString());
        usuario.setNombre(request.nombre().trim());
        usuario.setEmpresa(vacioANull(request.empresa()));
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(request.rol() == null ? Rol.CLIENTE : request.rol());
        usuario.setTelefono(vacioANull(request.telefono()));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);

        return UsuarioMapper.toDTO(usuario);
    }

    public UsuarioDTO actualizar(String id, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND.value(), "Usuario no encontrado"));
        if (request == null) {
            return UsuarioMapper.toDTO(usuario);
        }

        if (!esBlanco(request.nombre())) {
            usuario.setNombre(request.nombre().trim());
        }
        if (request.empresa() != null) {
            usuario.setEmpresa(vacioANull(request.empresa()));
        }
        if (!esBlanco(request.email())) {
            String nuevoEmail = normalizar(request.email());
            if (!nuevoEmail.equals(usuario.getEmail()) && usuarioRepository.existsByEmail(nuevoEmail)) {
                throw new ApiException(HttpStatus.CONFLICT.value(), "El email ya está registrado");
            }
            usuario.setEmail(nuevoEmail);
        }
        if (!esBlanco(request.password())) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        if (request.telefono() != null) {
            usuario.setTelefono(vacioANull(request.telefono()));
        }
        if (request.rol() != null) {
            usuario.setRol(request.rol());
        }
        if (request.activo() != null) {
            usuario.setActivo(request.activo());
        }

        usuarioRepository.save(usuario);
        return UsuarioMapper.toDTO(usuario);
    }

    public void eliminar(String id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND.value(), "Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    private static String normalizar(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean esBlanco(String valor) {
        return valor == null || valor.isBlank();
    }

    private static String vacioANull(String valor) {
        return esBlanco(valor) ? null : valor.trim();
    }
}
