package com.dev.ultron.dto.inmuebles.output;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaOutput implements Serializable {
    private Long id_categoria;
    private String nombre;
    private String tipo;
    private Boolean estado;
}
