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
public class InmuebleOutput implements Serializable {
    private Long id_inmueble;
    private String nombre;
    private String ubicacion;
    private String tipo;
    private Boolean tieneCasa;
    private CategoriaOutput categoriaCasa;
    private BigDecimal precioCasa;
    private BigDecimal hectareasTotales;
    private CategoriaOutput categoriaMecanizada;
    private BigDecimal hectareasMecanizada;
    private BigDecimal precioMecanizada;
    private CategoriaOutput categoriaPastura;
    private BigDecimal hectareasPastura;
    private BigDecimal precioPastura;
    private CategoriaOutput categoriaBosque;
    private BigDecimal hectareasBosque;
    private String observaciones;
    private Boolean estado;
    private Boolean alquilado;
    private Boolean casaAlquilada;
    private Boolean pasturaAlquilada;
    private Boolean mecanizadaAlquilada;
    private Integer cantidadInquilinosCasa;
    private List<AlquilerOutput> alquileres;
}
