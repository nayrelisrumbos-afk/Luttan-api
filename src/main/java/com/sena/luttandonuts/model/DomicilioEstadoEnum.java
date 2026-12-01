package com.sena.luttandonuts.model;

public enum DomicilioEstadoEnum {
	PENDIENTE("Pendiente"), EN_CAMINO("En camino"), ENTREGADO("Entregado"), CANCELADO("Cancelado");

	public final String valor;

	DomicilioEstadoEnum(String valor) {
		this.valor = valor;
	}
}
