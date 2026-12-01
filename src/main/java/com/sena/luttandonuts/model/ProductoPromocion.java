package com.sena.luttandonuts.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "producto_promocion")
@Getter
@Setter
@NoArgsConstructor
public class ProductoPromocion {
	@EmbeddedId
	private ProductoPromocionId id;
	@ManyToOne(fetch = FetchType.LAZY)
	@MapsId("idProducto")
	@JoinColumn(name = "id_producto")
	private Producto producto;
	@ManyToOne(fetch = FetchType.LAZY)
	@MapsId("idPromocion")
	@JoinColumn(name = "id_promocion")
	private Promocion promocion;
}
