package com.entrenamientospring.fullstackentrenamiento.services;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProductoService;
import com.entrenamientospring.fullstackentrenamiento.interfaces.FacturaHasProductoInterface;
import com.entrenamientospring.fullstackentrenamiento.interfaces.ProductoInterface;
import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoServiceImpl implements ProductoService {

	@Autowired
	private ProductoInterface productoRepository;

	@Autowired
	private FacturaHasProductoInterface facturaHasProductoRepository;

	// Constants for business rules
	private static final int LOW_STOCK_THRESHOLD = 5;
	private static final double MIN_PRICE = 0.01;
	private static final double MAX_PRICE = 999999999.99;
	private static final int MAX_STOCK = 999999;

	@Override
	@Transactional(readOnly = true)
	public List<Producto> listar() {
		return productoRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Producto> listarId(Long id) {
		return productoRepository.findById(id);
	}

	@Override
	@Transactional
	public Producto save(Producto producto) {
		if (!isValidProducto(producto)) {
			throw new IllegalArgumentException("Producto data is not valid");
		}

		// Clean data before saving
		producto = cleanProductoData(producto);

		// Set creation date for new productos
		if (producto.getId() == null) {
			producto.setFecha(new Date());
			if (producto.getEstado() == null || producto.getEstado().trim().isEmpty()) {
				producto.setEstado("Activo");
			}
		}

		return productoRepository.save(producto);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		if (!existsById(id)) {
			throw new IllegalArgumentException("Producto no encontrado con ID: " + id);
		}

		if (!canDeleteProducto(id)) {
			throw new IllegalStateException("No se puede eliminar el producto porque está incluido en facturas");
		}

		productoRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsById(Long id) {
		return productoRepository.existsById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Producto> findByNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return Optional.empty();
		}
		return productoRepository.findByNombre(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findByNombreContaining(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return List.of();
		}
		return productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findByEstado(String estado) {
		if (estado == null || estado.trim().isEmpty()) {
			return List.of();
		}
		return productoRepository.findByEstadoOrderByNombreAsc(estado.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findActiveProductos() {
		return productoRepository.findByEstadoOrderByNombreAsc("Activo");
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findByProveedor(Proveedor proveedor) {
		if (proveedor == null) {
			return List.of();
		}
		return productoRepository.findByProveedorOrderByNombreAsc(proveedor);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findProductosWithStock() {
		return productoRepository.findByCantidadGreaterThanOrderByNombreAsc(0);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findProductosWithLowStock(Integer minStock) {
		int threshold = minStock != null ? minStock : LOW_STOCK_THRESHOLD;
		return productoRepository.findProductosWithLowStock(threshold);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean hasStock(Long productoId, Integer quantity) {
		if (productoId == null || quantity == null || quantity <= 0) {
			return false;
		}

		Optional<Producto> producto = listarId(productoId);
		return producto.isPresent() && producto.get().hasStock(quantity);
	}

	@Override
	@Transactional
	public boolean decreaseStock(Long productoId, Integer quantity) {
		if (productoId == null || quantity == null || quantity <= 0) {
			return false;
		}

		Optional<Producto> optionalProducto = listarId(productoId);
		if (optionalProducto.isEmpty()) {
			return false;
		}

		Producto producto = optionalProducto.get();
		if (!producto.hasStock(quantity)) {
			return false;
		}

		int result = productoRepository.decreaseStock(productoId, quantity);
		return result > 0;
	}

	@Override
	@Transactional
	public boolean increaseStock(Long productoId, Integer quantity) {
		if (productoId == null || quantity == null || quantity <= 0) {
			return false;
		}

		if (!existsById(productoId)) {
			return false;
		}

		int result = productoRepository.increaseStock(productoId, quantity);
		return result > 0;
	}

	@Override
	@Transactional
	public void updateStock(Long productoId, Integer newStock) {
		if (productoId == null || newStock == null || newStock < 0) {
			throw new IllegalArgumentException("Invalid stock update parameters");
		}

		Optional<Producto> optionalProducto = listarId(productoId);
		if (optionalProducto.isEmpty()) {
			throw new IllegalArgumentException("Producto no encontrado con ID: " + productoId);
		}

		Producto producto = optionalProducto.get();
		producto.setCantidad(newStock);
		save(producto);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findByPriceRange(Double minPrice, Double maxPrice) {
		Double min = minPrice != null ? minPrice : MIN_PRICE;
		Double max = maxPrice != null ? maxPrice : MAX_PRICE;

		if (min > max) {
			throw new IllegalArgumentException("El precio mínimo no puede ser mayor que el precio máximo");
		}

		return productoRepository.findByPriceRange(min, max);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findByMultipleCriteria(String nombre, String estado, Long proveedorId, Double minPrice, Double maxPrice) {
		return productoRepository.findByMultipleCriteria(
				nombre != null && !nombre.trim().isEmpty() ? nombre.trim() : null,
				estado != null && !estado.trim().isEmpty() ? estado.trim() : null,
				proveedorId,
				minPrice,
				maxPrice
		);
	}

	@Override
	@Transactional
	public void activateProducto(Long id) {
		updateEstado(id, "Activo");
	}

	@Override
	@Transactional
	public void deactivateProducto(Long id) {
		updateEstado(id, "Inactivo");
	}

	@Override
	@Transactional
	public boolean updateEstado(Long id, String estado) {
		if (id == null || estado == null || estado.trim().isEmpty()) {
			return false;
		}

		if (!existsById(id)) {
			return false;
		}

		String validEstado = estado.trim();
		if (!validEstado.equals("Activo") && !validEstado.equals("Inactivo")) {
			throw new IllegalArgumentException("Estado debe ser 'Activo' o 'Inactivo'");
		}

		int result = productoRepository.updateEstado(id, validEstado);
		return result > 0;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findByFechaRange(Date startDate, Date endDate) {
		if (startDate == null || endDate == null) {
			throw new IllegalArgumentException("Las fechas de inicio y fin son requeridas");
		}

		if (startDate.after(endDate)) {
			throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
		}

		return productoRepository.findByFechaRange(startDate, endDate);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> findMostExpensiveProductos(int limit) {
		if (limit <= 0) {
			limit = 10;
		}

		List<Producto> productos = productoRepository.findTop10ByEstadoOrderByValorDesc("Activo");
		return productos.stream().limit(limit).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Double calculateTotalInventoryValue() {
		Double total = productoRepository.calculateTotalInventoryValue();
		return total != null ? total : 0.0;
	}

	@Override
	public boolean isValidProducto(Producto producto) {
		if (producto == null) {
			return false;
		}

		// Validate required fields
		if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
			return false;
		}

		if (producto.getValor() == null || !isValidPrice(producto.getValor())) {
			return false;
		}

		if (producto.getCantidad() == null || !isValidStock(producto.getCantidad())) {
			return false;
		}

		if (producto.getProveedor() == null) {
			return false;
		}

		// Validate field lengths
		if (producto.getNombre().trim().length() < 2 || producto.getNombre().trim().length() > 100) {
			return false;
		}

		if (producto.getDescripcion() != null && producto.getDescripcion().length() > 255) {
			return false;
		}

		// Validate estado if provided
		if (producto.getEstado() != null &&
				!producto.getEstado().equals("Activo") &&
				!producto.getEstado().equals("Inactivo")) {
			return false;
		}

		return true;
	}

	@Override
	public boolean isValidStock(Integer stock) {
		return stock != null && stock >= 0 && stock <= MAX_STOCK;
	}

	@Override
	public boolean isValidPrice(Double price) {
		return price != null && price >= MIN_PRICE && price <= MAX_PRICE;
	}

	@Override
	@Transactional(readOnly = true)
	public boolean canDeleteProducto(Long id) {
		if (id == null) {
			return false;
		}

		// Check if producto is used in any facturas
		Long usage = facturaHasProductoRepository.countByProductoId(id);
		return usage == null || usage == 0;
	}

	@Override
	@Transactional(readOnly = true)
	public long getTotalProductos() {
		return productoRepository.count();
	}

	@Override
	@Transactional(readOnly = true)
	public long getTotalActiveProductos() {
		return productoRepository.findByEstado("Activo").size();
	}

	@Override
	@Transactional(readOnly = true)
	public long getTotalProductsByProveedor(Long proveedorId) {
		if (proveedorId == null) {
			return 0;
		}

		Long count = productoRepository.countByProveedorId(proveedorId);
		return count != null ? count : 0;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> getTopProductos(int limit) {
		return findMostExpensiveProductos(limit);
	}

	// Additional helper methods

	/**
	 * Clean and format producto data before saving
	 */
	private Producto cleanProductoData(Producto producto) {
		if (producto.getNombre() != null) {
			producto.setNombre(producto.getNombre().trim());
		}

		if (producto.getDescripcion() != null) {
			producto.setDescripcion(producto.getDescripcion().trim().isEmpty() ? null : producto.getDescripcion().trim());
		}

		if (producto.getEstado() != null) {
			producto.setEstado(producto.getEstado().trim());
		}

		return producto;
	}

	/**
	 * Get low stock productos with default threshold
	 */
	public List<Producto> getLowStockProductos() {
		return findProductosWithLowStock(LOW_STOCK_THRESHOLD);
	}

	/**
	 * Check if producto needs restocking
	 */
	public boolean needsRestocking(Long productoId) {
		Optional<Producto> producto = listarId(productoId);
		if (producto.isEmpty()) {
			return false;
		}

		return producto.get().getCantidad() <= LOW_STOCK_THRESHOLD;
	}

	/**
	 * Calculate stock value for a specific producto
	 */
	public Double calculateProductStockValue(Long productoId) {
		Optional<Producto> producto = listarId(productoId);
		if (producto.isEmpty()) {
			return 0.0;
		}

		Producto p = producto.get();
		return p.getValor() * p.getCantidad();
	}
}