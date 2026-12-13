package com.dev.ultron.dto.caja.input;

import java.io.Serializable;

public record CajaInput(String nombre, Boolean estado) implements Serializable {
}
