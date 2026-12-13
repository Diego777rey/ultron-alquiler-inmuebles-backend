package com.dev.ultron.dto.inmuebles.output;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CobroOutput implements Serializable {
    private Long id_cobro;
    private Long idCliente;
    private Long idCaja;
    private String fecha;
    private BigDecimal monto;
    private List<DeudaOutput> deudas;
}
