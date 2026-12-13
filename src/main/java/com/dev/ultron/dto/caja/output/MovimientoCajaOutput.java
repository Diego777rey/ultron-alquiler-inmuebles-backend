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
public class MovimientoCajaOutput implements Serializable {
    private Long id_movimiento;
    private Long idCaja;
    private String cajaNombre;
    private String tipo;
    private BigDecimal monto;
    private BigDecimal saldoAnterior;
    private BigDecimal saldoPosterior;
    private String motivo;
    private Long idCobro;
    private Long idCajaContraparte;
    private String cajaContraparteNombre;
    private Long idTransferencia;
    private String fecha;
}
