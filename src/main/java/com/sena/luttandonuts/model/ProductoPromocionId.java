package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ProductoPromocionId implements Serializable {
	private static final long serialVersionUID = 1L;
	@Column(name = "id_producto")
	private Integer idProducto;
	@Column(name = "id_promocion")
	private Integer idPromocion;
}
