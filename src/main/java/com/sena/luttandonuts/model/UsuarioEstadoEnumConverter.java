package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class UsuarioEstadoEnumConverter implements AttributeConverter<UsuarioEstadoEnum, String> {
	public String convertToDatabaseColumn(UsuarioEstadoEnum v) {
		return v == null ? null : v.valor;
	}

	public UsuarioEstadoEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (UsuarioEstadoEnum e : UsuarioEstadoEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}