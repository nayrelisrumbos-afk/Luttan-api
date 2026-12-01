package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class ProveedorEstadoEnumConverter implements AttributeConverter<ProveedorEstadoEnum, String> {
	public String convertToDatabaseColumn(ProveedorEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public ProveedorEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (ProveedorEstadoEnum e : ProveedorEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}