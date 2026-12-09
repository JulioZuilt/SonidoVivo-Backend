package com.sonidovivo.sonidovivo_api.config;

import com.sonidovivo.sonidovivo_api.model.Usuario;
import com.sonidovivo.sonidovivo_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AdminUserInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminUserInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.user.email:admin@sonidovivo.cl}") String adminEmail,
            @Value("${admin.user.password:admin@123}") String adminPassword
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        String correo = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.findByCorreoIgnoreCase(correo).isPresent()) {
            return;
        }

        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setApellido("Sonido Vivo");
        admin.setCorreo(correo);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRol("ADMIN");
        admin.setActivo(true);
        usuarioRepository.save(admin);
    }
}
