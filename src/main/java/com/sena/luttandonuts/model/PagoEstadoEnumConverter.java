package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class PagoEstadoEnumConverter implements AttributeConverter<PagoEstadoEnum, String> {
	public String convertToDatabaseColumn(PagoEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public PagoEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (PagoEstadoEnum e : PagoEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}