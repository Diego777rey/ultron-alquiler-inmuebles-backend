package com.dev.ultron.controller.inmuebles;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.dev.ultron.dto.inmuebles.output.CobroOutput;
import com.dev.ultron.dto.inmuebles.output.DeudaOutput;
import com.dev.ultron.service.inmuebles.CobroService;

@Controller
public class CobroGraphQLController {

    private final CobroService cobroService;

    public CobroGraphQLController(CobroService cobroService) {
        this.cobroService = cobroService;
    }

    @QueryMapping
    public List<DeudaOutput> deudasPendientesCliente(@Argument Long idCliente) {
        return cobroService.deudasPendientes(idCliente);
    }

    @MutationMapping
    public CobroOutput cobrarDeudas(@Argument Long idCliente, @Argument List<Long> idsDeuda, @Argument Long idCaja) {
        return cobroService.cobrar(idCliente, idsDeuda, idCaja);
    }
}
