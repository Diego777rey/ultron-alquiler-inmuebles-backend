package com.dev.ultron.dto.inmuebles.input;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public record AlquilerInput(
        Long idInmueble,
        String parte,
        Long idCliente,
        String fechaInicio,
        String periodicidad,
        BigDecimal precio,
        List<Long> idsInquilinos) implements Serializable {
}
