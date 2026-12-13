package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.entity.Cita;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CitaModelAssembler implements RepresentationModelAssembler<Cita, EntityModel<Cita>> {

    @Override
    public EntityModel<Cita> toModel(Cita cita) {
        EntityModel<Cita> model = EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarCitas()).withRel("citas"),
                linkTo(methodOn(CitaController.class).actualizarEstadoCita(cita.getId(), null)).withRel("actualizar-estado"),
                linkTo(methodOn(CitaController.class).cancelarCita(cita.getId())).withRel("cancelar"));

        // enlaces a la mascota de la cita y a su expediente
        if (cita.getMascota() != null) {
            Long mascotaId = cita.getMascota().getId();
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withRel("expedientes"));
        }
        if (cita.getVeterinario() != null) {
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(cita.getVeterinario().getId())).withRel("citas-veterinario"));
        }
        return model;
    }
}
