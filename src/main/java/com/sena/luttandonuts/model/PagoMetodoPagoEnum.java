package com.sena.luttandonuts.model;

public enum PagoMetodoPagoEnum {
	EFECTIVO("Efectivo"), TARJETA("Tarjeta"), QR("QR"), TRANSFERENCIA("Transferencia");

	public final String valor;

	PagoMetodoPagoEnum(String valor) {
		this.valor = valor;
	}
}
