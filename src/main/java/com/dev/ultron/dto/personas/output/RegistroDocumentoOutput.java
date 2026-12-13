package com.dev.ultron.dto.personas.output;

import com.dev.ultron.dto.compras.output.ProveedorOutput;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resultado de buscar un documento en la base: la persona compartida
 * y los roles en los que ya está registrada.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroDocumentoOutput {
    private PersonaOutput persona;
    private ClienteOutput cliente;
    private FuncionarioOutput funcionario;
    private PropietarioOutput propietario;
    private ProveedorOutput proveedor;
}
