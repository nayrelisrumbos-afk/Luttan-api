package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class CategoriaProductoEstadoEnumConverter implements AttributeConverter<CategoriaProductoEstadoEnum, String> {
	public String convertToDatabaseColumn(CategoriaProductoEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public CategoriaProductoEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (CategoriaProductoEstadoEnum e : CategoriaProductoEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}
