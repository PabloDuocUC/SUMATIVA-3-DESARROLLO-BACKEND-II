package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ExpedienteMedicoModelAssembler implements RepresentationModelAssembler<ExpedienteMedico, EntityModel<ExpedienteMedico>> {

    @Override
    public EntityModel<ExpedienteMedico> toModel(ExpedienteMedico expediente) {
        EntityModel<ExpedienteMedico> model = EntityModel.of(expediente,
                linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(expediente.getId())).withSelfRel(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarExpedientes()).withRel("expedientes"));

        // desde el expediente se llega a la mascota y a sus citas
        if (expediente.getMascota() != null) {
            Long mascotaId = expediente.getMascota().getId();
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withRel("citas-mascota"));
        }
        return model;
    }
}
