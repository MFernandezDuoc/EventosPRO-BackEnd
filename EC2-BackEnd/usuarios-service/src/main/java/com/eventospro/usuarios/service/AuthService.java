package com.eventospro.usuarios.service;

import com.eventospro.usuarios.domain.RefreshToken;
import com.eventospro.usuarios.domain.Rol;
import com.eventospro.usuarios.domain.Usuario;
import com.eventospro.usuarios.dto.AuthResponse;
import com.eventospro.usuarios.dto.LoginRequest;
import com.eventospro.usuarios.dto.RefreshRequest;
import com.eventospro.usuarios.dto.RegistroRequest;
import com.eventospro.usuarios.dto.UsuarioDTO;
import com.eventospro.usuarios.exception.ApiException;
import com.eventospro.usuarios.mapper.UsuarioMapper;
import com.eventospro.usuarios.repository.RefreshTokenRepository;
import com.eventospro.usuarios.repository.UsuarioRepository;
import com.eventospro.usuarios.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long refreshDays;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UsuarioRepository usuarioRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       @Value("${jwt.refresh-days}") long refreshDays) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshDays = refreshDays;
    }

    public AuthResponse login(LoginRequest request) {
        String email = request == null ? null : normalizar(request.email());
        String password = request == null ? null : request.password();
        if (esBlanco(email) || esBlanco(password)) {
            throw noAutorizado();
        }

        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(AuthService::noAutorizado);
        if (!usuario.isActivo() || !passwordEncoder.matches(password, usuario.getPassword())) {
            throw noAutorizado();
        }
        return construirRespuesta(usuario);
    }

    public AuthResponse register(RegistroRequest request) {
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
        usuario.setRol(Rol.CLIENTE);
        usuario.setTelefono(vacioANull(request.telefono()));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);

        return construirRespuesta(usuario);
    }

    public AuthResponse refresh(RefreshRequest request) {
        String token = request == null ? null : request.refreshToken();
        if (esBlanco(token)) {
            throw noAutorizado();
        }

        RefreshToken guardado = refreshTokenRepository.findByToken(token.trim())
                .orElseThrow(AuthService::noAutorizado);
        if (guardado.isRevocado() || guardado.getExpiraEn().isBefore(Instant.now())) {
            throw noAutorizado();
        }

        Usuario usuario = usuarioRepository.findByEmail(guardado.getEmail())
                .orElseThrow(AuthService::noAutorizado);
        if (!usuario.isActivo()) {
            throw noAutorizado();
        }

        guardado.setRevocado(true);
        refreshTokenRepository.save(guardado);
        return construirRespuesta(usuario);
    }

    public UsuarioDTO me(String email) {
        Usuario usuario = usuarioRepository.findByEmail(normalizar(email))
                .orElseThrow(AuthService::noAutorizado);
        return UsuarioMapper.toDTO(usuario);
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        String accessToken = jwtService.generateAccessToken(usuario);
        String refreshToken = generarRefreshToken(usuario.getEmail());
        return AuthResponse.of(accessToken, refreshToken, jwtService.getExpirationMs(), UsuarioMapper.toDTO(usuario));
    }

    private String generarRefreshToken(String email) {
        String token;
        do {
            byte[] bytes = new byte[32];
            secureRandom.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } while (refreshTokenRepository.existsByToken(token));

        RefreshToken entidad = new RefreshToken(
                token,
                email,
                Instant.now().plus(refreshDays, ChronoUnit.DAYS));
        refreshTokenRepository.save(entidad);
        return token;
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

    private static ApiException noAutorizado() {
        return new ApiException(HttpStatus.UNAUTHORIZED.value(), "No autorizado");
    }
}
