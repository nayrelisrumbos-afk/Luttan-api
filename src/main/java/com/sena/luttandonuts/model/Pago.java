package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "pago")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pago {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idPago")
	private Integer idPago;
	@Column(name = "idPedido", nullable = false)
	private Integer idPedido;
	@Column(name = "idCaja")
	private Integer idCaja;
	@Convert(converter = PagoMetodoPagoEnumConverter.class)
	@Column(name = "metodo_pago", nullable = false)
	private PagoMetodoPagoEnum metodoPago;
	@Column(name = "valor_pagado", nullable = false)
	private BigDecimal valorPagado;
	@Column(name = "cambio", nullable = false)
	private BigDecimal cambio;
	@Column(name = "fecha_pago", nullable = false)
	private LocalDateTime fechaPago;
	@Convert(converter = PagoEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private PagoEstadoEnum estado;
	@Column(name = "referencia")
	private String referencia;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idPedido", insertable = false, updatable = false)
	private Pedido pedido;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idCaja", insertable = false, updatable = false)
	private Caja caja;
}
