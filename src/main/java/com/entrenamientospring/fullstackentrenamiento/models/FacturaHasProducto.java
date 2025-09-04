package com.entrenamientospring.fullstackentrenamiento.models;

import jakarta.persistence.*;

@Entity
@Table(name = "factura_has_producto")
public class FacturaHasProducto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "cantidad", nullable = false)
	private Integer cantidad;

	@Column(name = "total", nullable = false)
	private Double total;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "factura_id", nullable = false)
	private Factura factura;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "producto_id", nullable = false)
	private Producto producto;

	// Constructors
	public FacturaHasProducto() {
	}

	public FacturaHasProducto(Integer cantidad, Factura factura, Producto producto) {
		this.cantidad = cantidad;
		this.factura = factura;
		this.producto = producto;
		calculateTotal();
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getCantidad() {
		return cantidad;
	}

	public void setCantidad(Integer cantidad) {
		this.cantidad = cantidad;
		calculateTotal();
	}

	public Double getTotal() {
		return total;
	}

	public void setTotal(Double total) {
		this.total = total;
	}

	public Factura getFactura() {
		return factura;
	}

	public void setFactura(Factura factura) {
		this.factura = factura;
	}

	public Producto getProducto() {
		return producto;
	}

	public void setProducto(Producto producto) {
		this.producto = producto;
		calculateTotal();
	}

	// Business methods
	public void calculateTotal() {
		if (this.cantidad != null && this.producto != null && this.producto.getValor() != null) {
			this.total = this.cantidad * this.producto.getValor();
		} else {
			this.total = 0.0;
		}
	}

	public Double getUnitPrice() {
		return this.producto != null ? this.producto.getValor() : 0.0;
	}

	public String getProductName() {
		return this.producto != null ? this.producto.getNombre() : "";
	}

	public boolean isValidStock() {
		return this.producto != null && this.producto.hasStock(this.cantidad);
	}

	// toString method
	@Override
	public String toString() {
		return "FacturaHasProducto{" +
				"id=" + id +
				", cantidad=" + cantidad +
				", total=" + total +
				", producto=" + (producto != null ? producto.getNombre() : "null") +
				", factura=" + (factura != null ? factura.getId() : "null") +
				'}';
	}
}