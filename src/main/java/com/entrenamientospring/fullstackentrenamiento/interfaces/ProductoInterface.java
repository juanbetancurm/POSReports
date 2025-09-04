package com.entrenamientospring.fullstackentrenamiento.interfaces;

import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoInterface extends JpaRepository<Producto, Long> {

	// Find producto by nombre
	Optional<Producto> findByNombre(String nombre);

	// Find productos by nombre containing (case insensitive)
	List<Producto> findByNombreContainingIgnoreCase(String nombre);

	// Find productos by estado
	List<Producto> findByEstado(String estado);

	// Find active productos
	List<Producto> findByEstadoOrderByNombreAsc(String estado);

	// Find productos by proveedor
	List<Producto> findByProveedorOrderByNombreAsc(Proveedor proveedor);

	// Find productos with stock
	List<Producto> findByCantidadGreaterThanOrderByNombreAsc(Integer cantidad);

	// Find productos with low stock
	@Query("SELECT p FROM Producto p WHERE p.cantidad <= :minStock AND p.estado = 'Activo'")
	List<Producto> findProductosWithLowStock(@Param("minStock") Integer minStock);

	// Find productos by price range
	@Query("SELECT p FROM Producto p WHERE p.valor BETWEEN :minPrice AND :maxPrice AND p.estado = 'Activo'")
	List<Producto> findByPriceRange(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);

	// Custom query to search productos by multiple criteria
	@Query("SELECT p FROM Producto p WHERE " +
			"(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
			"(:estado IS NULL OR p.estado = :estado) AND " +
			"(:proveedorId IS NULL OR p.proveedor.id = :proveedorId) AND " +
			"(:minPrice IS NULL OR p.valor >= :minPrice) AND " +
			"(:maxPrice IS NULL OR p.valor <= :maxPrice)")
	List<Producto> findByMultipleCriteria(@Param("nombre") String nombre,
										  @Param("estado") String estado,
										  @Param("proveedorId") Long proveedorId,
										  @Param("minPrice") Double minPrice,
										  @Param("maxPrice") Double maxPrice);

	// Update stock quantity
	@Modifying
	@Transactional
	@Query("UPDATE Producto p SET p.cantidad = p.cantidad - :quantity WHERE p.id = :id")
	int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

	@Modifying
	@Transactional
	@Query("UPDATE Producto p SET p.cantidad = p.cantidad + :quantity WHERE p.id = :id")
	int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

	// Update estado
	@Modifying
	@Transactional
	@Query("UPDATE Producto p SET p.estado = :estado WHERE p.id = :id")
	int updateEstado(@Param("id") Long id, @Param("estado") String estado);

	// Get productos by fecha range
	@Query("SELECT p FROM Producto p WHERE p.fecha BETWEEN :startDate AND :endDate")
	List<Producto> findByFechaRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

	// Get most expensive productos
	List<Producto> findTop10ByEstadoOrderByValorDesc(String estado);

	// Get total value of inventory
	@Query("SELECT SUM(p.valor * p.cantidad) FROM Producto p WHERE p.estado = 'Activo'")
	Double calculateTotalInventoryValue();

	// Count productos by proveedor
	@Query("SELECT COUNT(p) FROM Producto p WHERE p.proveedor.id = :proveedorId")
	Long countByProveedorId(@Param("proveedorId") Long proveedorId);
}