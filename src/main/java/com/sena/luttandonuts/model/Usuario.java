package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idUsuario")
	private Integer idUsuario;
	@Column(name = "usuario", nullable = false)
	private String usuario;
	@Column(name = "contrasena_hash", nullable = false)
	private String contrasenaHash;
	@Column(name = "nombre", nullable = false)
	private String nombre;
	@Column(name = "apellido", nullable = false)
	private String apellido;
	@Column(name = "correo")
	private String correo;
	@Convert(converter = UsuarioEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private UsuarioEstadoEnum estado;
	@Column(name = "idRol", nullable = false)
	private Integer idRol;
	@Column(name = "fecha_creacion", nullable = false)
	private LocalDateTime fechaCreacion;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "idRol", insertable = false, updatable = false)
	private Rol rol;
}
