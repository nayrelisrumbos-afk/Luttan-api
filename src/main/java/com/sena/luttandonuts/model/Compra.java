package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "compra")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Compra {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idCompra")
	private Integer idCompra;
	@Column(name = "fecha", nullable = false)
	private LocalDateTime fecha;
	@Column(name = "total", nullable = false)
	private BigDecimal total;
	@Convert(converter = CompraEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private CompraEstadoEnum estado;
	@Column(name = "idProveedor", nullable = false)
	private Integer idProveedor;
	@Column(name = "idUsuario")
	private Integer idUsuario;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idProveedor", insertable = false, updatable = false)
	private Proveedor proveedor;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idUsuario", insertable = false, updatable = false)
	private Usuario usuario;
}
