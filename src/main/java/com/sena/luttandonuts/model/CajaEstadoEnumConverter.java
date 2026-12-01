package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class CajaEstadoEnumConverter implements AttributeConverter<CajaEstadoEnum, String> {
	public String convertToDatabaseColumn(CajaEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public CajaEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (CajaEstadoEnum e : CajaEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}