package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "materiaprima")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MateriaPrima {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idMateriaPrima")
	private Integer idMateriaPrima;
	@Column(name = "nombre", nullable = false)
	private String nombre;
	@Column(name = "unidad_medida", nullable = false)
	private String unidadMedida;
	@Column(name = "stock", nullable = false)
	private BigDecimal stock;
	@Column(name = "stock_minimo", nullable = false)
	private BigDecimal stockMinimo;
	@Column(name = "fecha_vencimiento")
	private LocalDate fechaVencimiento;
	@Convert(converter = MateriaPrimaEstadoEnumConverter.class)
	@Column(name = "estado", nullable = false)
	private MateriaPrimaEstadoEnum estado;
}
