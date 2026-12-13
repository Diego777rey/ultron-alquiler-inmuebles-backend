package com.dev.ultron.controller.inmuebles;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.dev.ultron.dto.inmuebles.input.InmuebleInput;
import com.dev.ultron.dto.inmuebles.output.InmuebleOutput;
import com.dev.ultron.generic.PageResponse;
import com.dev.ultron.service.inmuebles.InmuebleService;

@Controller
public class InmuebleGraphQLController {

    private final InmuebleService inmuebleService;

    public InmuebleGraphQLController(InmuebleService inmuebleService) {
        this.inmuebleService = inmuebleService;
    }

    @QueryMapping
    public List<InmuebleOutput> listarInmuebles() {
        return inmuebleService.listar();
    }

    @QueryMapping
    public PageResponse<InmuebleOutput> listarInmueblesPaginado(@Argument int page, @Argument int size,
                                                               @Argument String filter) {
        return inmuebleService.listarPaginado(page, size, filter);
    }

    @QueryMapping
    public InmuebleOutput buscarInmueblePorId(@Argument Long id) {
        return inmuebleService.buscarPorId(id);
    }

    @MutationMapping
    public InmuebleOutput registrarInmueble(@Argument InmuebleInput input) {
        return inmuebleService.registrar(input);
    }

    @MutationMapping
    public InmuebleOutput actualizarInmueble(@Argument Long id, @Argument InmuebleInput input) {
        return inmuebleService.actualizar(id, input);
    }

    @MutationMapping
    public Boolean eliminarInmueble(@Argument Long id) {
        return inmuebleService.eliminar(id);
    }
}
