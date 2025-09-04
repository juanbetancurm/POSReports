package com.entrenamientospring.fullstackentrenamiento.models;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "proveedor")
public class Proveedor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre", nullable = false, length = 100)
	private String nombre;

	@Column(name = "direccion", length = 255)
	private String direccion;

	@Column(name = "celular", length = 20)
	private String celular;

	@OneToMany(mappedBy = "proveedor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Producto> productos;

	// Constructors
	public Proveedor() {
	}

	public Proveedor(String nombre, String direccion, String celular) {
		this.nombre = nombre;
		this.direccion = direccion;
		this.celular = celular;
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

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getCelular() {
		return celular;
	}

	public void setCelular(String celular) {
		this.celular = celular;
	}

	public List<Producto> getProductos() {
		return productos;
	}

	public void setProductos(List<Producto> productos) {
		this.productos = productos;
	}

	// toString method
	@Override
	public String toString() {
		return "Proveedor{" +
				"id=" + id +
				", nombre='" + nombre + '\'' +
				", direccion='" + direccion + '\'' +
				", celular='" + celular + '\'' +
				'}';
	}
}