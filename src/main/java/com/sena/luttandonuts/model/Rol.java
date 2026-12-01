package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rol")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Rol {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idRol")
	private Integer idRol;
	@Column(name = "nombre_rol", nullable = false)
	private String nombreRol;
	@Column(name = "descripcion")
	private String descripcion;
}
