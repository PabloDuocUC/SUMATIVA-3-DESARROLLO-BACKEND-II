package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ExpedienteMedicoModelAssembler;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes medicos", description = "Diagnosticos, tratamientos y observaciones de cada mascota")
public class ExpedienteMedicoController {

    private static final String EJEMPLO_EXPEDIENTE = """
            {
              "id": 1,
              "fecha": "2026-12-10T11:15:00",
              "descripcion": "Consulta por perdida de apetito",
              "diagnostico": "Gastritis leve",
              "tratamiento": "Dieta blanda por 5 dias y omeprazol",
              "mascota": { "id": 1, "nombre": "Rocky", "especie": "Perro", "raza": "Labrador" },
              "veterinario": { "id": 2, "nombre": "Camila", "apellido": "Rojas", "rol": "VETERINARIO" },
              "_links": {
                "self": { "href": "http://localhost:8080/api/expedientes/1" },
                "expedientes": { "href": "http://localhost:8080/api/expedientes" },
                "mascota": { "href": "http://localhost:8080/api/mascotas/1" },
                "citas-mascota": { "href": "http://localhost:8080/api/citas/mascota/1" }
              }
            }""";

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Autowired
    private ExpedienteMedicoModelAssembler assembler;

    @Operation(summary = "Listar expedientes", description = "Retorna todos los registros medicos con sus enlaces.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarExpedientes() {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarTodosLosRegistros();
        return ResponseEntity.ok(assembler.toCollectionModel(registros)
                .add(linkTo(methodOn(ExpedienteMedicoController.class).listarExpedientes()).withSelfRel()));
    }

    @Operation(summary = "Agregar registro medico", description = "Crea un registro en el expediente de la mascota con la fecha actual.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Registro creado",
                    content = @Content(mediaType = "application/hal+json", examples = @ExampleObject(value = EJEMPLO_EXPEDIENTE))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Mascota o veterinario no encontrado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "ID de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "ID del veterinario", example = "2") @RequestParam Long veterinarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos clinicos del registro",
                    content = @Content(examples = @ExampleObject(value = """
                            { "descripcion": "Consulta por perdida de apetito", "diagnostico": "Gastritis leve", "tratamiento": "Dieta blanda por 5 dias y omeprazol" }""")))
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        EntityModel<ExpedienteMedico> model = assembler.toModel(nuevoRegistro);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @Operation(summary = "Obtener registro medico por ID", description = "Retorna el registro con enlaces a la mascota y a sus citas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado",
                    content = @Content(mediaType = "application/hal+json", examples = @ExampleObject(value = EJEMPLO_EXPEDIENTE))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(
            @Parameter(description = "ID del registro", example = "1") @PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar expediente de una mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(
            @Parameter(description = "ID de la mascota", example = "1") @PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return ResponseEntity.ok(assembler.toCollectionModel(registros)
                .add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel()));
    }

    @Operation(summary = "Eliminar registro medico")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro eliminado"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegistro(@Parameter(description = "ID del registro", example = "1") @PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
