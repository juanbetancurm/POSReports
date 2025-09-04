package com.entrenamientospring.fullstackentrenamiento.interfaceService;

import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
import java.util.List;
import java.util.Optional;

public interface ProveedorService {

	// Basic CRUD operations
	List<Proveedor> listar();
	Optional<Proveedor> listarId(Long id);
	Proveedor save(Proveedor proveedor);
	void delete(Long id);
	boolean existsById(Long id);

	// Business operations
	Optional<Proveedor> findByNombre(String nombre);
	List<Proveedor> findByNombreContaining(String nombre);
	List<Proveedor> findByCelular(String celular);
	boolean existsByNombre(String nombre);

	// Advanced operations
	Optional<Proveedor> findByIdWithProductos(Long id);
	List<Proveedor> findByMultipleCriteria(String nombre, String celular, String direccion);
	List<Proveedor> findProveedoresWithMostProductos();
	List<Proveedor> findProveedoresWithActiveProductos();

	// Validation methods
	boolean isValidProveedor(Proveedor proveedor);
	boolean canDeleteProveedor(Long id);

	// Statistics
	long getTotalProveedores();
	List<Proveedor> getTopProveedores(int limit);
	long getProductCountByProveedor(Long proveedorId);
}