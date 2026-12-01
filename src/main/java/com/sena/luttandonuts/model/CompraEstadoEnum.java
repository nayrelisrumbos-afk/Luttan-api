package com.sena.luttandonuts.model;

public enum CompraEstadoEnum {
	REGISTRADA("Registrada"), ANULADA("Anulada");

	public final String valor;

	CompraEstadoEnum(String valor) {
		this.valor = valor;
	}
}
