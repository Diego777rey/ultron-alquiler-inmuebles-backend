package com.dev.ultron.dto.caja.input;

import java.io.Serializable;
import java.math.BigDecimal;

public record MovimientoCajaInput(
        Long idCaja,
        BigDecimal monto,
        String motivo) implements Serializable {
}
