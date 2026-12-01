package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "domicilio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Domicilio {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idDomicilio")
	private Integer idDomicilio;
	@Column(name = "idPedido", nullable = false)
	private Integer idPedido;
	@Column(name = "destinatario")
	private String destinatario;
	@Column(name = "direccion", nullable = false)
	private String direccion;
	@Column(name = "referencia_direccion")
	private String referenciaDireccion;
	@Column(name = "telefono", nullable = false)
	private String telefono;
	@Column(name = "fecha_entrega")
	private LocalDateTime fechaEntrega;
	@Column(name = "costo_envio", nullable = false)
	private BigDecimal costoEnvio;
	@Convert(converter = DomicilioEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private DomicilioEstadoEnum estado;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idPedido", insertable = false, updatable = false)
	private Pedido pedido;
}
