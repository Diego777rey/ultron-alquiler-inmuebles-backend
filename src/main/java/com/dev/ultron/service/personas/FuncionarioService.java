package com.dev.ultron.service.personas;

import com.dev.ultron.domain.personas.Funcionario;
import com.dev.ultron.domain.personas.Persona;
import com.dev.ultron.domain.personas.Usuario;
import com.dev.ultron.dto.personas.input.FuncionarioInput;
import com.dev.ultron.dto.personas.mapper.FuncionarioMapper;
import com.dev.ultron.dto.personas.mapper.PersonaMapper;
import com.dev.ultron.dto.personas.output.FuncionarioOutput;
import com.dev.ultron.dto.personas.output.UsuarioResumenOutput;
import com.dev.ultron.generic.GenericCrudService;
import com.dev.ultron.generic.SearchNormalizer;
import com.dev.ultron.repository.personas.FuncionarioRepository;
import com.dev.ultron.repository.personas.UsuarioRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de Funcionario que extiende el CRUD genérico.
 * Gestiona la lógica de negocio de funcionarios, incluyendo la creación
 * de la persona asociada de forma transaccional.
 */
@Service
public class FuncionarioService extends GenericCrudService<Funcionario, Long> {

    private final FuncionarioRepository funcionarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final PersonaService personaService;
    private final ClienteService clienteService;
    private final PersonaMapper personaMapper;
    private final FuncionarioMapper funcionarioMapper;

    public FuncionarioService(FuncionarioRepository funcionarioRepository,
                              UsuarioRepository usuarioRepository,
                              PersonaService personaService,
                              ClienteService clienteService,
                              PersonaMapper personaMapper,
                              FuncionarioMapper funcionarioMapper) {
        this.funcionarioRepository = funcionarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.personaService = personaService;
        this.clienteService = clienteService;
        this.personaMapper = personaMapper;
        this.funcionarioMapper = funcionarioMapper;
    }

    @Override
    protected JpaRepository<Funcionario, Long> getRepository() {
        return funcionarioRepository;
    }

    @Override
    protected void validarAntesDeGuardar(Funcionario funcionario) {
        if (funcionario.getPersona() == null) {
            throw new IllegalArgumentException("Los datos de persona son obligatorios para el funcionario");
        }
    }

    /**
     * Registra un nuevo funcionario. Reutiliza la persona si ya existe por documento,
     * y crea un registro de cliente automático si no existe.
     */
    @Transactional
    public FuncionarioOutput registrarFuncionario(FuncionarioInput input) {
        String documento = input.persona().documento();
        if (funcionarioRepository.existsByPersonaDocumento(SearchNormalizer.documentoBase(documento))) {
            throw new IllegalArgumentException("Ya existe un funcionario registrado con el documento " + documento.trim());
        }
        Persona persona = personaService.reutilizarOCrear(input.persona());

        Funcionario funcionario = funcionarioMapper.toEntity(input, persona);
        normalizarTipoContrato(funcionario);
        funcionario = guardar(funcionario);

        clienteService.crearClienteAutomaticoSiNoExiste(persona);

        return conUsuario(funcionarioMapper.toOutput(funcionario));
    }

    /**
     * Actualiza un funcionario existente y sus datos de persona.
     */
    @Transactional
    public FuncionarioOutput actualizarFuncionario(Long id, FuncionarioInput input) {
        Funcionario funcionario = buscarPorIdOrThrow(id);

        // Actualizar datos de persona
        personaMapper.updateEntity(funcionario.getPersona(), input.persona());
        personaService.actualizar(funcionario.getPersona());

        // Actualizar datos de funcionario
        funcionarioMapper.updateEntity(funcionario, input);
        normalizarTipoContrato(funcionario);
        funcionario = actualizar(funcionario);

        return conUsuario(funcionarioMapper.toOutput(funcionario));
    }

    /**
     * Lista todos los funcionarios como output DTOs.
     */
    @Transactional(readOnly = true)
    public List<FuncionarioOutput> listarTodosFuncionarios() {
        return funcionarioRepository.findRecientes(org.springframework.data.domain.Pageable.unpaged()).stream()
                .map(funcionarioMapper::toOutput)
                .map(this::conUsuario)
                .toList();
    }

    @Transactional(readOnly = true)
    public com.dev.ultron.generic.PageResponse<FuncionarioOutput> listarFuncionariosPaginado(int page, int size, String filter) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(page, size);
        org.springframework.data.domain.Page<Funcionario> pagina;
        
        if (filter != null && !filter.trim().isEmpty()) {
            pagina = funcionarioRepository.search(SearchNormalizer.normalizeFilter(filter), pageRequest);
        } else {
            pagina = funcionarioRepository.findRecientes(pageRequest);
        }

        return new com.dev.ultron.generic.PageResponse<>(
            pagina.map(funcionarioMapper::toOutput).map(this::conUsuario)
        );
    }

    /**
     * Busca un funcionario por ID y retorna como output DTO.
     */
    @Transactional(readOnly = true)
    public FuncionarioOutput buscarFuncionarioPorId(Long id) {
        Funcionario funcionario = funcionarioRepository.findConPersona(id)
                .orElseThrow(() -> new com.dev.ultron.generic.EntityNotFoundException(
                        "Registro no encontrado con ID: " + id));
        return conUsuario(funcionarioMapper.toOutput(funcionario));
    }

    /**
     * Elimina un funcionario por su ID.
     * No elimina la persona asociada para mantener integridad referencial.
     */
    @Transactional
    public boolean eliminarFuncionario(Long id) {
        if (usuarioRepository.existsByFuncionarioId(id)) {
            throw new IllegalArgumentException("No se puede eliminar el funcionario porque tiene un usuario asignado");
        }
        eliminarPorId(id);
        return true;
    }

    @Transactional(readOnly = true)
    public FuncionarioOutput buscarFuncionarioPorDocumento(String documento) {
        String base = SearchNormalizer.documentoBase(documento);
        if (base == null) {
            return null;
        }
        return funcionarioRepository.findByPersonaDocumento(base)
                .map(funcionarioMapper::toOutput)
                .map(this::conUsuario)
                .orElse(null);
    }

    private static void normalizarTipoContrato(Funcionario funcionario) {
        String tipo = funcionario.getTipoContrato();
        if (tipo == null || tipo.isBlank()) {
            funcionario.setTipoContrato("CONTRATADO");
            return;
        }
        String normalizado = tipo.trim().toUpperCase();
        if (!"CONTRATADO".equals(normalizado) && !"DIARISTA".equals(normalizado)) {
            throw new IllegalArgumentException("El funcionario debe ser contratado o diarista");
        }
        funcionario.setTipoContrato(normalizado);
    }

    private FuncionarioOutput conUsuario(FuncionarioOutput output) {
        if (output == null || output.getId_funcionario() == null) {
            return output;
        }
        usuarioRepository.findByFuncionarioId(output.getId_funcionario()).ifPresent(usuario ->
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
}
