package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "pedido")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idPedido")
	private Integer idPedido;
	@Column(name = "fecha", nullable = false)
	private LocalDateTime fecha;
	@Convert(converter = PedidoTipoPedidoEnumConverter.class)
	@Column(name = "tipo_pedido", nullable = false)
	private PedidoTipoPedidoEnum tipoPedido;
	@Convert(converter = PedidoEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private PedidoEstadoEnum estado;
	@Column(name = "observaciones")
	private String observaciones;
	@Column(name = "total", nullable = false)
	private BigDecimal total;
	@Column(name = "idUsuario")
	private Integer idUsuario;
	@Column(name = "idCliente")
	private Integer idCliente;
	@Column(name = "idMesa")
	private Integer idMesa;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idUsuario", insertable = false, updatable = false)
	private Usuario usuario;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idCliente", insertable = false, updatable = false)
	private Cliente cliente;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idMesa", insertable = false, updatable = false)
	private Mesa mesa;
}
