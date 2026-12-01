package com.sena.luttandonuts.model;

public enum ProductoEstadoEnum {
	DISPONIBLE("Disponible"), AGOTADO("Agotado"), INACTIVO("Inactivo");

	public final String valor;

	ProductoEstadoEnum(String valor) {
		this.valor = valor;
	}
}
