package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entidad JPA para los mensajes enviados desde el formulario de contacto ("Nosotros").
 */
@Entity
@Table(name = "mensaje_contacto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MensajeContacto {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idMensaje")
	private Integer idMensaje;

	@Column(name = "nombre", nullable = false, length = 100)
	private String nombre;

	@Column(name = "correo", nullable = false, length = 120)
	private String correo;

	@Column(name = "mensaje", nullable = false, length = 1000)
	private String mensaje;

	@Column(name = "fecha_envio", nullable = false)
	private LocalDateTime fechaEnvio;
}
