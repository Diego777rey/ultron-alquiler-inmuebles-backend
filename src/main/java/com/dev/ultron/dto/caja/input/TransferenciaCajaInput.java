package com.dev.ultron.dto.caja.input;

import java.io.Serializable;
import java.math.BigDecimal;

public record TransferenciaCajaInput(
        Long idCajaOrigen,
        Long idCajaDestino,
        BigDecimal monto,
        String motivo) implements Serializable {
}
