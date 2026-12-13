package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.MascotaModelAssembler;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestion de informacion de las mascotas")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private MascotaModelAssembler assembler;

    @Operation(summary = "Registrar mascota", description = "Registra una mascota asociada a su propietario.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mascota registrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Propietario no encontrado", content = @Content)
    })
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @Parameter(description = "ID del propietario", example = "1") @PathVariable Long propietarioId,
            @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        EntityModel<Mascota> model = assembler.toModel(nuevaMascota);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @Operation(summary = "Obtener mascota por ID", description = "Retorna la mascota con enlaces a sus citas y expediente medico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@Parameter(description = "ID de la mascota", example = "1") @PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
            @Parameter(description = "ID de la mascota", example = "1") @PathVariable Long id,
            @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(assembler.toModel(mascotaActualizada));
    }

    @Operation(summary = "Eliminar mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mascota eliminada"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(@Parameter(description = "ID de la mascota", example = "1") @PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar mascotas de un propietario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(
            @Parameter(description = "ID del propietario", example = "1") @PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(assembler.toCollectionModel(mascotas)
                .add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel()));
    }
}
