package com.dev.ultron.dto.personas.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropietarioOutput implements Serializable {
    private Long id_propietario;
    private PersonaOutput persona;
    private String ruc;
    private String tipoPropietario;
    private String observaciones;
    private Boolean estado;
    private UsuarioResumenOutput usuario;
}
