package com.entrenamientospring.fullstackentrenamiento.models;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "factura")
public class Factura {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Temporal(TemporalType.DATE)
	@Column(name = "fecha", nullable = false)
	private LocalDate fecha;

	@Column(name = "total", nullable = false)
	private Double total = 0.0;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cliente_id", nullable = false)
	private Cliente cliente;

	@OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<FacturaHasProducto> facturaHasProductos;

	// Constructors
	public Factura() {
		this.fecha = LocalDate.now();
	}

	public Factura(Cliente cliente) {
		this.fecha = LocalDate.now();
		this.cliente = cliente;
		this.total = 0.0;
	}

	public Factura(LocalDate fecha, Cliente cliente) {
		this.fecha = fecha;
		this.cliente = cliente;
		this.total = 0.0;
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public Double getTotal() {
		return total;
	}

	public void setTotal(Double total) {
		this.total = total;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public List<FacturaHasProducto> getFacturaHasProductos() {
		return facturaHasProductos;
	}

	public void setFacturaHasProductos(List<FacturaHasProducto> facturaHasProductos) {
		this.facturaHasProductos = facturaHasProductos;
	}

	// Business methods
	public void calculateTotal() {
		if (facturaHasProductos != null && !facturaHasProductos.isEmpty()) {
			this.total = facturaHasProductos.stream()
					.mapToDouble(FacturaHasProducto::getTotal)
					.sum();
		} else {
			this.total = 0.0;
		}
	}

	public void addFacturaHasProducto(FacturaHasProducto facturaHasProducto) {
		facturaHasProducto.setFactura(this);
		this.facturaHasProductos.add(facturaHasProducto);
		calculateTotal();
	}

	public void removeFacturaHasProducto(FacturaHasProducto facturaHasProducto) {
		this.facturaHasProductos.remove(facturaHasProducto);
		facturaHasProducto.setFactura(null);
		calculateTotal();
	}

	public int getTotalItems() {
		if (facturaHasProductos != null) {
			return facturaHasProductos.stream()
					.mapToInt(FacturaHasProducto::getCantidad)
					.sum();
		}
		return 0;
	}

	// toString method
	@Override
	public String toString() {
		return "Factura{" +
				"id=" + id +
				", fecha=" + fecha +
				", total=" + total +
				", cliente=" + (cliente != null ? cliente.getNombre() : "null") +
				", itemsCount=" + (facturaHasProductos != null ? facturaHasProductos.size() : 0) +
				'}';
	}
}