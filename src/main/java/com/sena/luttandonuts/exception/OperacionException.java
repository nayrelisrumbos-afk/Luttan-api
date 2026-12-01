package com.sena.luttandonuts.exception;

public class OperacionException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public OperacionException(String mensaje) {
		super(mensaje);
	}
}
