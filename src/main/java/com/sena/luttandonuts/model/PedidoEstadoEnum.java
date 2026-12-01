package com.sena.luttandonuts.model;

public enum PedidoEstadoEnum {
	PENDIENTE("Pendiente"), PREPARANDO("Preparando"), LISTO("Listo"), ENTREGADO("Entregado"), CANCELADO("Cancelado");

	public final String valor;

	PedidoEstadoEnum(String valor) {
		this.valor = valor;
	}
}
