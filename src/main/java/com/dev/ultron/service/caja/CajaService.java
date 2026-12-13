package com.dev.ultron.service.caja;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dev.ultron.domain.caja.Caja;
import com.dev.ultron.domain.caja.MovimientoCaja;
import com.dev.ultron.domain.inmuebles.Cobro;
import com.dev.ultron.dto.caja.input.CajaInput;
import com.dev.ultron.dto.caja.input.MovimientoCajaInput;
import com.dev.ultron.dto.caja.input.TransferenciaCajaInput;
import com.dev.ultron.dto.caja.output.CajaOutput;
import com.dev.ultron.dto.caja.output.MovimientoCajaOutput;
import com.dev.ultron.generic.EntityNotFoundException;
import com.dev.ultron.generic.PageResponse;
import com.dev.ultron.repository.caja.CajaRepository;
import com.dev.ultron.repository.caja.MovimientoCajaRepository;
import com.dev.ultron.utilitarios.DateUtil;
import com.dev.ultron.utilitarios.StringUtil;

@Service
public class CajaService {

    private final CajaRepository cajaRepository;
    private final MovimientoCajaRepository movimientoRepository;

    public CajaService(CajaRepository cajaRepository, MovimientoCajaRepository movimientoRepository) {
        this.cajaRepository = cajaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional(readOnly = true)
    public List<CajaOutput> listar() {
        return cajaRepository.findAllByOrderByNombreAsc().stream().map(this::toOutput).toList();
    }

    @Transactional(readOnly = true)
    public List<CajaOutput> listarActivas() {
        return cajaRepository.findByEstadoTrueOrderByNombreAsc().stream().map(this::toOutput).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<CajaOutput> listarPaginado(int page, int size) {
        int pagina = Math.max(page, 0);
        int tamanio = size < 1 ? 25 : Math.min(size, 100);
        return new PageResponse<>(cajaRepository.findAllByOrderByNombreAsc(PageRequest.of(pagina, tamanio)).map(this::toOutput));
    }

    @Transactional(readOnly = true)
    public CajaOutput buscarPorId(Long id) {
        return toOutput(exigir(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<MovimientoCajaOutput> historial(Long idCaja, int page, int size) {
        exigir(idCaja);
        int pagina = Math.max(page, 0);
        int tamanio = size < 1 ? 25 : Math.min(size, 100);
        return new PageResponse<>(movimientoRepository.findByCaja(idCaja, PageRequest.of(pagina, tamanio)).map(this::toMovimiento));
    }

    @Transactional
    public CajaOutput registrar(CajaInput input) {
        String nombre = nombreObligatorio(input);
        if (cajaRepository.findByNombreIgnoreCase(nombre).isPresent()) {
            throw new IllegalArgumentException("Ya existe una caja con ese nombre");
        }
        Caja caja = Caja.builder()
                .nombre(nombre)
                .saldo(BigDecimal.ZERO)
                .estado(input.estado() == null || input.estado())
                .fechaCreacion(DateUtil.nowDateTime())
                .build();
        return toOutput(cajaRepository.save(caja));
    }

    @Transactional
    public CajaOutput actualizar(Long id, CajaInput input) {
        Caja caja = exigir(id);
        String nombre = nombreObligatorio(input);
        cajaRepository.findByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getId_caja().equals(id))
                .ifPresent(otra -> {
                    throw new IllegalArgumentException("Ya existe una caja con ese nombre");
                });
        caja.setNombre(nombre);
        if (input.estado() != null) {
            caja.setEstado(input.estado());
        }
        return toOutput(cajaRepository.save(caja));
    }

    @Transactional
    public boolean eliminar(Long id) {
        Caja caja = exigir(id);
        if (caja.getSaldo() != null && caja.getSaldo().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("No se puede eliminar una caja con saldo");
        }
        if (movimientoRepository.countByCajaId(id) > 0) {
            throw new IllegalArgumentException("No se puede eliminar una caja con movimientos. Desactivala.");
        }
        cajaRepository.delete(caja);
        return true;
    }

    @Transactional
    public MovimientoCajaOutput ingreso(MovimientoCajaInput input) {
        return mover(input, "INGRESO", true, false);
    }

    @Transactional
    public MovimientoCajaOutput egreso(MovimientoCajaInput input) {
        return mover(input, "EGRESO", false, false);
    }

    @Transactional
    public MovimientoCajaOutput gasto(MovimientoCajaInput input) {
        return mover(input, "GASTO", false, true);
    }

    @Transactional
    public List<MovimientoCajaOutput> transferir(TransferenciaCajaInput input) {
        if (input == null || input.idCajaOrigen() == null || input.idCajaDestino() == null) {
            throw new IllegalArgumentException("La caja de origen y la de destino son obligatorias");
        }
        if (input.idCajaOrigen().equals(input.idCajaDestino())) {
            throw new IllegalArgumentException("La transferencia debe ser entre cajas distintas");
        }
        BigDecimal monto = montoObligatorio(input.monto());
        Long primero = Math.min(input.idCajaOrigen(), input.idCajaDestino());
        Long segundo = Math.max(input.idCajaOrigen(), input.idCajaDestino());
        Caja bloqueadaA = bloquear(primero);
        Caja bloqueadaB = bloquear(segundo);
        Caja origen = input.idCajaOrigen().equals(primero) ? bloqueadaA : bloqueadaB;
        Caja destino = input.idCajaDestino().equals(primero) ? bloqueadaA : bloqueadaB;
        exigirActiva(origen);
        exigirActiva(destino);
        debitar(origen, monto);
        acreditar(destino, monto);
        String motivo = StringUtil.trimToNull(input.motivo());
        long idTransferencia = System.currentTimeMillis();
        MovimientoCaja salida = guardarMovimiento(origen, "TRANSFERENCIA_SALIDA", monto, motivo, null, destino, idTransferencia);
        MovimientoCaja entrada = guardarMovimiento(destino, "TRANSFERENCIA_ENTRADA", monto, motivo, null, origen, idTransferencia);
        return List.of(toMovimiento(salida), toMovimiento(entrada));
    }

    @Transactional
    public Caja registrarCobro(Long idCaja, Cobro cobro) {
        if (idCaja == null) {
            throw new IllegalArgumentException("Elegí la caja donde ingresa el cobro");
        }
        Caja caja = bloquear(idCaja);
        exigirActiva(caja);
        acreditar(caja, cobro.getMonto());
        String motivo = "Cobro de alquiler";
        guardarMovimiento(caja, "COBRO", cobro.getMonto(), motivo, cobro, null, null);
        return caja;
    }

    CajaOutput toOutput(Caja caja) {
        return CajaOutput.builder()
                .id_caja(caja.getId_caja())
                .nombre(caja.getNombre())
                .saldo(caja.getSaldo())
                .estado(caja.isEstado())
                .fechaCreacion(DateUtil.format(caja.getFechaCreacion()))
                .build();
    }

    private MovimientoCajaOutput mover(MovimientoCajaInput input, String tipo, boolean ingreso, boolean motivoObligatorio) {
        if (input == null || input.idCaja() == null) {
            throw new IllegalArgumentException("La caja es obligatoria");
        }
        BigDecimal monto = montoObligatorio(input.monto());
        String motivo = StringUtil.trimToNull(input.motivo());
        if (motivoObligatorio && motivo == null) {
            throw new IllegalArgumentException("El motivo del gasto es obligatorio");
        }
        Caja caja = bloquear(input.idCaja());
        exigirActiva(caja);
        if (ingreso) {
            acreditar(caja, monto);
        } else {
            debitar(caja, monto);
        }
        return toMovimiento(guardarMovimiento(caja, tipo, monto, motivo, null, null, null));
    }

    private MovimientoCaja guardarMovimiento(Caja caja, String tipo, BigDecimal monto, String motivo,
                                             Cobro cobro, Caja contraparte, Long idTransferencia) {
        BigDecimal posterior = caja.getSaldo();
        BigDecimal anterior = "INGRESO".equals(tipo) || "COBRO".equals(tipo) || "TRANSFERENCIA_ENTRADA".equals(tipo)
                ? posterior.subtract(monto)
                : posterior.add(monto);
        return movimientoRepository.save(MovimientoCaja.builder()
                .caja(caja)
                .tipo(tipo)
                .monto(monto)
                .saldoAnterior(anterior)
                .saldoPosterior(posterior)
                .motivo(motivo)
                .cobro(cobro)
                .cajaContraparte(contraparte)
                .idTransferencia(idTransferencia)
                .fecha(DateUtil.nowDateTime())
                .build());
    }

    private void acreditar(Caja caja, BigDecimal monto) {
        caja.setSaldo(caja.getSaldo().add(monto));
        cajaRepository.save(caja);
    }

    private void debitar(Caja caja, BigDecimal monto) {
        if (caja.getSaldo().compareTo(monto) < 0) {
            throw new IllegalArgumentException("La caja no tiene saldo suficiente");
        }
        caja.setSaldo(caja.getSaldo().subtract(monto));
        cajaRepository.save(caja);
    }

    private Caja bloquear(Long id) {
        return cajaRepository.findLockedById(id)
                .orElseThrow(() -> new EntityNotFoundException("Caja no encontrada con ID: " + id));
    }

    private Caja exigir(Long id) {
        return cajaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Caja no encontrada con ID: " + id));
    }

    private void exigirActiva(Caja caja) {
        if (!caja.isEstado()) {
            throw new IllegalArgumentException("La caja está inactiva");
        }
    }

    private String nombreObligatorio(CajaInput input) {
        if (input == null || StringUtil.trimToNull(input.nombre()) == null) {
            throw new IllegalArgumentException("El nombre de la caja es obligatorio");
        }
        return input.nombre().trim().toUpperCase(Locale.ROOT);
    }

    private BigDecimal montoObligatorio(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        return monto;
    }

    private MovimientoCajaOutput toMovimiento(MovimientoCaja movimiento) {
        Caja contraparte = movimiento.getCajaContraparte();
        return MovimientoCajaOutput.builder()
                .id_movimiento(movimiento.getId_movimiento())
                .idCaja(movimiento.getCaja().getId_caja())
                .cajaNombre(movimiento.getCaja().getNombre())
                .tipo(movimiento.getTipo())
                .monto(movimiento.getMonto())
                .saldoAnterior(movimiento.getSaldoAnterior())
                .saldoPosterior(movimiento.getSaldoPosterior())
                .motivo(movimiento.getMotivo())
                .idCobro(movimiento.getCobro() != null ? movimiento.getCobro().getId_cobro() : null)
                .idCajaContraparte(contraparte != null ? contraparte.getId_caja() : null)
                .cajaContraparteNombre(contraparte != null ? contraparte.getNombre() : null)
                .idTransferencia(movimiento.getIdTransferencia())
                .fecha(DateUtil.format(movimiento.getFecha()))
                .build();
    }
}
