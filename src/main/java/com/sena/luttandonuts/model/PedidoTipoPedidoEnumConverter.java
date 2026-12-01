package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class PedidoTipoPedidoEnumConverter implements AttributeConverter<PedidoTipoPedidoEnum, String> {
	public String convertToDatabaseColumn(PedidoTipoPedidoEnum v) {
		return v == null ? null : v.valor;
	}

	public PedidoTipoPedidoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (PedidoTipoPedidoEnum e : PedidoTipoPedidoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}