package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.CitaModelAssembler;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Agendamiento y seguimiento de citas medicas")
public class CitaController {

    private static final String EJEMPLO_CITA = """
            {
              "id": 1,
              "fechaHora": "2026-12-20T10:30:00",
              "estado": "Agendada",
              "motivo": "Control anual y vacunas",
              "mascota": { "id": 1, "nombre": "Rocky", "especie": "Perro", "raza": "Labrador" },
              "veterinario": { "id": 2, "nombre": "Camila", "apellido": "Rojas", "rol": "VETERINARIO" },
              "_links": {
                "self": { "href": "http://localhost:8080/api/citas/1" },
                "citas": { "href": "http://localhost:8080/api/citas" },
                "actualizar-estado": { "href": "http://localhost:8080/api/citas/1/estado?estado={estado}", "templated": true },
                "cancelar": { "href": "http://localhost:8080/api/citas/1" },
                "mascota": { "href": "http://localhost:8080/api/mascotas/1" },
                "expedientes": { "href": "http://localhost:8080/api/expedientes/mascota/1" },
                "citas-veterinario": { "href": "http://localhost:8080/api/citas/veterinario/2" }
              }
            }""";

    @Autowired
    private CitaService citaService;

    @Autowired
    private CitaModelAssembler assembler;

    @Operation(summary = "Listar citas", description = "Retorna todas las citas registradas con sus enlaces de navegacion.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitas() {
        CollectionModel<EntityModel<Cita>> citas = assembler.toCollectionModel(citaService.listarTodasLasCitas())
                .add(linkTo(methodOn(CitaController.class).listarCitas()).withSelfRel());
        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Agendar cita", description = "Crea una cita en estado Agendada para una mascota y un veterinario.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita creada",
                    content = @Content(mediaType = "application/hal+json", examples = @ExampleObject(value = EJEMPLO_CITA))),
            @ApiResponse(responseCode = "400", description = "Fecha con formato invalido", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Mascota o veterinario no encontrado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @Parameter(description = "ID de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "ID del veterinario", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora ISO 8601", example = "2026-12-20T10:30:00") @RequestParam String fechaHora,
            @Parameter(description = "Motivo de la consulta", example = "Control anual y vacunas") @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        EntityModel<Cita> model = assembler.toModel(nuevaCita);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @Operation(summary = "Obtener cita por ID", description = "Retorna la cita con enlaces a su mascota, expedientes y acciones disponibles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada",
                    content = @Content(mediaType = "application/hal+json", examples = @ExampleObject(value = EJEMPLO_CITA))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(@Parameter(description = "ID de la cita", example = "1") @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar estado de una cita", description = "Cambia el estado de la cita (Agendada, Completada, Cancelada).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @Parameter(description = "ID de la cita", example = "1") @PathVariable Long id,
            @Parameter(description = "Nuevo estado", example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(assembler.toModel(citaActualizada));
    }

    @Operation(summary = "Cancelar cita", description = "Elimina la cita indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita eliminada"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(@Parameter(description = "ID de la cita", example = "1") @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar citas de una mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(
            @Parameter(description = "ID de la mascota", example = "1") @PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(assembler.toCollectionModel(citas)
                .add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel()));
    }

    @Operation(summary = "Listar citas de un veterinario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(
            @Parameter(description = "ID del veterinario", example = "2") @PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(assembler.toCollectionModel(citas)
                .add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel()));
    }

    @Operation(summary = "Listar citas entre fechas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "400", description = "Fecha con formato invalido", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/entre-fechas")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(description = "Inicio ISO 8601", example = "2026-12-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fin ISO 8601", example = "2026-12-31T23:59:59") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(assembler.toCollectionModel(citas)
                .add(linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel()));
    }
}
