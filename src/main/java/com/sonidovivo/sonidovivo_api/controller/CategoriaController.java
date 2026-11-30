package com.sonidovivo.sonidovivo_api.controller;

import com.sonidovivo.sonidovivo_api.model.Categoria;
import com.sonidovivo.sonidovivo_api.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("api/v1/categorias")
@Tag(name = "Categorías", description = "Operaciones relacionadas con la gestión de categorías")
public class CategoriaController {

    @Autowired
    private CategoriaService service;

    @Operation(summary = "Obtiene todas las categorías", description = "Retorna la lista completa de categorías registradas en el sistema")
    @GetMapping
    public ResponseEntity<List<Categoria>> listar(){
        List<Categoria> categorias = service.getCategorias();

        if(categorias.isEmpty())
            return ResponseEntity.noContent().build(); // 204
        else
            return ResponseEntity.ok(categorias); // 200
    }

    @Operation(summary = "Obtiene una categoría por su identificador", description = "Retorna la información de una categoría específica según su ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Categoria>> buscarPorId(@PathVariable Long id){
        Optional<Categoria> categoriaOpt = service.getCategoria(id);

        if(categoriaOpt.isPresent()) {
            EntityModel<Categoria> model = EntityModel.of(categoriaOpt.get());

            model.add(
                    linkTo(
                            methodOn(CategoriaController.class)
                                    .buscarPorId(id)
                    ).withSelfRel()
            );

            model.add(
                    Link.of(
                            "http://localhost:8080/api/v1/categorias",
                            "todas-las-categorias"
                    )
            );

            return ResponseEntity.ok(model); // 200
        } else {
            return ResponseEntity.notFound().build(); // 404
        }
    }

    @Operation(summary = "Registra una nueva categoría", description = "Permite crear una nueva categoría en el sistema")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<Categoria> agregarCategoria(@Valid @RequestBody Categoria categoria){
        Categoria nuevaCategoria = service.saveCategoria(categoria);

        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(nuevaCategoria);
    }

    @Operation(summary = "Actualiza una categoría existente", description = "Modifica la información de una categoría previamente registrada")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<Categoria> editarCategoria(@Valid @RequestBody Categoria categoria, @PathVariable Long id){
        Optional<Categoria> existe = service.getCategoria(id);

        if(existe.isEmpty())
            return ResponseEntity.notFound().build(); // 404

        categoria.setId(id);

        Categoria actualizado = service.saveCategoria(categoria);
        return ResponseEntity.ok(actualizado); // 200
    }

    @Operation(summary = "Elimina una categoría", description = "Elimina una categoría del sistema utilizando su identificador")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id){
        try {
            service.deleteCategoria(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (Exception e){
            return ResponseEntity.notFound().build(); // 404
        }
    }
}