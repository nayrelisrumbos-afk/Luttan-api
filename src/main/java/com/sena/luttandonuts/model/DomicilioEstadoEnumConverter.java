package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class DomicilioEstadoEnumConverter implements AttributeConverter<DomicilioEstadoEnum, String> {
	public String convertToDatabaseColumn(DomicilioEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public DomicilioEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (DomicilioEstadoEnum e : DomicilioEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}