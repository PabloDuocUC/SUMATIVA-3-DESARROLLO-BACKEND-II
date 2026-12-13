package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.entity.Recompensa;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RecompensaModelAssembler implements RepresentationModelAssembler<Recompensa, EntityModel<Recompensa>> {

    @Override
    public EntityModel<Recompensa> toModel(Recompensa recompensa) {
        EntityModel<Recompensa> model = EntityModel.of(recompensa,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId())).withSelfRel(),
                linkTo(methodOn(RecompensaController.class).eliminarRecompensa(recompensa.getId())).withRel("eliminar"));

        if (recompensa.getUsuario() != null) {
            model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(recompensa.getUsuario().getId())).withRel("recompensas-usuario"));
        }
        return model;
    }
}
