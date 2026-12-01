package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class CompraEstadoEnumConverter implements AttributeConverter<CompraEstadoEnum, String> {
	public String convertToDatabaseColumn(CompraEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public CompraEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (CompraEstadoEnum e : CompraEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}