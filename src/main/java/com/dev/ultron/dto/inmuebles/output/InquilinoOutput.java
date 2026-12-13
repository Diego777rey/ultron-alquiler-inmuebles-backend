package com.dev.ultron.dto.inmuebles.output;

import java.io.Serializable;

import com.dev.ultron.dto.personas.output.ClienteOutput;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InquilinoOutput implements Serializable {
    private Long id_inquilino;
    private Long idAlquiler;
    private String inmuebleNombre;
    private String parte;
    private ClienteOutput cliente;
}
