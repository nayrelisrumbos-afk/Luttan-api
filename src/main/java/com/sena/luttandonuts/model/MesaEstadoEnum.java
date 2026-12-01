package com.sena.luttandonuts.model;

public enum MesaEstadoEnum {
	LIBRE("Libre"), OCUPADA("Ocupada"), RESERVADA("Reservada"), INACTIVA("Inactiva");

	public final String valor;

	MesaEstadoEnum(String valor) {
		this.valor = valor;
	}
}
