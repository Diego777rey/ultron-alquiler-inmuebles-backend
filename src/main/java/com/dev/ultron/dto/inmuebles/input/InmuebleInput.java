package com.dev.ultron.dto.inmuebles.input;

import java.io.Serializable;
import java.math.BigDecimal;

public record InmuebleInput(
        String nombre,
        String ubicacion,
        String tipo,
        Boolean tieneCasa,
        Long idCategoriaCasa,
        BigDecimal precioCasa,
        BigDecimal hectareasTotales,
        Long idCategoriaMecanizada,
        BigDecimal hectareasMecanizada,
        BigDecimal precioMecanizada,
        Long idCategoriaPastura,
        BigDecimal hectareasPastura,
        BigDecimal precioPastura,
        Long idCategoriaBosque,
        BigDecimal hectareasBosque,
        String observaciones,
        Boolean estado) implements Serializable {
}
