package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class PedidoEstadoEnumConverter implements AttributeConverter<PedidoEstadoEnum, String> {
	public String convertToDatabaseColumn(PedidoEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public PedidoEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (PedidoEstadoEnum e : PedidoEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}