package com.sena.luttandonuts.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Manejador global de errores para los endpoints REST (/api/**).
 */
@RestControllerAdvice(basePackages = "com.sena.luttandonuts.controller.api")
public class ApiExceptionHandler {

	@ExceptionHandler(OperacionException.class)
	public ResponseEntity<Map<String, Object>> manejarOperacion(OperacionException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(Map.of("ok", false, "error", ex.getMessage()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> manejarArgumento(IllegalArgumentException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(Map.of("ok", false, "error", ex.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> manejarGeneral(Exception ex) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(Map.of("ok", false, "error", ex.getMessage() != null ? ex.getMessage() : "Error interno"));
	}
}
