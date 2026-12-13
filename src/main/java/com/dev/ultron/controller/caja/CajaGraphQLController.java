package com.dev.ultron.controller.caja;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.dev.ultron.dto.caja.input.CajaInput;
import com.dev.ultron.dto.caja.input.MovimientoCajaInput;
import com.dev.ultron.dto.caja.input.TransferenciaCajaInput;
import com.dev.ultron.dto.caja.output.CajaOutput;
import com.dev.ultron.dto.caja.output.MovimientoCajaOutput;
import com.dev.ultron.generic.PageResponse;
import com.dev.ultron.service.caja.CajaService;

@Controller
public class CajaGraphQLController {

    private final CajaService cajaService;

    public CajaGraphQLController(CajaService cajaService) {
        this.cajaService = cajaService;
    }

    @QueryMapping
    public List<CajaOutput> listarCajas() {
        return cajaService.listar();
    }

    @QueryMapping
    public List<CajaOutput> listarCajasActivas() {
        return cajaService.listarActivas();
    }

    @QueryMapping
    public PageResponse<CajaOutput> listarCajasPaginado(@Argument int page, @Argument int size) {
        return cajaService.listarPaginado(page, size);
    }

    @QueryMapping
    public CajaOutput buscarCajaPorId(@Argument Long id) {
        return cajaService.buscarPorId(id);
    }

    @QueryMapping
    public PageResponse<MovimientoCajaOutput> historialMovimientosCaja(@Argument Long idCaja,
                                                                      @Argument int page,
                                                                      @Argument int size) {
        return cajaService.historial(idCaja, page, size);
    }

    @MutationMapping
    public CajaOutput registrarCaja(@Argument CajaInput input) {
        return cajaService.registrar(input);
    }

    @MutationMapping
    public CajaOutput actualizarCaja(@Argument Long id, @Argument CajaInput input) {
        return cajaService.actualizar(id, input);
    }

    @MutationMapping
    public Boolean eliminarCaja(@Argument Long id) {
        return cajaService.eliminar(id);
    }

    @MutationMapping
    public MovimientoCajaOutput registrarIngresoCaja(@Argument MovimientoCajaInput input) {
        return cajaService.ingreso(input);
    }

    @MutationMapping
    public MovimientoCajaOutput registrarEgresoCaja(@Argument MovimientoCajaInput input) {
        return cajaService.egreso(input);
    }

    @MutationMapping
    public MovimientoCajaOutput registrarGastoCaja(@Argument MovimientoCajaInput input) {
        return cajaService.gasto(input);
    }

    @MutationMapping
    public List<MovimientoCajaOutput> transferirCaja(@Argument TransferenciaCajaInput input) {
        return cajaService.transferir(input);
    }
}
