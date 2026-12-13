package com.dev.ultron.service.personas;

import com.dev.ultron.domain.personas.Persona;
import com.dev.ultron.dto.compras.output.ProveedorOutput;
import com.dev.ultron.dto.personas.mapper.ClienteMapper;
import com.dev.ultron.dto.personas.mapper.FuncionarioMapper;
import com.dev.ultron.dto.personas.mapper.PersonaMapper;
import com.dev.ultron.dto.personas.mapper.PropietarioMapper;
import com.dev.ultron.dto.personas.output.ClienteOutput;
import com.dev.ultron.dto.personas.output.FuncionarioOutput;
import com.dev.ultron.dto.personas.output.PropietarioOutput;
import com.dev.ultron.dto.personas.output.RegistroDocumentoOutput;
import com.dev.ultron.generic.SearchNormalizer;
import com.dev.ultron.repository.personas.FuncionarioRepository;
import com.dev.ultron.service.compras.ProveedorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Busca un documento en la base y devuelve la persona compartida
 * junto con los roles ya registrados (cliente, funcionario, propietario, proveedor).
 */
@Service
public class RegistroDocumentoService {

    private final PersonaService personaService;
    private final PersonaMapper personaMapper;
    private final ClienteService clienteService;
    private final ClienteMapper clienteMapper;
    private final FuncionarioRepository funcionarioRepository;
    private final FuncionarioMapper funcionarioMapper;
    private final PropietarioService propietarioService;
    private final PropietarioMapper propietarioMapper;
    private final ProveedorService proveedorService;

    public RegistroDocumentoService(PersonaService personaService,
                                    PersonaMapper personaMapper,
                                    ClienteService clienteService,
                                    ClienteMapper clienteMapper,
                                    FuncionarioRepository funcionarioRepository,
                                    FuncionarioMapper funcionarioMapper,
                                    PropietarioService propietarioService,
                                    PropietarioMapper propietarioMapper,
                                    ProveedorService proveedorService) {
        this.personaService = personaService;
        this.personaMapper = personaMapper;
        this.clienteService = clienteService;
        this.clienteMapper = clienteMapper;
        this.funcionarioRepository = funcionarioRepository;
        this.funcionarioMapper = funcionarioMapper;
        this.propietarioService = propietarioService;
        this.propietarioMapper = propietarioMapper;
        this.proveedorService = proveedorService;
    }

    @Transactional(readOnly = true)
    public RegistroDocumentoOutput buscar(String documento) {
        String base = SearchNormalizer.documentoBase(documento);
        if (base == null) {
            return null;
        }

        Persona persona = personaService.buscarPorDocumento(documento).orElse(null);
        ClienteOutput cliente = clienteService.buscarEntidadPorDocumento(documento)
                .map(clienteMapper::toOutput)
                .orElse(null);
        FuncionarioOutput funcionario = funcionarioRepository.findByPersonaDocumento(base)
                .map(funcionarioMapper::toOutput)
                .orElse(null);
        PropietarioOutput propietario = propietarioService.buscarEntidadPorDocumento(documento)
                .map(propietarioMapper::toOutput)
                .orElse(null);
        ProveedorOutput proveedor = proveedorService.buscarPorRuc(documento);

        if (persona == null && cliente == null && funcionario == null && propietario == null && proveedor == null) {
            return null;
        }

        if (persona == null) {
            if (cliente != null) {
                persona = personaService.buscarPorDocumento(cliente.getPersona().getDocumento()).orElse(null);
            } else if (funcionario != null) {
                persona = personaService.buscarPorDocumento(funcionario.getPersona().getDocumento()).orElse(null);
            } else if (propietario != null) {
                persona = personaService.buscarPorDocumento(propietario.getPersona().getDocumento()).orElse(null);
            }
        }

        return RegistroDocumentoOutput.builder()
                .persona(persona == null ? null : personaMapper.toOutput(persona))
                .cliente(cliente)
                .funcionario(funcionario)
                .propietario(propietario)
                .proveedor(proveedor)
                .build();
    }
}
