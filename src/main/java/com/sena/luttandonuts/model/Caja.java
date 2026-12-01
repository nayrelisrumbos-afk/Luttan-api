package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "caja")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Caja {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idCaja")
	private Integer idCaja;
	@Column(name = "fecha_apertura", nullable = false)
	private LocalDateTime fechaApertura;
	@Column(name = "fecha_cierre")
	private LocalDateTime fechaCierre;
	@Column(name = "dinero_base", nullable = false)
	private BigDecimal dineroBase;
	@Column(name = "total_ingresos", nullable = false)
	private BigDecimal totalIngresos;
	@Column(name = "total_egresos", nullable = false)
	private BigDecimal totalEgresos;
	@Column(name = "total_final")
	private BigDecimal totalFinal;
	@Convert(converter = CajaEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private CajaEstadoEnum estado;
	@Column(name = "idUsuario", nullable = false)
	private Integer idUsuario;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idUsuario", insertable = false, updatable = false)
	private Usuario usuario;
}
