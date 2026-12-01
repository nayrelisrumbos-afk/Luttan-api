package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class MateriaPrimaEstadoEnumConverter implements AttributeConverter<MateriaPrimaEstadoEnum, String> {
	public String convertToDatabaseColumn(MateriaPrimaEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public MateriaPrimaEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (MateriaPrimaEstadoEnum e : MateriaPrimaEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}