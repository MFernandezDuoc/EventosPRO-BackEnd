package com.eventospro.usuarios.config;

import com.eventospro.usuarios.domain.Rol;
import com.eventospro.usuarios.domain.Usuario;
import com.eventospro.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        guardar("USR-ADMIN", "Administrador", "EventosPro",
                "admin@eventospro.cl", "Admin123!", Rol.ADMIN, null, true);
        guardar("USR-CLIENTE", "Cliente Demo", "Demo",
                "cliente@demo.cl", "Cliente123!", Rol.CLIENTE, null, true);
        guardar("USR-PROVEEDOR", "Proveedor", "EventosPro",
                "proveedor@eventospro.cl", "Proveedor123!", Rol.PROVEEDOR, null, true);
    }

    private void guardar(String id, String nombre, String empresa, String email,
                         String password, Rol rol, String telefono, boolean activo) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombre(nombre);
        usuario.setEmpresa(empresa);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuario.setTelefono(telefono);
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);
    }
}
