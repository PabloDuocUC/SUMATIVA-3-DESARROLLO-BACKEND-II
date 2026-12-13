package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.entity.Venta;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class VentaModelAssembler implements RepresentationModelAssembler<Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta venta) {
        EntityModel<Venta> model = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));

        if (venta.getUsuario() != null) {
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(venta.getUsuario().getId())).withRel("ventas-usuario"));
        }
        // un enlace por cada producto vendido
        if (venta.getProductos() != null) {
            venta.getProductos().forEach(p ->
                    model.add(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(p.getId())).withRel("productos")));
        }
        return model;
    }
}
