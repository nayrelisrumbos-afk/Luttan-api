package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mesa")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Mesa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idMesa")
	private Integer idMesa;
	@Column(name = "numero", nullable = false)
	private Integer numero;
	@Column(name = "capacidad", nullable = false)
	private Integer capacidad;
	@Convert(converter = MesaEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private MesaEstadoEnum estado;
}
