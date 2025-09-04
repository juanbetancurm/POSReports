package com.entrenamientospring.fullstackentrenamiento.models;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "producto")
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre", nullable = false, length = 100)
	private String nombre;

	@Column(name = "descripcion", length = 255)
	private String descripcion;

	@Column(name = "valor", nullable = false)
	private Double valor;

	@Column(name = "cantidad", nullable = false)
	private Integer cantidad;

	@Temporal(TemporalType.DATE)
	@Column(name = "fecha", nullable = false)
	private Date fecha;

	@Column(name = "estado", length = 20, nullable = false)
	private String estado = "Activo";

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "proveedor_id", nullable = false)
	private Proveedor proveedor;

	@OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<FacturaHasProducto> facturaHasProductos;

	// Constructors
	public Producto() {
		this.fecha = new Date();
	}

	public Producto(String nombre, String descripcion, Double valor, Integer cantidad, Proveedor proveedor) {
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.valor = valor;
		this.cantidad = cantidad;
		this.fecha = new Date();
		this.estado = "Activo";
		this.proveedor = proveedor;
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Double getValor() {
		return valor;
	}

	public void setValor(Double valor) {
		this.valor = valor;
	}

	public Integer getCantidad() {
		return cantidad;
	}

	public void setCantidad(Integer cantidad) {
		this.cantidad = cantidad;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Proveedor getProveedor() {
		return proveedor;
	}

	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

	public List<FacturaHasProducto> getFacturaHasProductos() {
		return facturaHasProductos;
	}

	public void setFacturaHasProductos(List<FacturaHasProducto> facturaHasProductos) {
		this.facturaHasProductos = facturaHasProductos;
	}

	// Business methods
	public boolean isActive() {
		return "Activo".equals(this.estado);
	}

	public boolean hasStock() {
		return this.cantidad > 0;
	}

	public boolean hasStock(int requiredQuantity) {
		return this.cantidad >= requiredQuantity;
	}

	// toString method
	@Override
	public String toString() {
		return "Producto{" +
				"id=" + id +
				", nombre='" + nombre + '\'' +
				", descripcion='" + descripcion + '\'' +
				", valor=" + valor +
				", cantidad=" + cantidad +
				", fecha=" + fecha +
				", estado='" + estado + '\'' +
				", proveedor=" + (proveedor != null ? proveedor.getNombre() : "null") +
				'}';
	}
}