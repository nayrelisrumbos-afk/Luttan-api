package com.sena.luttandonuts.model;

public enum PedidoTipoPedidoEnum {
	MESA("Mesa"), LLEVAR("Llevar"), DOMICILIO("Domicilio");

	public final String valor;

	PedidoTipoPedidoEnum(String valor) {
		this.valor = valor;
	}
}
