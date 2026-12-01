package com.sena.luttandonuts.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "detallepedido")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetallePedido {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idDetallePedido")
	private Integer idDetallePedido;
	@Column(name = "idPedido", nullable = false)
	private Integer idPedido;
	@Column(name = "idProducto", nullable = false)
	private Integer idProducto;
	@Convert(converter = DetallePedidoPresentacionEnumConverter.class)
	@Column(name = "presentacion", nullable = false)
	private DetallePedidoPresentacionEnum presentacion;
	@Column(name = "cantidad", nullable = false)
	private Integer cantidad;
	@Column(name = "precio", nullable = false)
	private BigDecimal precio;
	@Column(name = "subtotal", nullable = false)
	private BigDecimal subtotal;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idPedido", insertable = false, updatable = false)
	private Pedido pedido;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idProducto", insertable = false, updatable = false)
	private Producto producto;
}
