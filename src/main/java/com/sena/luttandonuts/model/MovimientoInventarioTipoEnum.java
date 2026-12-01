package com.sena.luttandonuts.model;

public enum MovimientoInventarioTipoEnum {
	ENTRADA("Entrada"), SALIDA("Salida"), AJUSTE("Ajuste"), PERDIDA("Perdida");

	public final String valor;

	MovimientoInventarioTipoEnum(String valor) {
		this.valor = valor;
	}
}
