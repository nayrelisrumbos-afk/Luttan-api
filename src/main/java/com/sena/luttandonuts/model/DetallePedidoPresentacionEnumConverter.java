package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class DetallePedidoPresentacionEnumConverter
		implements AttributeConverter<DetallePedidoPresentacionEnum, String> {
	public String convertToDatabaseColumn(DetallePedidoPresentacionEnum v) {
		return v == null ? null : v.valor;
	}

	public DetallePedidoPresentacionEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (DetallePedidoPresentacionEnum e : DetallePedidoPresentacionEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}