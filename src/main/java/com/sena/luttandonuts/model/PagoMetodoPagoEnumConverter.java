package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class PagoMetodoPagoEnumConverter implements AttributeConverter<PagoMetodoPagoEnum, String> {
	public String convertToDatabaseColumn(PagoMetodoPagoEnum v) {
		return v == null ? null : v.valor;
	}

	public PagoMetodoPagoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (PagoMetodoPagoEnum e : PagoMetodoPagoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}