package com.sena.luttandonuts.model;

public enum ClienteTipoClienteEnum {
	NORMAL("Normal"), CORPORATIVO("Corporativo");

	public final String valor;

	ClienteTipoClienteEnum(String valor) {
		this.valor = valor;
	}
}
