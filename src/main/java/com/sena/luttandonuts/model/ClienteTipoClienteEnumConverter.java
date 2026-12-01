package com.sena.luttandonuts.model;

import jakarta.persistence.*;

@Converter(autoApply = true)
public class ClienteTipoClienteEnumConverter implements AttributeConverter<ClienteTipoClienteEnum, String> {
	public String convertToDatabaseColumn(ClienteTipoClienteEnum v) {
		return v == null ? null : v.valor;
	}

	public ClienteTipoClienteEnum convertToEntityAttribute(String v) {
		if (v == null)
			return null;
		for (ClienteTipoClienteEnum e : ClienteTipoClienteEnum.values())
			if (e.valor.equals(v))
				return e;
		throw new IllegalArgumentException("Valor desconocido: " + v);
	}
}