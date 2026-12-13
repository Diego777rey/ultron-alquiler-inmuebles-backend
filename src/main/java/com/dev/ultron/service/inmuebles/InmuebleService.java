package com.dev.ultron.service.inmuebles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dev.ultron.domain.inmuebles.Alquiler;
import com.dev.ultron.domain.inmuebles.Inmueble;
import com.dev.ultron.dto.inmuebles.input.InmuebleInput;
import com.dev.ultron.dto.inmuebles.output.AlquilerOutput;
import com.dev.ultron.dto.inmuebles.output.InmuebleOutput;
import com.dev.ultron.generic.EntityNotFoundException;
import com.dev.ultron.generic.PageResponse;
import com.dev.ultron.generic.SearchNormalizer;
import com.dev.ultron.repository.inmuebles.AlquilerRepository;
import com.dev.ultron.repository.inmuebles.InmuebleRepository;
import com.dev.ultron.utilitarios.StringUtil;

@Service
public class InmuebleService {

    private static final Set<String> TIPOS = Set.of("TERRENO", "LOTE");

    private final InmuebleRepository inmuebleRepository;
    private final AlquilerRepository alquilerRepository;
    private final CategoriaService categoriaService;
    private final AlquilerService alquilerService;

    public InmuebleService(InmuebleRepository inmuebleRepository,
                           AlquilerRepository alquilerRepository,
                           CategoriaService categoriaService,
                           AlquilerService alquilerService) {
        this.inmuebleRepository = inmuebleRepository;
        this.alquilerRepository = alquilerRepository;
        this.categoriaService = categoriaService;
        this.alquilerService = alquilerService;
    }

    @Transactional(readOnly = true)
    public List<InmuebleOutput> listar() {
        Map<Long, List<Alquiler>> activos = alquilerActivosPorInmueble();
        return inmuebleRepository.findRecientes(PageRequest.of(0, 200)).getContent().stream()
                .map(inmueble -> toOutput(inmueble, activos.getOrDefault(inmueble.getId_inmueble(), List.of()), false))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<InmuebleOutput> listarPaginado(int page, int size, String filter) {
        PageRequest pageRequest = PageRequest.of(page, size);
        String filtro = SearchNormalizer.normalizeFilter(filter);
        Page<Inmueble> pagina = filtro == null
                ? inmuebleRepository.findRecientes(pageRequest)
                : inmuebleRepository.search(filtro, pageRequest);
        Map<Long, List<Alquiler>> activos = alquilerActivosPorInmueble();
        return new PageResponse<>(pagina.map(inmueble ->
                toOutput(inmueble, activos.getOrDefault(inmueble.getId_inmueble(), List.of()), false)));
    }

    @Transactional(readOnly = true)
    public InmuebleOutput buscarPorId(Long id) {
        Inmueble inmueble = inmuebleRepository.findDetalle(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro no encontrado con ID: " + id));
        List<AlquilerOutput> alquileres = alquilerService.listarPorInmueble(id);
        return toOutput(inmueble, alquilerRepository.findByInmueble(id).stream()
                .filter(a -> "ACTIVO".equals(a.getEstado()))
                .toList(), true, alquileres);
    }

    @Transactional
    public InmuebleOutput registrar(InmuebleInput input) {
        Inmueble inmueble = new Inmueble();
        aplicar(inmueble, input);
        inmueble = inmuebleRepository.save(inmueble);
        return buscarPorId(inmueble.getId_inmueble());
    }

    @Transactional
    public InmuebleOutput actualizar(Long id, InmuebleInput input) {
        Inmueble inmueble = inmuebleRepository.findDetalle(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro no encontrado con ID: " + id));
        aplicar(inmueble, input);
        inmuebleRepository.save(inmueble);
        return buscarPorId(id);
    }

    @Transactional
    public boolean eliminar(Long id) {
        if (!inmuebleRepository.existsById(id)) {
            throw new EntityNotFoundException("No se puede eliminar. Registro no encontrado con ID: " + id);
        }
        if (alquilerRepository.existsByInmuebleId(id)) {
            throw new IllegalArgumentException("No se puede eliminar un inmueble que ya tiene alquileres");
        }
        inmuebleRepository.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public Inmueble exigir(Long id) {
        return inmuebleRepository.findDetalle(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro no encontrado con ID: " + id));
    }

    private Map<Long, List<Alquiler>> alquilerActivosPorInmueble() {
        return alquilerRepository.findActivos().stream()
                .collect(Collectors.groupingBy(a -> a.getInmueble().getId_inmueble()));
    }

    private InmuebleOutput toOutput(Inmueble inmueble, List<Alquiler> activos, boolean incluirAlquileres) {
        return toOutput(inmueble, activos, incluirAlquileres, List.of());
    }

    private InmuebleOutput toOutput(Inmueble inmueble, List<Alquiler> activos, boolean incluirAlquileres,
                                    List<AlquilerOutput> alquileres) {
        Alquiler casa = activos.stream().filter(a -> "CASA".equals(a.getParte())).findFirst().orElse(null);
        boolean pastura = activos.stream().anyMatch(a -> "PASTURA".equals(a.getParte()));
        boolean mecanizada = activos.stream().anyMatch(a -> "MECANIZADA".equals(a.getParte()));
        return InmuebleOutput.builder()
                .id_inmueble(inmueble.getId_inmueble())
                .nombre(inmueble.getNombre())
                .ubicacion(inmueble.getUbicacion())
                .tipo(inmueble.getTipo())
                .tieneCasa(inmueble.isTieneCasa())
                .categoriaCasa(categoriaService.toOutput(inmueble.getCategoriaCasa()))
                .precioCasa(inmueble.getPrecioCasa())
                .hectareasTotales(inmueble.getHectareasTotales())
                .categoriaMecanizada(categoriaService.toOutput(inmueble.getCategoriaMecanizada()))
                .hectareasMecanizada(inmueble.getHectareasMecanizada())
                .precioMecanizada(inmueble.getPrecioMecanizada())
                .categoriaPastura(categoriaService.toOutput(inmueble.getCategoriaPastura()))
                .hectareasPastura(inmueble.getHectareasPastura())
                .precioPastura(inmueble.getPrecioPastura())
                .categoriaBosque(categoriaService.toOutput(inmueble.getCategoriaBosque()))
                .hectareasBosque(inmueble.getHectareasBosque())
                .observaciones(inmueble.getObservaciones())
                .estado(inmueble.isEstado())
                .alquilado(!activos.isEmpty())
                .casaAlquilada(casa != null)
                .pasturaAlquilada(pastura)
                .mecanizadaAlquilada(mecanizada)
                .cantidadInquilinosCasa(casa == null ? 0 : casa.getCantidadInquilinos())
                .alquileres(incluirAlquileres ? alquileres : null)
                .build();
    }

    private void aplicar(Inmueble inmueble, InmuebleInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Los datos del inmueble son obligatorios");
        }
        String nombre = StringUtil.toUpperCase(input.nombre());
        if (StringUtil.isNullOrEmpty(nombre)) {
            throw new IllegalArgumentException("El nombre del inmueble es obligatorio");
        }
        String tipo = input.tipo() == null ? "" : input.tipo().trim().toUpperCase(Locale.ROOT);
        if (!TIPOS.contains(tipo)) {
            throw new IllegalArgumentException("El tipo de inmueble debe ser TERRENO o LOTE");
        }

        boolean tieneCasa = Boolean.TRUE.equals(input.tieneCasa());
        inmueble.setNombre(nombre);
        inmueble.setUbicacion(StringUtil.toUpperCase(input.ubicacion()));
        inmueble.setTipo(tipo);
        inmueble.setTieneCasa(tieneCasa);
        inmueble.setObservaciones(StringUtil.toUpperCase(input.observaciones()));
        inmueble.setEstado(input.estado() == null || input.estado());

        if (tieneCasa) {
            inmueble.setCategoriaCasa(categoriaService.exigirCategoria(input.idCategoriaCasa(), "CASA"));
            inmueble.setPrecioCasa(exigirPrecio(input.precioCasa(), "casa"));
        } else {
            inmueble.setCategoriaCasa(null);
            inmueble.setPrecioCasa(null);
        }

        if ("LOTE".equals(tipo)) {
            if (input.hectareasTotales() == null || input.hectareasTotales().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Un lote debe registrar las hectáreas totales");
            }
            BigDecimal mecanizada = nvl(input.hectareasMecanizada());
            if (mecanizada.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Las hectáreas mecanizadas no pueden ser negativas");
            }
            if (mecanizada.compareTo(input.hectareasTotales()) > 0) {
                throw new IllegalArgumentException("Las hectáreas mecanizadas no pueden superar las hectáreas totales");
            }
            inmueble.setHectareasTotales(input.hectareasTotales());
            if (input.idCategoriaMecanizada() != null) {
                if (mecanizada.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("La mecanizada debe registrar las hectáreas");
                }
                inmueble.setCategoriaMecanizada(categoriaService.exigirCategoria(input.idCategoriaMecanizada(), "MECANIZADA"));
                inmueble.setHectareasMecanizada(mecanizada);
                inmueble.setPrecioMecanizada(exigirPrecio(input.precioMecanizada(), "mecanizada"));
            } else if (mecanizada.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalArgumentException("Elegí una categoría de mecanizada para esas hectáreas");
            } else {
                inmueble.setCategoriaMecanizada(null);
                inmueble.setHectareasMecanizada(mecanizada);
                inmueble.setPrecioMecanizada(input.precioMecanizada());
            }
        } else {
            inmueble.setHectareasTotales(null);
            inmueble.setCategoriaMecanizada(null);
            inmueble.setHectareasMecanizada(null);
            inmueble.setPrecioMecanizada(null);
        }

        if (input.idCategoriaPastura() != null) {
            inmueble.setCategoriaPastura(categoriaService.exigirCategoria(input.idCategoriaPastura(), "PASTURA"));
            inmueble.setHectareasPastura(input.hectareasPastura());
            inmueble.setPrecioPastura(exigirPrecio(input.precioPastura(), "pastura"));
        } else {
            inmueble.setCategoriaPastura(null);
            inmueble.setHectareasPastura(null);
            inmueble.setPrecioPastura(null);
        }

        if (input.idCategoriaBosque() != null) {
            inmueble.setCategoriaBosque(categoriaService.exigirCategoria(input.idCategoriaBosque(), "BOSQUE"));
            inmueble.setHectareasBosque(input.hectareasBosque());
        } else {
            inmueble.setCategoriaBosque(null);
            inmueble.setHectareasBosque(null);
        }
    }

    private static BigDecimal exigirPrecio(BigDecimal precio, String parte) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de " + parte + " es obligatorio");
        }
        return precio;
    }

    private static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
