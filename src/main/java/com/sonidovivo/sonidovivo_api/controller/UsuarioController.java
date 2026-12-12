package com.sonidovivo.sonidovivo_api.controller;

import com.sonidovivo.sonidovivo_api.model.Usuario;
import com.sonidovivo.sonidovivo_api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("api/v1/usuarios")
@Tag(name = "Usuarios", description = "Operaciones relacionadas con la gestión de usuarios")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Operation(summary = "Obtiene todos los usuarios", description = "Retorna la lista completa de usuarios registrados en el sistema")
    @GetMapping
    public ResponseEntity<List<Usuario>> listar(){
        List<Usuario> usuarios = service.getUsuarios();

        if(usuarios.isEmpty())
            return ResponseEntity.noContent().build(); // 204
        else
            return ResponseEntity.ok(usuarios); // 200
    }

    @Operation(summary = "Obtiene un usuario por su identificador", description = "Retorna la información de un usuario específico según su ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> buscarPorId(@PathVariable Long id){
        Optional<Usuario> usuarioOpt = service.getUsuario(id);

        if(usuarioOpt.isPresent()) {
            EntityModel<Usuario> model = EntityModel.of(usuarioOpt.get());

            model.add(
                    linkTo(
                            methodOn(UsuarioController.class)
                                    .buscarPorId(id)
                    ).withSelfRel()
            );

            model.add(
                    Link.of(
                            "http://localhost:8080/api/v1/usuarios",
                            "todos-los-usuarios"
                    )
            );

            return ResponseEntity.ok(model); // 200
        } else {
            return ResponseEntity.notFound().build(); // 404
        }
    }

    @Operation(summary = "Registra un nuevo usuario", description = "Permite crear un nuevo usuario en el sistema")
    @PostMapping
    public ResponseEntity<Usuario> agregarUsuario(@Valid @RequestBody Usuario usuario){
        usuario.setPasswordHash(passwordEncoder.encode(usuario.getPasswordHash()));
        Usuario nuevoUsuario = service.saveUsuario(usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(nuevoUsuario);
    }

    @Operation(summary = "Actualiza un usuario existente", description = "Modifica la información de un usuario previamente registrado")
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> editarUsuario(@Valid @RequestBody Usuario usuario, @PathVariable Long id){
        Optional<Usuario> existe = service.getUsuario(id);

        if(existe.isEmpty())
            return ResponseEntity.notFound().build(); // 404

        usuario.setId(id);
        if (usuario.getPasswordHash() == null || usuario.getPasswordHash().isBlank()) {
            usuario.setPasswordHash(existe.get().getPasswordHash());
        } else {
            usuario.setPasswordHash(passwordEncoder.encode(usuario.getPasswordHash()));
        }

        Usuario actualizado = service.saveUsuario(usuario);
        return ResponseEntity.ok(actualizado); // 200
    }

    @Operation(summary = "Elimina un usuario", description = "Elimina un usuario del sistema utilizando su identificador")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id){
        try {
            service.deleteUsuario(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (Exception e){
            return ResponseEntity.notFound().build(); // 404
        }
    }
}