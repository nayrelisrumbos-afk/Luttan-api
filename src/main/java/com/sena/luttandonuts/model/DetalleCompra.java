package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detallecompra")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleCompra {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idDetalleCompra")
	private Integer idDetalleCompra;
	@Column(name = "idCompra", nullable = false)
	private Integer idCompra;
	@Column(name = "idMateriaPrima", nullable = false)
	private Integer idMateriaPrima;
	@Column(name = "cantidad", nullable = false)
	private BigDecimal cantidad;
	@Column(name = "precio_unitario", nullable = false)
	private BigDecimal precioUnitario;
	@Column(name = "subtotal", nullable = false)
	private BigDecimal subtotal;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idCompra", insertable = false, updatable = false)
	private Compra compra;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idMateriaPrima", insertable = false, updatable = false)
	private MateriaPrima materiaprima;
}
