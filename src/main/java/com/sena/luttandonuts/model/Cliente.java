package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity
@Table(name = "cliente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idCliente")
	private Integer idCliente;
	@Column(name = "nombre", nullable = false)
	private String nombre;
	@Column(name = "telefono")
	private String telefono;
	@Column(name = "correo")
	private String correo;
	@Column(name = "direccion")
	private String direccion;
	@Convert(converter = ClienteTipoClienteEnumConverter.class)
	@Column(name = "tipo_cliente", nullable = false)
	private ClienteTipoClienteEnum tipoCliente;
	@Column(name = "puntos_fidelidad", nullable = false)
	private Integer puntosFidelidad;
	@Column(name = "fecha_registro", nullable = false)
	private LocalDateTime fechaRegistro;
}
