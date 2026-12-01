package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "proveedor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Proveedor {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idProveedor")
	private Integer idProveedor;
	@Column(name = "nombre", nullable = false)
	private String nombre;
	@Column(name = "telefono")
	private String telefono;
	@Column(name = "correo")
	private String correo;
	@Column(name = "direccion")
	private String direccion;
	@Convert(converter = ProveedorEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private ProveedorEstadoEnum estado;
}
