package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "gasto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Gasto {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idGasto")
	private Integer idGasto;
	@Column(name = "descripcion", nullable = false)
	private String descripcion;
	@Column(name = "valor", nullable = false)
	private BigDecimal valor;
	@Column(name = "fecha", nullable = false)
	private LocalDateTime fecha;
	@Column(name = "tipo", nullable = false)
	private String tipo;
	@Column(name = "idDetalleCompra")
	private Integer idDetalleCompra;
	@Column(name = "idUsuario", nullable = false)
	private Integer idUsuario;
	@Column(name = "idCaja")
	private Integer idCaja;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idDetalleCompra", insertable = false, updatable = false)
	private DetalleCompra detallecompra;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idUsuario", insertable = false, updatable = false)
	private Usuario usuario;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idCaja", insertable = false, updatable = false)
	private Caja caja;
}
