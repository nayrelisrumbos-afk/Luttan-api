package com.sena.luttandonuts.model;

public enum ProveedorEstadoEnum {
	ACTIVO("Activo"), INACTIVO("Inactivo");

	public final String valor;

	ProveedorEstadoEnum(String valor) {
		this.valor = valor;
	}
}
