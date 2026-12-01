package com.sena.luttandonuts.model;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity
@Table(name="producto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="idProducto")
    private Integer idProducto;
    @Column(name="nombre", nullable=false)
    private String nombre;
    @Column(name="descripcion")
    private String descripcion;
    @Column(name="precio_unitario", nullable=false)
    private BigDecimal precioUnitario;
    @Column(name="precio_caja")
    private BigDecimal precioCaja;
    @Column(name="unidades_por_caja")
    private Integer unidadesPorCaja;
    @Column(name="stock", nullable=false)
    private Integer stock;
    @Column(name="stock_minimo", nullable=false)
    private Integer stockMinimo;
    @Column(name="imagen_url")
    private String imagenUrl;
    @Convert(converter=ProductoEstadoEnumConverter.class)
    @Column(name="estado", nullable=false)
    private ProductoEstadoEnum estado;
    @Column(name="idCategoria", nullable=false)
    private Integer idCategoria;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="idCategoria",insertable=false,updatable=false)
    private CategoriaProducto categoria_producto;
}
