package com.dev.ultron.service.inmuebles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dev.ultron.domain.caja.Caja;
import com.dev.ultron.domain.inmuebles.Alquiler;
import com.dev.ultron.domain.inmuebles.Cobro;
import com.dev.ultron.domain.inmuebles.Deuda;
import com.dev.ultron.domain.personas.Cliente;
import com.dev.ultron.dto.inmuebles.output.CobroOutput;
import com.dev.ultron.dto.inmuebles.output.DeudaOutput;
import com.dev.ultron.generic.EntityNotFoundException;
import com.dev.ultron.repository.inmuebles.AlquilerRepository;
import com.dev.ultron.repository.inmuebles.CobroRepository;
import com.dev.ultron.repository.inmuebles.DeudaRepository;
import com.dev.ultron.repository.personas.ClienteRepository;
import com.dev.ultron.service.caja.CajaService;
import com.dev.ultron.utilitarios.DateUtil;

@Service
public class CobroService {

    private final ClienteRepository clienteRepository;
    private final AlquilerRepository alquilerRepository;
    private final DeudaRepository deudaRepository;
    private final CobroRepository cobroRepository;
    private final AlquilerService alquilerService;
    private final CajaService cajaService;

    public CobroService(ClienteRepository clienteRepository,
                        AlquilerRepository alquilerRepository,
                        DeudaRepository deudaRepository,
                        CobroRepository cobroRepository,
                        AlquilerService alquilerService,
                        CajaService cajaService) {
        this.clienteRepository = clienteRepository;
        this.alquilerRepository = alquilerRepository;
        this.deudaRepository = deudaRepository;
        this.cobroRepository = cobroRepository;
        this.alquilerService = alquilerService;
        this.cajaService = cajaService;
    }

    @Transactional
    public List<DeudaOutput> deudasPendientes(Long idCliente) {
        exigirCliente(idCliente);
        for (Alquiler alquiler : alquilerRepository.findByCliente(idCliente)) {
            if ("ACTIVO".equals(alquiler.getEstado())) {
                alquilerService.generarDeudasPendientes(alquiler);
            }
        }
        return deudaRepository.findPendientesPorCliente(idCliente).stream()
                .map(this::toDeudaOutput)
                .toList();
    }

    @Transactional
    public CobroOutput cobrar(Long idCliente, List<Long> idsDeuda, Long idCaja) {
        Cliente cliente = exigirCliente(idCliente);
        if (idsDeuda == null || idsDeuda.isEmpty()) {
            throw new IllegalArgumentException("Seleccioná al menos una deuda para cobrar");
        }
        List<Deuda> deudas = deudaRepository.findDetalleByIds(idsDeuda);
        if (deudas.size() != new HashSet<>(idsDeuda).size()) {
            throw new IllegalArgumentException("Hay deudas que no existen");
        }
        Set<Long> vistos = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Deuda deuda : deudas) {
            if (!vistos.add(deuda.getId_deuda())) {
                continue;
            }
            if (!idCliente.equals(deuda.getAlquiler().getCliente().getId_cliente())) {
                throw new IllegalArgumentException("La deuda no pertenece al cliente seleccionado");
            }
            if (!"PENDIENTE".equals(deuda.getEstado())) {
                throw new IllegalArgumentException("La deuda ya fue cobrada");
            }
            total = total.add(deuda.getMonto());
        }

        Cobro cobro = cobroRepository.save(Cobro.builder()
                .cliente(cliente)
                .fecha(DateUtil.nowDateTime())
                .monto(total)
                .build());
        Caja caja = cajaService.registrarCobro(idCaja, cobro);
        cobro.setCaja(caja);
        cobroRepository.save(cobro);

        List<DeudaOutput> cobradas = new ArrayList<>();
        for (Deuda deuda : deudas) {
            deuda.setEstado("COBRADA");
            deuda.setFechaCobro(cobro.getFecha());
            deuda.setCobro(cobro);
            deudaRepository.save(deuda);
            cobradas.add(toDeudaOutput(deuda));
        }

        return CobroOutput.builder()
                .id_cobro(cobro.getId_cobro())
                .idCliente(cliente.getId_cliente())
                .idCaja(caja.getId_caja())
                .fecha(DateUtil.format(cobro.getFecha()))
                .monto(cobro.getMonto())
                .deudas(cobradas)
                .build();
    }

    DeudaOutput toDeudaOutput(Deuda deuda) {
        Alquiler alquiler = deuda.getAlquiler();
        return DeudaOutput.builder()
                .id_deuda(deuda.getId_deuda())
                .idAlquiler(alquiler.getId_alquiler())
                .inmuebleNombre(alquiler.getInmueble().getNombre())
                .parte(alquiler.getParte())
                .periodo(DateUtil.format(deuda.getPeriodo()))
                .monto(deuda.getMonto())
                .tarifa(alquiler.getPrecio())
                .mesInicio(DateUtil.format(alquiler.getFechaInicio()))
                .mesesPagados(alquilerService.mesesPagados(alquiler))
                .periodicidad(alquiler.getPeriodicidad())
                .estado(deuda.getEstado())
                .build();
    }

    private Cliente exigirCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));
    }
}
