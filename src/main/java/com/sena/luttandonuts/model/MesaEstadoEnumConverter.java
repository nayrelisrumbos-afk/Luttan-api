package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class MesaEstadoEnumConverter implements AttributeConverter<MesaEstadoEnum, String> {
	public String convertToDatabaseColumn(MesaEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public MesaEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (MesaEstadoEnum e : MesaEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}