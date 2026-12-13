package com.dev.ultron.service.inmuebles;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dev.ultron.domain.inmuebles.Categoria;
import com.dev.ultron.dto.inmuebles.input.CategoriaInput;
import com.dev.ultron.dto.inmuebles.output.CategoriaOutput;
import com.dev.ultron.generic.EntityNotFoundException;
import com.dev.ultron.generic.PageResponse;
import com.dev.ultron.generic.SearchNormalizer;
import com.dev.ultron.repository.inmuebles.CategoriaRepository;
import com.dev.ultron.utilitarios.StringUtil;

@Service
public class CategoriaService {

    private static final Set<String> TIPOS = Set.of("CASA", "PASTURA", "BOSQUE", "MECANIZADA");

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaOutput> listar(String tipo) {
        String tipoNormalizado = normalizarTipoOpcional(tipo);
        List<Categoria> categorias = tipoNormalizado == null
                ? categoriaRepository.findByEstadoTrueOrderByTipoAscNombreAsc()
                : categoriaRepository.findByTipoAndEstadoTrueOrderByNombreAsc(tipoNormalizado);
        return categorias.stream().map(this::toOutput).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<CategoriaOutput> listarPaginado(int page, int size, String tipo, String filter) {
        String tipoNormalizado = normalizarTipoOpcional(tipo);
        String filtro = SearchNormalizer.normalizeFilter(filter);
        PageRequest pageRequest = PageRequest.of(page, size);
        if (filtro == null) {
            if (tipoNormalizado == null) {
                return new PageResponse<>(categoriaRepository.findAllByOrderByTipoAscNombreAsc(pageRequest).map(this::toOutput));
            }
            return new PageResponse<>(categoriaRepository.findByTipoOrderByNombreAsc(tipoNormalizado, pageRequest).map(this::toOutput));
        }
        return new PageResponse<>(categoriaRepository.search(tipoNormalizado, filtro, pageRequest).map(this::toOutput));
    }

    @Transactional(readOnly = true)
    public CategoriaOutput buscarPorId(Long id) {
        return toOutput(buscarEntidad(id));
    }

    @Transactional
    public CategoriaOutput registrar(CategoriaInput input) {
        Categoria categoria = new Categoria();
        aplicar(categoria, input);
        return toOutput(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaOutput actualizar(Long id, CategoriaInput input) {
        Categoria categoria = buscarEntidad(id);
        aplicar(categoria, input);
        return toOutput(categoriaRepository.save(categoria));
    }

    @Transactional
    public boolean eliminar(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new EntityNotFoundException("No se puede eliminar. Registro no encontrado con ID: " + id);
        }
        categoriaRepository.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public Categoria exigirCategoria(Long id, String tipoEsperado) {
        if (id == null) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        Categoria categoria = buscarEntidad(id);
        if (!tipoEsperado.equals(categoria.getTipo())) {
            throw new IllegalArgumentException("La categoría debe ser de tipo " + tipoEsperado);
        }
        if (!categoria.isEstado()) {
            throw new IllegalArgumentException("La categoría está inactiva");
        }
        return categoria;
    }

    CategoriaOutput toOutput(Categoria categoria) {
        if (categoria == null) {
            return null;
        }
        return CategoriaOutput.builder()
                .id_categoria(categoria.getId_categoria())
                .nombre(categoria.getNombre())
                .tipo(categoria.getTipo())
                .estado(categoria.isEstado())
                .build();
    }

    private Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro no encontrado con ID: " + id));
    }

    private void aplicar(Categoria categoria, CategoriaInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Los datos de la categoría son obligatorios");
        }
        String nombre = StringUtil.toUpperCase(input.nombre());
        if (StringUtil.isNullOrEmpty(nombre)) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio");
        }
        String tipo = normalizarTipo(input.tipo());
        categoriaRepository.findByTipoAndNombre(tipo, nombre)
                .filter(existente -> categoria.getId_categoria() == null
                        || !existente.getId_categoria().equals(categoria.getId_categoria()))
                .ifPresent(existente -> {
                    throw new IllegalArgumentException("Ya existe una categoría " + tipo + " llamada " + nombre);
                });
        categoria.setNombre(nombre);
        categoria.setTipo(tipo);
        categoria.setEstado(input.estado() == null || input.estado());
    }

    private static String normalizarTipo(String tipo) {
        String valor = tipo == null ? "" : tipo.trim().toUpperCase(Locale.ROOT);
        if (!TIPOS.contains(valor)) {
            throw new IllegalArgumentException("El tipo de categoría debe ser CASA, PASTURA, BOSQUE o MECANIZADA");
        }
        return valor;
    }

    private static String normalizarTipoOpcional(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return null;
        }
        return normalizarTipo(tipo);
    }
}
