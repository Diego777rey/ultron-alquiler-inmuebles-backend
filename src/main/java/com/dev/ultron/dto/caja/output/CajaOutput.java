package com.dev.ultron.dto.caja.output;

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
public class CajaOutput implements Serializable {
    private Long id_caja;
    private String nombre;
    private BigDecimal saldo;
    private Boolean estado;
    private String fechaCreacion;
}
