package com.dev.ultron.dto.inmuebles.input;

import java.io.Serializable;

public record CategoriaInput(
        String nombre,
        String tipo,
        Boolean estado) implements Serializable {
}
