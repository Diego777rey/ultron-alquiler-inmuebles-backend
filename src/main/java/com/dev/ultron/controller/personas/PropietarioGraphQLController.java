package com.dev.ultron.controller.personas;

import com.dev.ultron.dto.personas.input.PropietarioInput;
import com.dev.ultron.dto.personas.output.PropietarioOutput;
import com.dev.ultron.service.personas.PropietarioService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class PropietarioGraphQLController {

    private final PropietarioService propietarioService;

    public PropietarioGraphQLController(PropietarioService propietarioService) {
        this.propietarioService = propietarioService;
    }

    @QueryMapping
    public List<PropietarioOutput> listarPropietarios() {
        return propietarioService.listarTodosPropietarios();
    }

    @QueryMapping
    public com.dev.ultron.generic.PageResponse<PropietarioOutput> listarPropietariosPaginado(
            @Argument int page, @Argument int size, @Argument String filter) {
        return propietarioService.listarPropietariosPaginado(page, size, filter);
    }

    @QueryMapping
    public PropietarioOutput buscarPropietarioPorId(@Argument Long id) {
        return propietarioService.buscarPropietarioPorId(id);
    }

    @QueryMapping
    public PropietarioOutput buscarPropietarioPorDocumento(@Argument String documento) {
        return propietarioService.buscarPropietarioPorDocumento(documento);
    }

    @MutationMapping
    public PropietarioOutput registrarPropietario(@Argument PropietarioInput input) {
        return propietarioService.registrarPropietario(input);
    }

    @MutationMapping
    public PropietarioOutput actualizarPropietario(@Argument Long id, @Argument PropietarioInput input) {
        return propietarioService.actualizarPropietario(id, input);
    }

    @MutationMapping
    public Boolean eliminarPropietario(@Argument Long id) {
        return propietarioService.eliminarPropietario(id);
    }
}
