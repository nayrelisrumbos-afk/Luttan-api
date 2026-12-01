package com.sena.luttandonuts.model;

public enum CategoriaProductoEstadoEnum {
	ACTIVA("Activa"), INACTIVA("Inactiva");

	public final String valor;

	CategoriaProductoEstadoEnum(String valor) {
		this.valor = valor;
	}
}
