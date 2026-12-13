package com.dev.ultron.service.inmuebles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dev.ultron.domain.inmuebles.Alquiler;
import com.dev.ultron.domain.inmuebles.Deuda;
import com.dev.ultron.domain.inmuebles.Inmueble;
import com.dev.ultron.domain.inmuebles.Inquilino;
import com.dev.ultron.domain.personas.Cliente;
import com.dev.ultron.dto.inmuebles.input.AlquilerInput;
import com.dev.ultron.dto.inmuebles.output.AlquilerOutput;
import com.dev.ultron.dto.inmuebles.output.InquilinoOutput;
import com.dev.ultron.dto.personas.mapper.ClienteMapper;
import com.dev.ultron.generic.EntityNotFoundException;
import com.dev.ultron.repository.inmuebles.AlquilerRepository;
import com.dev.ultron.repository.inmuebles.DeudaRepository;
import com.dev.ultron.repository.inmuebles.InmuebleRepository;
import com.dev.ultron.repository.inmuebles.InquilinoRepository;
import com.dev.ultron.repository.personas.ClienteRepository;
import com.dev.ultron.utilitarios.DateUtil;

@Service
public class AlquilerService {

    private static final Set<String> PARTES = Set.of("CASA", "PASTURA", "MECANIZADA");
    private static final Set<String> PERIODICIDADES = Set.of("MENSUAL", "SEMESTRAL", "ANUAL");

    private final AlquilerRepository alquilerRepository;
    private final InmuebleRepository inmuebleRepository;
    private final ClienteRepository clienteRepository;
    private final InquilinoRepository inquilinoRepository;
    private final DeudaRepository deudaRepository;
    private final ClienteMapper clienteMapper;

    public AlquilerService(AlquilerRepository alquilerRepository,
                           InmuebleRepository inmuebleRepository,
                           ClienteRepository clienteRepository,
                           InquilinoRepository inquilinoRepository,
                           DeudaRepository deudaRepository,
                           ClienteMapper clienteMapper) {
        this.alquilerRepository = alquilerRepository;
        this.inmuebleRepository = inmuebleRepository;
        this.clienteRepository = clienteRepository;
        this.inquilinoRepository = inquilinoRepository;
        this.deudaRepository = deudaRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional
    public AlquilerOutput registrar(AlquilerInput input) {
        if (input == null || input.idInmueble() == null || input.idCliente() == null) {
            throw new IllegalArgumentException("El inmueble y el cliente son obligatorios");
        }
        Inmueble inmueble = inmuebleRepository.findDetalle(input.idInmueble())
                .orElseThrow(() -> new EntityNotFoundException("Registro no encontrado con ID: " + input.idInmueble()));
        if (!inmueble.isEstado()) {
            throw new IllegalArgumentException("El inmueble está inactivo");
        }
        String parte = normalizar(input.parte(), PARTES, "La parte alquilada debe ser CASA, PASTURA o MECANIZADA");
        String periodicidad = normalizar(input.periodicidad(), PERIODICIDADES,
                "La periodicidad debe ser MENSUAL, SEMESTRAL o ANUAL");
        validarParte(inmueble, parte);
        if (alquilerRepository.findActivoPorParte(inmueble.getId_inmueble(), parte, "ACTIVO")
                .isPresent()) {
            throw new IllegalArgumentException("Esa parte del inmueble ya está alquilada");
        }

        Cliente cliente = exigirCliente(input.idCliente());
        LocalDate fechaInicio = DateUtil.parseDate(input.fechaInicio());
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria");
        }

        Alquiler alquiler = Alquiler.builder()
                .inmueble(inmueble)
                .parte(parte)
                .cliente(cliente)
                .fechaInicio(fechaInicio)
                .precio(precioDeParte(inmueble, parte, input.precio()))
                .periodicidad(periodicidad)
                .cantidadInquilinos(0)
                .estado("ACTIVO")
                .build();
        alquiler = alquilerRepository.save(alquiler);

        marcarInquilino(cliente);
        if ("CASA".equals(parte)) {
            Set<Long> ids = new LinkedHashSet<>();
            ids.add(cliente.getId_cliente());
            if (input.idsInquilinos() != null) {
                ids.addAll(input.idsInquilinos());
            }
            if (ids.isEmpty()) {
                throw new IllegalArgumentException("Una casa debe tener al menos un inquilino");
            }
            for (Long idInquilino : ids) {
                asignarInquilinoInterno(alquiler, exigirCliente(idInquilino));
            }
            sincronizarCantidad(alquiler);
        }

        generarDeudasPendientes(alquiler);
        return toOutput(alquilerRepository.findDetalle(alquiler.getId_alquiler()).orElse(alquiler), true);
    }

    @Transactional
    public AlquilerOutput finalizar(Long id) {
        Alquiler alquiler = exigir(id);
        if (!"ACTIVO".equals(alquiler.getEstado())) {
            throw new IllegalArgumentException("El alquiler ya está finalizado");
        }
        alquiler.setEstado("FINALIZADO");
        alquiler.setFechaFin(DateUtil.now());
        return toOutput(alquilerRepository.save(alquiler), true);
    }

    @Transactional(readOnly = true)
    public List<AlquilerOutput> listarPorInmueble(Long idInmueble) {
        return alquilerRepository.findByInmueble(idInmueble).stream()
                .map(alquiler -> toOutput(alquiler, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlquilerOutput> listarActivos() {
        return alquilerRepository.findActivos().stream()
                .map(alquiler -> toOutput(alquiler, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public AlquilerOutput buscarPorId(Long id) {
        return toOutput(exigir(id), true);
    }

    @Transactional
    public InquilinoOutput registrarInquilino(Long idAlquiler, Long idCliente) {
        Alquiler alquiler = exigir(idAlquiler);
        if (!"CASA".equals(alquiler.getParte()) || !"ACTIVO".equals(alquiler.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden asignar inquilinos a una casa alquilada");
        }
        Inquilino inquilino = asignarInquilinoInterno(alquiler, exigirCliente(idCliente));
        sincronizarCantidad(alquiler);
        return toInquilinoOutput(inquilino);
    }

    @Transactional
    public boolean eliminarInquilino(Long id) {
        Inquilino inquilino = inquilinoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro no encontrado con ID: " + id));
        Alquiler alquiler = inquilino.getAlquiler();
        if ("CASA".equals(alquiler.getParte()) && "ACTIVO".equals(alquiler.getEstado())
                && inquilinoRepository.countByAlquilerId(alquiler.getId_alquiler()) <= 1) {
            throw new IllegalArgumentException("Una casa alquilada debe conservar al menos un inquilino");
        }
        inquilinoRepository.delete(inquilino);
        sincronizarCantidad(alquiler);
        return true;
    }

    @Transactional(readOnly = true)
    public List<InquilinoOutput> listarInquilinos() {
        return inquilinoRepository.findAllDetalle().stream().map(this::toInquilinoOutput).toList();
    }

    @Transactional(readOnly = true)
    public com.dev.ultron.generic.PageResponse<InquilinoOutput> listarInquilinosPaginado(int page, int size, String filter) {
        int pagina = Math.max(page, 0);
        int tamanio = size < 1 ? 25 : Math.min(size, 100);
        String filtro = com.dev.ultron.generic.SearchNormalizer.normalizeFilter(filter);
        var pageable = org.springframework.data.domain.PageRequest.of(pagina, tamanio);
        var paginaResultado = filtro == null
                ? inquilinoRepository.findDetalle(pageable)
                : inquilinoRepository.search(filtro, pageable);
        return new com.dev.ultron.generic.PageResponse<>(paginaResultado.map(this::toInquilinoOutput));
    }

    @Transactional(readOnly = true)
    public List<InquilinoOutput> listarInquilinosPorAlquiler(Long idAlquiler) {
        return inquilinoRepository.findByAlquiler(idAlquiler).stream().map(this::toInquilinoOutput).toList();
    }

    @Transactional
    public void generarDeudasPendientes(Alquiler alquiler) {
        LocalDate cursor = alquiler.getFechaInicio().withDayOfMonth(1);
        LocalDate limite = DateUtil.now().withDayOfMonth(1);
        int meses = mesesPorPeriodo(alquiler.getPeriodicidad());
        while (!cursor.isAfter(limite)) {
            if (deudaRepository.findByAlquilerAndPeriodo(alquiler.getId_alquiler(), cursor).isEmpty()) {
                deudaRepository.save(Deuda.builder()
                        .alquiler(alquiler)
                        .periodo(cursor)
                        .monto(alquiler.getPrecio())
                        .estado("PENDIENTE")
                        .build());
            }
            cursor = cursor.plusMonths(meses);
        }
    }

    @Transactional(readOnly = true)
    public int mesesPagados(Alquiler alquiler) {
        return (int) deudaRepository.countByAlquilerAndEstado(alquiler.getId_alquiler(), "COBRADA")
                * mesesPorPeriodo(alquiler.getPeriodicidad());
    }

    public static int mesesPorPeriodo(String periodicidad) {
        if ("SEMESTRAL".equals(periodicidad)) {
            return 6;
        }
        if ("ANUAL".equals(periodicidad)) {
            return 12;
        }
        return 1;
    }

    Alquiler exigir(Long id) {
        return alquilerRepository.findDetalle(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro no encontrado con ID: " + id));
    }

    AlquilerOutput toOutput(Alquiler alquiler, boolean incluirInquilinos) {
        List<InquilinoOutput> inquilinos = incluirInquilinos
                ? inquilinoRepository.findByAlquiler(alquiler.getId_alquiler()).stream().map(this::toInquilinoOutput).toList()
                : List.of();
        return AlquilerOutput.builder()
                .id_alquiler(alquiler.getId_alquiler())
                .idInmueble(alquiler.getInmueble().getId_inmueble())
                .inmuebleNombre(alquiler.getInmueble().getNombre())
                .parte(alquiler.getParte())
                .cliente(clienteMapper.toOutput(alquiler.getCliente()))
                .fechaInicio(DateUtil.format(alquiler.getFechaInicio()))
                .precio(alquiler.getPrecio())
                .periodicidad(alquiler.getPeriodicidad())
                .cantidadInquilinos(alquiler.getCantidadInquilinos())
                .mesesPagados(mesesPagados(alquiler))
                .estado(alquiler.getEstado())
                .fechaFin(DateUtil.format(alquiler.getFechaFin()))
                .inquilinos(inquilinos)
                .build();
    }

    private Inquilino asignarInquilinoInterno(Alquiler alquiler, Cliente cliente) {
        return inquilinoRepository.findByAlquilerAndCliente(
                        alquiler.getId_alquiler(), cliente.getId_cliente())
                .orElseGet(() -> {
                    marcarInquilino(cliente);
                    return inquilinoRepository.save(Inquilino.builder()
                            .alquiler(alquiler)
                            .cliente(cliente)
                            .build());
                });
    }

    private void sincronizarCantidad(Alquiler alquiler) {
        if (!"CASA".equals(alquiler.getParte())) {
            return;
        }
        alquiler.setCantidadInquilinos((int) inquilinoRepository.countByAlquilerId(alquiler.getId_alquiler()));
        alquilerRepository.save(alquiler);
    }

    private void marcarInquilino(Cliente cliente) {
        if (!cliente.isEsInquilino()) {
            cliente.setEsInquilino(true);
            clienteRepository.save(cliente);
        }
    }

    private Cliente exigirCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));
    }

    private void validarParte(Inmueble inmueble, String parte) {
        if ("CASA".equals(parte) && !inmueble.isTieneCasa()) {
            throw new IllegalArgumentException("Este inmueble no tiene casa para alquilar");
        }
        if ("PASTURA".equals(parte) && inmueble.getCategoriaPastura() == null) {
            throw new IllegalArgumentException("Este inmueble no tiene pastura para alquilar");
        }
        if ("MECANIZADA".equals(parte)) {
            if (!"LOTE".equals(inmueble.getTipo())) {
                throw new IllegalArgumentException("Solo un lote puede alquilar la parte mecanizada");
            }
            boolean tieneHectareas = inmueble.getHectareasMecanizada() != null
                    && inmueble.getHectareasMecanizada().compareTo(BigDecimal.ZERO) > 0;
            if (inmueble.getCategoriaMecanizada() == null && !tieneHectareas) {
                throw new IllegalArgumentException("Este lote no tiene mecanizada para alquilar");
            }
        }
    }

    private BigDecimal precioDeParte(Inmueble inmueble, String parte, BigDecimal override) {
        BigDecimal precio = override;
        if (precio == null) {
            precio = switch (parte) {
                case "CASA" -> inmueble.getPrecioCasa();
                case "PASTURA" -> inmueble.getPrecioPastura();
                default -> inmueble.getPrecioMecanizada();
            };
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La tarifa del alquiler es obligatoria");
        }
        return precio;
    }

    private InquilinoOutput toInquilinoOutput(Inquilino inquilino) {
        return InquilinoOutput.builder()
                .id_inquilino(inquilino.getId_inquilino())
                .idAlquiler(inquilino.getAlquiler().getId_alquiler())
                .inmuebleNombre(inquilino.getAlquiler().getInmueble().getNombre())
                .parte(inquilino.getAlquiler().getParte())
                .cliente(clienteMapper.toOutput(inquilino.getCliente()))
                .build();
    }

    private static String normalizar(String value, Set<String> permitidos, String mensaje) {
        String normalizado = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
        if (!permitidos.contains(normalizado)) {
            throw new IllegalArgumentException(mensaje);
        }
        return normalizado;
    }
}
