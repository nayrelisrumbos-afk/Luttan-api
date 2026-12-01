package com.sena.luttandonuts.model;

public enum PagoEstadoEnum {
	REGISTRADO("Registrado"), ANULADO("Anulado");

	public final String valor;

	PagoEstadoEnum(String valor) {
		this.valor = valor;
	}
}
