package com.sonidovivo.sonidovivo_api.controller;

import com.sonidovivo.sonidovivo_api.model.Marca;
import com.sonidovivo.sonidovivo_api.service.MarcaService;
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
@RequestMapping("api/v1/marcas")
@Tag(name = "Marcas", description = "Operaciones relacionadas con la gestión de marcas")
public class MarcaController {

    @Autowired
    private MarcaService service;

    @Operation(summary = "Obtiene todas las marcas", description = "Retorna la lista completa de marcas registradas en el sistema")
    @GetMapping
    public ResponseEntity<List<Marca>> listar(){
        List<Marca> marcas = service.getMarcas();

        if(marcas.isEmpty())
            return ResponseEntity.noContent().build(); // 204
        else
            return ResponseEntity.ok(marcas); // 200
    }

    @Operation(summary = "Obtiene una marca por su identificador", description = "Retorna la información de una marca específica según su ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Marca>> buscarPorId(@PathVariable Long id){
        Optional<Marca> marcaOpt = service.getMarca(id);

        if(marcaOpt.isPresent()) {
            EntityModel<Marca> model = EntityModel.of(marcaOpt.get());

            model.add(
                    linkTo(
                            methodOn(MarcaController.class)
                                    .buscarPorId(id)
                    ).withSelfRel()
            );

            model.add(
                    Link.of(
                            "http://localhost:8080/api/v1/marcas",
                            "todas-las-marcas"
                    )
            );

            return ResponseEntity.ok(model); // 200
        } else {
            return ResponseEntity.notFound().build(); // 404
        }
    }

    @Operation(summary = "Registra una nueva marca", description = "Permite crear una nueva marca en el sistema")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<Marca> agregarMarca(@Valid @RequestBody Marca marca){
        Marca nuevaMarca = service.saveMarca(marca);

        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(nuevaMarca);
    }

    @Operation(summary = "Actualiza una marca existente", description = "Modifica la información de una marca previamente registrada")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<Marca> editarMarca(@Valid @RequestBody Marca marca, @PathVariable Long id){
        Optional<Marca> existe = service.getMarca(id);

        if(existe.isEmpty())
            return ResponseEntity.notFound().build(); // 404

        marca.setId(id);

        Marca actualizado = service.saveMarca(marca);
        return ResponseEntity.ok(actualizado); // 200
    }

    @Operation(summary = "Elimina una marca", description = "Elimina una marca del sistema utilizando su identificador")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMarca(@PathVariable Long id){
        try {
            service.deleteMarca(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (Exception e){
            return ResponseEntity.notFound().build(); // 404
        }
    }
}