package com.dev.ultron.dto.inmuebles.output;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeudaOutput implements Serializable {
    private Long id_deuda;
    private Long idAlquiler;
    private String inmuebleNombre;
    private String parte;
    private String periodo;
    private BigDecimal monto;
    private BigDecimal tarifa;
    private String mesInicio;
    private Integer mesesPagados;
    private String periodicidad;
    private String estado;
}
