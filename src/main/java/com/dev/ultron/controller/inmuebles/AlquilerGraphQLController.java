package com.dev.ultron.controller.inmuebles;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.dev.ultron.dto.inmuebles.input.AlquilerInput;
import com.dev.ultron.dto.inmuebles.output.AlquilerOutput;
import com.dev.ultron.dto.inmuebles.output.InquilinoOutput;
import com.dev.ultron.service.inmuebles.AlquilerService;

@Controller
public class AlquilerGraphQLController {

    private final AlquilerService alquilerService;

    public AlquilerGraphQLController(AlquilerService alquilerService) {
        this.alquilerService = alquilerService;
    }

    @QueryMapping
    public List<AlquilerOutput> listarAlquileresActivos() {
        return alquilerService.listarActivos();
    }

    @QueryMapping
    public List<AlquilerOutput> listarAlquileresPorInmueble(@Argument Long idInmueble) {
        return alquilerService.listarPorInmueble(idInmueble);
    }

    @QueryMapping
    public AlquilerOutput buscarAlquilerPorId(@Argument Long id) {
        return alquilerService.buscarPorId(id);
    }

    @QueryMapping
    public List<InquilinoOutput> listarInquilinos() {
        return alquilerService.listarInquilinos();
    }

    @QueryMapping
    public com.dev.ultron.generic.PageResponse<InquilinoOutput> listarInquilinosPaginado(
            @Argument int page, @Argument int size, @Argument String filter) {
        return alquilerService.listarInquilinosPaginado(page, size, filter);
    }

    @QueryMapping
    public List<InquilinoOutput> listarInquilinosPorAlquiler(@Argument Long idAlquiler) {
        return alquilerService.listarInquilinosPorAlquiler(idAlquiler);
    }

    @MutationMapping
    public AlquilerOutput registrarAlquiler(@Argument AlquilerInput input) {
        return alquilerService.registrar(input);
    }

    @MutationMapping
    public AlquilerOutput finalizarAlquiler(@Argument Long id) {
        return alquilerService.finalizar(id);
    }

    @MutationMapping
    public InquilinoOutput registrarInquilino(@Argument Long idAlquiler, @Argument Long idCliente) {
        return alquilerService.registrarInquilino(idAlquiler, idCliente);
    }

    @MutationMapping
    public Boolean eliminarInquilino(@Argument Long id) {
        return alquilerService.eliminarInquilino(id);
    }
}
