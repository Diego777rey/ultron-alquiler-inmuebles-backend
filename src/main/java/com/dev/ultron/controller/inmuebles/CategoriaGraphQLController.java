package com.dev.ultron.controller.inmuebles;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.dev.ultron.dto.inmuebles.input.CategoriaInput;
import com.dev.ultron.dto.inmuebles.output.CategoriaOutput;
import com.dev.ultron.generic.PageResponse;
import com.dev.ultron.service.inmuebles.CategoriaService;

@Controller
public class CategoriaGraphQLController {

    private final CategoriaService categoriaService;

    public CategoriaGraphQLController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @QueryMapping
    public List<CategoriaOutput> listarCategorias(@Argument String tipo) {
        return categoriaService.listar(tipo);
    }

    @QueryMapping
    public PageResponse<CategoriaOutput> listarCategoriasPaginado(@Argument int page, @Argument int size,
                                                                  @Argument String tipo, @Argument String filter) {
        return categoriaService.listarPaginado(page, size, tipo, filter);
    }

    @QueryMapping
    public CategoriaOutput buscarCategoriaPorId(@Argument Long id) {
        return categoriaService.buscarPorId(id);
    }

    @MutationMapping
    public CategoriaOutput registrarCategoria(@Argument CategoriaInput input) {
        return categoriaService.registrar(input);
    }

    @MutationMapping
    public CategoriaOutput actualizarCategoria(@Argument Long id, @Argument CategoriaInput input) {
        return categoriaService.actualizar(id, input);
    }

    @MutationMapping
    public Boolean eliminarCategoria(@Argument Long id) {
        return categoriaService.eliminar(id);
    }
}
