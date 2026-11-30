package com.sonidovivo.sonidovivo_api.controller;

import com.sonidovivo.sonidovivo_api.model.Producto;
import com.sonidovivo.sonidovivo_api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("api/v1/productos")
@Tag(name = "Productos", description = "Operaciones relacionadas con la gestión de productos")
public class ProductoController {

    @Autowired
    private ProductoService service;

    @Operation(summary = "Obtiene todos los productos", description = "Retorna la lista completa de productos registrados en el sistema")
    @GetMapping
    public ResponseEntity<List<Producto>> listar(){
        List<Producto> productos = service.getProductos();

        if(productos.isEmpty())
            return ResponseEntity.noContent().build(); // 204
        else
            return ResponseEntity.ok(productos); // 200
    }

    @Operation(summary = "Realiza una compra", description = "Valida y descuenta del stock los productos comprados")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/compra")
    public ResponseEntity<Void> comprar(@Valid @RequestBody CompraRequest request) {
        Map<Long, Long> cantidades = request.items().stream()
                .collect(Collectors.toMap(
                        ItemCompra::productoId,
                        item -> item.cantidad().longValue(),
                        Long::sum,
                        HashMap::new
                ));
        service.descontarStock(cantidades);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtiene un producto por su identificador", description = "Retorna la información de un producto específico según su ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> buscarPorId(@PathVariable Long id){
        Optional<Producto> productoOpt = service.getProducto(id);

        if(productoOpt.isPresent()) {
            Producto producto = productoOpt.get();
            EntityModel<Producto> model = EntityModel.of(producto);

            model.add(
                    linkTo(
                            methodOn(ProductoController.class)
                                    .buscarPorId(id)
                    ).withSelfRel()
            );

            if (producto.getCategoriaId() != null) {
                model.add(
                        linkTo(
                                methodOn(CategoriaController.class)
                                        .buscarPorId(producto.getCategoriaId())
                        ).withRel("categoria")
                );
            }

            if (producto.getMarcaId() != null) {
                model.add(
                        linkTo(
                                methodOn(MarcaController.class)
                                        .buscarPorId(producto.getMarcaId())
                        ).withRel("marca")
                );
            }

            model.add(
                    Link.of(
                            "http://localhost:8080/api/v1/productos",
                            "todos-los-productos"
                    )
            );

            return ResponseEntity.ok(model); // 200
        } else {
            return ResponseEntity.notFound().build(); // 404
        }
    }

    @Operation(summary = "Registra un nuevo producto", description = "Permite crear un nuevo producto en el sistema")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<Producto> agregarProducto(@Valid @RequestBody Producto producto){
        Producto nuevoProducto = service.saveProducto(producto);

        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(nuevoProducto);
    }

    @Operation(summary = "Actualiza un producto existente", description = "Modifica la información de un producto previamente registrado")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<Producto> editarProducto(@Valid @RequestBody Producto producto, @PathVariable Long id){
        Optional<Producto> existe = service.getProducto(id);

        if(existe.isEmpty())
            return ResponseEntity.notFound().build(); // 404

        producto.setId(id);

        Producto actualizado = service.saveProducto(producto);
        return ResponseEntity.ok(actualizado); // 200
    }

    @Operation(summary = "Elimina un producto", description = "Elimina un producto del sistema utilizando su identificador")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id){
        try {
            service.deleteProducto(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (Exception e){
            return ResponseEntity.notFound().build(); // 404
        }
    }

    public record CompraRequest(@NotEmpty List<@Valid ItemCompra> items) {}

    public record ItemCompra(
            @NotNull @Positive Long productoId,
            @NotNull @Positive Integer cantidad
    ) {}
}