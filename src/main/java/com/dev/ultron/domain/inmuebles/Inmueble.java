package com.dev.ultron.domain.inmuebles;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "inmueble", schema = "inmuebles")
public class Inmueble implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_inmueble;

    private String nombre;
    private String ubicacion;
    private String tipo;
    private boolean tieneCasa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria_casa")
    private Categoria categoriaCasa;

    private BigDecimal precioCasa;
    private BigDecimal hectareasTotales;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria_mecanizada")
    private Categoria categoriaMecanizada;

    private BigDecimal hectareasMecanizada;
    private BigDecimal precioMecanizada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria_pastura")
    private Categoria categoriaPastura;

    private BigDecimal hectareasPastura;
    private BigDecimal precioPastura;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria_bosque")
    private Categoria categoriaBosque;

    private BigDecimal hectareasBosque;
    private String observaciones;
    private boolean estado;
}
