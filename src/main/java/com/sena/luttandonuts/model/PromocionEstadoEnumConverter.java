package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class PromocionEstadoEnumConverter implements AttributeConverter<PromocionEstadoEnum, String> {
	public String convertToDatabaseColumn(PromocionEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public PromocionEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (PromocionEstadoEnum e : PromocionEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}