package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class ProductoEstadoEnumConverter implements AttributeConverter<ProductoEstadoEnum, String> {
	public String convertToDatabaseColumn(ProductoEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public ProductoEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (ProductoEstadoEnum e : ProductoEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}
