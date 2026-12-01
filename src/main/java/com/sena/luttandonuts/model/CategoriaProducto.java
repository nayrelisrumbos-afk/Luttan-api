package com.sena.luttandonuts.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categoria_producto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaProducto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idCategoria")
	private Integer idCategoria;
	@Column(name = "nombre", nullable = false)
	private String nombre;
	@Column(name = "descripcion")
	private String descripcion;
	@Convert(converter = CategoriaProductoEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private CategoriaProductoEstadoEnum estado;
}
