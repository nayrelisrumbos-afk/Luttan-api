package com.sena.luttandonuts.model;

public enum UsuarioEstadoEnum {
	ACTIVO("Activo"), INACTIVO("Inactivo");

	public final String valor;

	UsuarioEstadoEnum(String valor) {
		this.valor = valor;
	}
}
