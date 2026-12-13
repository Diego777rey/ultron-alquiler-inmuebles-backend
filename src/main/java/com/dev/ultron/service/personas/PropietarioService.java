package com.dev.ultron.service.personas;

import com.dev.ultron.domain.personas.Persona;
import com.dev.ultron.domain.personas.Propietario;
import com.dev.ultron.domain.personas.Usuario;
import com.dev.ultron.dto.personas.input.PropietarioInput;
import com.dev.ultron.dto.personas.mapper.PersonaMapper;
import com.dev.ultron.dto.personas.mapper.PropietarioMapper;
import com.dev.ultron.dto.personas.output.PropietarioOutput;
import com.dev.ultron.dto.personas.output.UsuarioResumenOutput;
import com.dev.ultron.generic.GenericCrudService;
import com.dev.ultron.generic.SearchNormalizer;
import com.dev.ultron.repository.personas.PropietarioRepository;
import com.dev.ultron.repository.personas.UsuarioRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PropietarioService extends GenericCrudService<Propietario, Long> {

    private final PropietarioRepository propietarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final PersonaService personaService;
    private final PersonaMapper personaMapper;
    private final PropietarioMapper propietarioMapper;

    public PropietarioService(PropietarioRepository propietarioRepository,
                              UsuarioRepository usuarioRepository,
                              PersonaService personaService,
                              PersonaMapper personaMapper,
                              PropietarioMapper propietarioMapper) {
        this.propietarioRepository = propietarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.personaService = personaService;
        this.personaMapper = personaMapper;
        this.propietarioMapper = propietarioMapper;
    }

    @Override
    protected JpaRepository<Propietario, Long> getRepository() {
        return propietarioRepository;
    }

    @Override
    protected void validarAntesDeGuardar(Propietario propietario) {
        if (propietario.getPersona() == null) {
            throw new IllegalArgumentException("Los datos de persona son obligatorios para el propietario");
        }
    }

    @Transactional
    public PropietarioOutput registrarPropietario(PropietarioInput input) {
        String documento = input.persona().documento();
        if (buscarEntidadPorDocumento(documento).isPresent()) {
            throw new IllegalArgumentException("Ya existe un propietario registrado con el documento " + documento.trim());
        }
        Persona persona = personaService.reutilizarOCrear(input.persona());
        Propietario propietario = propietarioMapper.toEntity(input, persona);
        propietario = guardar(propietario);
        return conUsuario(propietarioMapper.toOutput(propietario));
    }

    @Transactional
    public PropietarioOutput actualizarPropietario(Long id, PropietarioInput input) {
        Propietario propietario = buscarPorIdOrThrow(id);
        personaMapper.updateEntity(propietario.getPersona(), input.persona());
        personaService.actualizar(propietario.getPersona());
        propietarioMapper.updateEntity(propietario, input);
        propietario = actualizar(propietario);
        return conUsuario(propietarioMapper.toOutput(propietario));
    }

    @Transactional(readOnly = true)
    public List<PropietarioOutput> listarTodosPropietarios() {
        return propietarioRepository.findRecientes(org.springframework.data.domain.Pageable.unpaged()).stream()
                .map(propietarioMapper::toOutput)
                .map(this::conUsuario)
                .toList();
    }

    @Transactional(readOnly = true)
    public com.dev.ultron.generic.PageResponse<PropietarioOutput> listarPropietariosPaginado(int page, int size, String filter) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(page, size);
        org.springframework.data.domain.Page<Propietario> pagina;
        if (filter != null && !filter.trim().isEmpty()) {
            pagina = propietarioRepository.search(SearchNormalizer.normalizeFilter(filtroDocumento(filter)), pageRequest);
        } else {
            pagina = propietarioRepository.findRecientes(pageRequest);
        }
        return new com.dev.ultron.generic.PageResponse<>(
                pagina.map(propietarioMapper::toOutput).map(this::conUsuario)
        );
    }

    @Transactional(readOnly = true)
    public PropietarioOutput buscarPropietarioPorId(Long id) {
        Propietario propietario = propietarioRepository.findConPersona(id)
                .orElseThrow(() -> new com.dev.ultron.generic.EntityNotFoundException(
                        "Registro no encontrado con ID: " + id));
        return conUsuario(propietarioMapper.toOutput(propietario));
    }

    @Transactional(readOnly = true)
    public PropietarioOutput buscarPropietarioPorDocumento(String documento) {
        return buscarEntidadPorDocumento(documento)
                .map(propietarioMapper::toOutput)
                .map(this::conUsuario)
                .orElse(null);
    }

    @Transactional
    public boolean eliminarPropietario(Long id) {
        if (usuarioRepository.existsByPropietarioId(id)) {
            throw new IllegalArgumentException("No se puede eliminar el propietario porque tiene un usuario asignado");
        }
        eliminarPorId(id);
        return true;
    }

    private PropietarioOutput conUsuario(PropietarioOutput output) {
        if (output == null || output.getId_propietario() == null) {
            return output;
        }
        usuarioRepository.findByPropietarioId(output.getId_propietario()).ifPresent(usuario ->
                output.setUsuario(resumen(usuario)));
        return output;
    }

    private static UsuarioResumenOutput resumen(Usuario usuario) {
        return UsuarioResumenOutput.builder()
                .id(usuario.getId())
                .username(usuario.getUsername())
                .email(usuario.getEmail())
                .activo(usuario.getActivo())
                .build();
    }

    private static String filtroDocumento(String filter) {
        String trimmed = filter.trim();
        if (!trimmed.matches("^[\\d.\\s]+(-\\d)?$")) {
            return filter;
        }
        return trimmed.replaceAll("[\\s.]", "").replaceFirst("-\\d$", "");
    }

    @Transactional(readOnly = true)
    public Optional<Propietario> buscarEntidadPorDocumento(String documento) {
        String normalizado = SearchNormalizer.normalize(documento);
        if (normalizado == null) {
            return Optional.empty();
        }
        normalizado = normalizado.replaceAll("[\\s.]", "");
        String base = normalizado.replaceFirst("-\\d$", "");
        return propietarioRepository
                .buscarPorDocumentoORuc(List.of(normalizado, base), base + "-_")
                .stream()
                .findFirst();
    }
}
