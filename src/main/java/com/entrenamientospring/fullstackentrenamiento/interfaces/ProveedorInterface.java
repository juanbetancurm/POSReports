package com.entrenamientospring.fullstackentrenamiento.interfaces;

import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProveedorInterface extends JpaRepository<Proveedor, Long> {

	// Find proveedor by nombre
	Optional<Proveedor> findByNombre(String nombre);

	// Find proveedores by nombre containing (case insensitive)
	List<Proveedor> findByNombreContainingIgnoreCase(String nombre);

	// Find proveedores by celular
	List<Proveedor> findByCelular(String celular);

	// Check if nombre exists
	boolean existsByNombre(String nombre);

	// Custom query to find proveedor with productos
	@Query("SELECT DISTINCT p FROM Proveedor p LEFT JOIN FETCH p.productos WHERE p.id = :id")
	Optional<Proveedor> findByIdWithProductos(@Param("id") Long id);

	// Custom query to search proveedores by multiple criteria
	@Query("SELECT p FROM Proveedor p WHERE " +
			"(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
			"(:celular IS NULL OR p.celular = :celular) AND " +
			"(:direccion IS NULL OR LOWER(p.direccion) LIKE LOWER(CONCAT('%', :direccion, '%')))")
	List<Proveedor> findByMultipleCriteria(@Param("nombre") String nombre,
										   @Param("celular") String celular,
										   @Param("direccion") String direccion);

	// Get proveedores with most productos
	@Query("SELECT p FROM Proveedor p LEFT JOIN p.productos pr GROUP BY p ORDER BY COUNT(pr) DESC")
	List<Proveedor> findProveedoresOrderByProductoCount();

	// Get proveedores with active productos
	@Query("SELECT DISTINCT p FROM Proveedor p INNER JOIN p.productos pr WHERE pr.estado = 'Activo'")
	List<Proveedor> findProveedoresWithActiveProductos();
}