package com.dev.ultron.dto.personas.input;

import java.io.Serializable;

public record PropietarioInput(
        PersonaInput persona,
        String ruc,
        String tipoPropietario,
        String observaciones,
        Boolean estado) implements Serializable {
}
