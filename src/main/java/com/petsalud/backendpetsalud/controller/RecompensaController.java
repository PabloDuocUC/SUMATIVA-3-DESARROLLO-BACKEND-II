package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.RecompensaModelAssembler;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Gestion de puntos acumulados y canjeados")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private RecompensaModelAssembler assembler;

    @Operation(summary = "Agregar recompensa", description = "Registra puntos para un usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recompensa registrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "ID del usuario", example = "1") @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        EntityModel<Recompensa> model = assembler.toModel(nuevaRecompensa);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @Operation(summary = "Obtener recompensa por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@Parameter(description = "ID de la recompensa", example = "1") @PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar recompensas de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(
            @Parameter(description = "ID del usuario", example = "1") @PathVariable Long usuarioId) {
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);
        return ResponseEntity.ok(assembler.toCollectionModel(recompensas)
                .add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Eliminar recompensa")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(@Parameter(description = "ID de la recompensa", example = "1") @PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
