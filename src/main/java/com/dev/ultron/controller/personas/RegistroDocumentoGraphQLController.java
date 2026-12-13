package com.dev.ultron.controller.personas;

import com.dev.ultron.dto.personas.output.RegistroDocumentoOutput;
import com.dev.ultron.service.personas.RegistroDocumentoService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class RegistroDocumentoGraphQLController {

    private final RegistroDocumentoService registroDocumentoService;

    public RegistroDocumentoGraphQLController(RegistroDocumentoService registroDocumentoService) {
        this.registroDocumentoService = registroDocumentoService;
    }

    @QueryMapping
    public RegistroDocumentoOutput buscarRegistroPorDocumento(@Argument String documento) {
        return registroDocumentoService.buscar(documento);
    }
}
