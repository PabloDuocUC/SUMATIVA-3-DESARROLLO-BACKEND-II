package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.VentaModelAssembler;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro de ventas y sus productos")
public class VentaController {

    private static final String EJEMPLO_VENTA = """
            {
              "id": 1,
              "fecha": "2026-12-13T16:00:00",
              "total": 30980.00,
              "usuario": { "id": 1, "nombre": "Matias", "apellido": "Soto", "rol": "CLIENTE" },
              "productos": [
                { "id": 1, "nombre": "Alimento Premium Perro 3kg", "precio": 18990.00, "stock": 25, "categoria": "Alimentos" },
                { "id": 2, "nombre": "Antiparasitario Pipeta", "precio": 11990.00, "stock": 40, "categoria": "Farmacia" }
              ],
              "_links": {
                "self": { "href": "http://localhost:8080/api/ventas/1" },
                "ventas": { "href": "http://localhost:8080/api/ventas" },
                "ventas-usuario": { "href": "http://localhost:8080/api/ventas/usuario/1" },
                "productos": [
                  { "href": "http://localhost:8080/api/productos/1" },
                  { "href": "http://localhost:8080/api/productos/2" }
                ]
              }
            }""";

    @Autowired
    private VentaService ventaService;

    @Autowired
    private VentaModelAssembler assembler;

    @Operation(summary = "Registrar venta", description = "Registra una venta para un usuario con la lista de IDs de productos y calcula el total.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venta registrada",
                    content = @Content(mediaType = "application/hal+json", examples = @ExampleObject(value = EJEMPLO_VENTA))),
            @ApiResponse(responseCode = "400", description = "Producto inexistente o sin stock", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "ID del usuario comprador", example = "1") @RequestParam Long usuarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "IDs de los productos vendidos",
                    content = @Content(examples = @ExampleObject(value = "[1, 2]")))
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        EntityModel<Venta> model = assembler.toModel(nuevaVenta);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @Operation(summary = "Obtener venta por ID", description = "Retorna la venta con enlaces al detalle de cada producto y a las ventas del usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada",
                    content = @Content(mediaType = "application/hal+json", examples = @ExampleObject(value = EJEMPLO_VENTA))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@Parameter(description = "ID de la venta", example = "1") @PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar ventas de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(
            @Parameter(description = "ID del usuario", example = "1") @PathVariable Long usuarioId) {
        List<Venta> ventas = ventaService.listarVentasPorUsuario(usuarioId);
        return ResponseEntity.ok(assembler.toCollectionModel(ventas)
                .add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Listar ventas", description = "Retorna todas las ventas registradas con sus enlaces.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        List<Venta> ventas = ventaService.listarTodasLasVentas();
        return ResponseEntity.ok(assembler.toCollectionModel(ventas)
                .add(linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel()));
    }
}
