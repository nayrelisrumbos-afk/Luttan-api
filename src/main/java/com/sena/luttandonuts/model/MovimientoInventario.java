package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "movimiento_inventario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoInventario {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idMovimiento")
	private Integer idMovimiento;
	@Column(name = "fecha", nullable = false)
	private LocalDateTime fecha;
	@Convert(converter = MovimientoInventarioTipoEnumConverter.class)
	@Column(name = "tipo", nullable = false)
	private MovimientoInventarioTipoEnum tipo;
	@Column(name = "cantidad", nullable = false)
	private BigDecimal cantidad;
	@Column(name = "stock_anterior", nullable = false)
	private BigDecimal stockAnterior;
	@Column(name = "stock_nuevo", nullable = false)
	private BigDecimal stockNuevo;
	@Column(name = "motivo")
	private String motivo;
	@Column(name = "idProducto")
	private Integer idProducto;
	@Column(name = "idMateriaPrima")
	private Integer idMateriaPrima;
	@Column(name = "idUsuario")
	private Integer idUsuario;
	@Column(name = "idPedido")
	private Integer idPedido;
	@Column(name = "idCompra")
	private Integer idCompra;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idProducto", insertable = false, updatable = false)
	private Producto producto;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idMateriaPrima", insertable = false, updatable = false)
	private MateriaPrima materiaprima;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idUsuario", insertable = false, updatable = false)
	private Usuario usuario;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idPedido", insertable = false, updatable = false)
	private Pedido pedido;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idCompra", insertable = false, updatable = false)
	private Compra compra;
}
