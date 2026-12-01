package com.sena.luttandonuts.model;

public enum CajaEstadoEnum {
	ABIERTA("Abierta"), CERRADA("Cerrada");

	public final String valor;

	CajaEstadoEnum(String valor) {
		this.valor = valor;
	}
}
