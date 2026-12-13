package com.dev.ultron.dto.inmuebles.output;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import com.dev.ultron.dto.personas.output.ClienteOutput;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlquilerOutput implements Serializable {
    private Long id_alquiler;
    private Long idInmueble;
    private String inmuebleNombre;
    private String parte;
    private ClienteOutput cliente;
    private String fechaInicio;
    private BigDecimal precio;
    private String periodicidad;
    private Integer cantidadInquilinos;
    private Integer mesesPagados;
    private String estado;
    private String fechaFin;
    private List<InquilinoOutput> inquilinos;
}
