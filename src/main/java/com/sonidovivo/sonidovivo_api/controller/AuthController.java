package com.sonidovivo.sonidovivo_api.controller;

import com.sonidovivo.sonidovivo_api.model.Usuario;
import com.sonidovivo.sonidovivo_api.repository.UsuarioRepository;
import com.sonidovivo.sonidovivo_api.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Operaciones relacionadas con el registro e inicio de sesión de usuarios")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Operation(summary = "Registra un nuevo usuario", description = "Crea una cuenta con rol USER y devuelve un token JWT")
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegistroRequest request) {
        String correo = request.correo().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.findByCorreoIgnoreCase(correo).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "El correo ya está registrado"));
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(request.telefono());
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol("USER");
        usuario.setActivo(true);

        Usuario guardado = usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuestaAutenticacion(guardado));
    }

    @Operation(summary = "Inicia sesión", description = "Valida las credenciales y retorna un token JWT con el rol del usuario")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        String correo = request.correo().trim().toLowerCase(Locale.ROOT);
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreoIgnoreCase(correo);

        if (usuarioOpt.isEmpty()) {
            return respuestaCredencialesInvalidas();
        }

        Usuario usuario = usuarioOpt.get();
        String rol = usuario.getRol() == null ? "" : usuario.getRol().toUpperCase(Locale.ROOT);
        if ((usuario.getActivo() != null && !usuario.getActivo())
                || !Set.of("USER", "ADMIN").contains(rol)
                || usuario.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            return respuestaCredencialesInvalidas();
        }

        return ResponseEntity.ok(respuestaAutenticacion(usuario));
    }

    @Operation(summary = "Obtiene el perfil autenticado", description = "Devuelve los datos básicos del usuario asociado al token")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        return usuarioRepository.findByCorreoIgnoreCase(authentication.getName())
                .<ResponseEntity<?>>map(usuario -> ResponseEntity.ok(new PerfilResponse(
                        usuario.getId(),
                        usuario.getNombre(),
                        usuario.getApellido(),
                        usuario.getCorreo(),
                        usuario.getTelefono(),
                        usuario.getFechaNacimiento(),
                        usuario.getRol()
                )))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private AuthResponse respuestaAutenticacion(Usuario usuario) {
        String rol = usuario.getRol().toUpperCase(Locale.ROOT);
        return new AuthResponse(
                jwtService.generarToken(usuario.getCorreo(), rol),
                usuario.getCorreo(),
                rol
        );
    }

    private ResponseEntity<Map<String, String>> respuestaCredencialesInvalidas() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Credenciales inválidas"));
    }

    public record RegistroRequest(
            @NotBlank @Size(min = 2, max = 50) String nombre,
            @NotBlank @Size(min = 2, max = 50) String apellido,
            @NotBlank @Email @Size(max = 255) String correo,
            @Size(max = 20) String telefono,
            @NotNull @Past LocalDate fechaNacimiento,
            @NotBlank @Size(min = 8, max = 12) String password
    ) {}

    public record LoginRequest(
            @NotBlank @Email @Size(max = 255) String correo,
            @NotBlank String password
    ) {}

    public record AuthResponse(String token, String correo, String rol) {}

    public record PerfilResponse(
            Long id,
            String nombre,
            String apellido,
            String correo,
            String telefono,
            LocalDate fechaNacimiento,
            String rol
    ) {}
}
