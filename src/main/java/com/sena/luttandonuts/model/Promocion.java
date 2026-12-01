package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "promocion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Promocion {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_promocion")
	private Integer id_promocion;
	@Column(name = "nombre", nullable = false)
	private String nombre;
	@Column(name = "descripcion")
	private String descripcion;
	@Column(name = "descuento", nullable = false)
	private BigDecimal descuento;
	@Column(name = "fecha_inicio", nullable = false)
	private LocalDate fechaInicio;
	@Column(name = "fecha_fin", nullable = false)
	private LocalDate fechaFin;
	@Convert(converter = PromocionEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private PromocionEstadoEnum estado;
}
