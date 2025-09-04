package com.entrenamientospring.fullstackentrenamiento.interfaceService;

import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface ProductoService {

	// Basic CRUD operations
	List<Producto> listar();
	Optional<Producto> listarId(Long id);
	Producto save(Producto producto);
	void delete(Long id);
	boolean existsById(Long id);

	// Business operations
	Optional<Producto> findByNombre(String nombre);
	List<Producto> findByNombreContaining(String nombre);
	List<Producto> findByEstado(String estado);
	List<Producto> findActiveProductos();
	List<Producto> findByProveedor(Proveedor proveedor);

	// Stock management
	List<Producto> findProductosWithStock();
	List<Producto> findProductosWithLowStock(Integer minStock);
	boolean hasStock(Long productoId, Integer quantity);
	boolean decreaseStock(Long productoId, Integer quantity);
	boolean increaseStock(Long productoId, Integer quantity);
	void updateStock(Long productoId, Integer newStock);

	List<Producto> getLowStockProductos();
	Double calculateProductStockValue(Long productoId);
	boolean needsRestocking(Long productoId);

	// Price and search operations
	List<Producto> findByPriceRange(Double minPrice, Double maxPrice);
	List<Producto> findByMultipleCriteria(String nombre, String estado, Long proveedorId, Double minPrice, Double maxPrice);

	// Estado management
	void activateProducto(Long id);
	void deactivateProducto(Long id);
	boolean updateEstado(Long id, String estado);

	// Advanced operations
	List<Producto> findByFechaRange(Date startDate, Date endDate);
	List<Producto> findMostExpensiveProductos(int limit);
	Double calculateTotalInventoryValue();

	// Validation methods
	boolean isValidProducto(Producto producto);
	boolean isValidStock(Integer stock);
	boolean isValidPrice(Double price);
	boolean canDeleteProducto(Long id);

	// Statistics
	long getTotalProductos();
	long getTotalActiveProductos();
	long getTotalProductsByProveedor(Long proveedorId);
	List<Producto> getTopProductos(int limit);
}