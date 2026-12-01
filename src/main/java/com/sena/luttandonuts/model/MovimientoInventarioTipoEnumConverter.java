package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class MovimientoInventarioTipoEnumConverter implements AttributeConverter<MovimientoInventarioTipoEnum, String> {
	public String convertToDatabaseColumn(MovimientoInventarioTipoEnum v) {
		return v == null ? null : v.valor;
	}

	public MovimientoInventarioTipoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (MovimientoInventarioTipoEnum e : MovimientoInventarioTipoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}