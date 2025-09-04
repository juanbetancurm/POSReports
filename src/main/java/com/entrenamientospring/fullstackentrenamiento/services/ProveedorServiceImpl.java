package com.entrenamientospring.fullstackentrenamiento.services;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProveedorService;
import com.entrenamientospring.fullstackentrenamiento.interfaces.ProductoInterface;
import com.entrenamientospring.fullstackentrenamiento.interfaces.ProveedorInterface;
import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class ProveedorServiceImpl implements ProveedorService {

	@Autowired
	private ProveedorInterface proveedorRepository;

	@Autowired
	private ProductoInterface productoRepository;

	// Phone pattern for validation (Colombian format)
	private static final Pattern PHONE_PATTERN =
			Pattern.compile("^[0-9]{7,10}$");

	@Override
	@Transactional(readOnly = true)
	public List<Proveedor> listar() {
		return proveedorRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Proveedor> listarId(Long id) {
		return proveedorRepository.findById(id);
	}

	@Override
	@Transactional
	public Proveedor save(Proveedor proveedor) {
		if (!isValidProveedor(proveedor)) {
			throw new IllegalArgumentException("Proveedor data is not valid");
		}

		// Clean data before saving
		proveedor = cleanProveedorData(proveedor);

		// Check for duplicate nombre when creating new proveedor
		if (proveedor.getId() == null && existsByNombre(proveedor.getNombre())) {
			throw new IllegalArgumentException("Ya existe un proveedor con este nombre: " + proveedor.getNombre());
		}

		// Check for duplicate nombre when updating proveedor
		if (proveedor.getId() != null) {
			Optional<Proveedor> existingProveedor = findByNombre(proveedor.getNombre());
			if (existingProveedor.isPresent() && !existingProveedor.get().getId().equals(proveedor.getId())) {
				throw new IllegalArgumentException("Ya existe otro proveedor con este nombre: " + proveedor.getNombre());
			}
		}

		return proveedorRepository.save(proveedor);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		if (!existsById(id)) {
			throw new IllegalArgumentException("Proveedor no encontrado con ID: " + id);
		}

		if (!canDeleteProveedor(id)) {
			throw new IllegalStateException("No se puede eliminar el proveedor porque tiene productos asociados");
		}

		proveedorRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsById(Long id) {
		return proveedorRepository.existsById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Proveedor> findByNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return Optional.empty();
		}
		return proveedorRepository.findByNombre(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Proveedor> findByNombreContaining(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return List.of();
		}
		return proveedorRepository.findByNombreContainingIgnoreCase(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Proveedor> findByCelular(String celular) {
		if (celular == null || celular.trim().isEmpty()) {
			return List.of();
		}
		return proveedorRepository.findByCelular(celular.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return false;
		}
		return proveedorRepository.existsByNombre(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Proveedor> findByIdWithProductos(Long id) {
		return proveedorRepository.findByIdWithProductos(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Proveedor> findByMultipleCriteria(String nombre, String celular, String direccion) {
		return proveedorRepository.findByMultipleCriteria(
				nombre != null && !nombre.trim().isEmpty() ? nombre.trim() : null,
				celular != null && !celular.trim().isEmpty() ? celular.trim() : null,
				direccion != null && !direccion.trim().isEmpty() ? direccion.trim() : null
		);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Proveedor> findProveedoresWithMostProductos() {
		return proveedorRepository.findProveedoresOrderByProductoCount();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Proveedor> findProveedoresWithActiveProductos() {
		return proveedorRepository.findProveedoresWithActiveProductos();
	}

	@Override
	public boolean isValidProveedor(Proveedor proveedor) {
		if (proveedor == null) {
			return false;
		}

		// Validate required fields
		if (proveedor.getNombre() == null || proveedor.getNombre().trim().isEmpty()) {
			return false;
		}

		// Validate nombre length
		if (proveedor.getNombre().trim().length() < 2 || proveedor.getNombre().trim().length() > 100) {
			return false;
		}

		// Validate optional fields if provided
		if (proveedor.getDireccion() != null && proveedor.getDireccion().length() > 255) {
			return false;
		}

		if (proveedor.getCelular() != null &&
				(!proveedor.getCelular().trim().isEmpty() && !isValidPhoneNumber(proveedor.getCelular()))) {
			return false;
		}

		return true;
	}

	@Override
	@Transactional(readOnly = true)
	public boolean canDeleteProveedor(Long id) {
		if (id == null) {
			return false;
		}

		// Check if proveedor has any productos
		Long productoCount = productoRepository.countByProveedorId(id);
		return productoCount == null || productoCount == 0;
	}

	@Override
	@Transactional(readOnly = true)
	public long getTotalProveedores() {
		return proveedorRepository.count();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Proveedor> getTopProveedores(int limit) {
		List<Proveedor> allProveedores = findProveedoresWithMostProductos();
		return allProveedores.stream()
				.limit(limit)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public long getProductCountByProveedor(Long proveedorId) {
		if (proveedorId == null) {
			return 0;
		}

		Long count = productoRepository.countByProveedorId(proveedorId);
		return count != null ? count : 0;
	}

	// Additional helper methods

	/**
	 * Clean and format proveedor data before saving
	 */
	private Proveedor cleanProveedorData(Proveedor proveedor) {
		if (proveedor.getNombre() != null) {
			proveedor.setNombre(proveedor.getNombre().trim());
		}

		if (proveedor.getDireccion() != null) {
			proveedor.setDireccion(proveedor.getDireccion().trim().isEmpty() ? null : proveedor.getDireccion().trim());
		}

		if (proveedor.getCelular() != null) {
			// Clean phone number - keep only digits
			String cleanPhone = proveedor.getCelular().trim().replaceAll("[^0-9]", "");
			proveedor.setCelular(cleanPhone.isEmpty() ? null : cleanPhone);
		}

		return proveedor;
	}

	/**
	 * Validate phone number format (Colombian format)
	 */
	private boolean isValidPhoneNumber(String celular) {
		if (celular == null || celular.trim().isEmpty()) {
			return true; // Optional field
		}

		String cleanPhone = celular.trim().replaceAll("[^0-9]", "");
		return PHONE_PATTERN.matcher(cleanPhone).matches();
	}

	/**
	 * Get proveedor statistics
	 */
	public Object[] getProveedorStatistics(Long proveedorId) {
		if (proveedorId == null) {
			return new Object[]{0L, 0L, 0.0};
		}

		Optional<Proveedor> proveedor = listarId(proveedorId);
		if (proveedor.isEmpty()) {
			return new Object[]{0L, 0L, 0.0};
		}

		long totalProductos = getProductCountByProveedor(proveedorId);
		long activeProductos = productoRepository.findByProveedorOrderByNombreAsc(proveedor.get()).stream()
				.mapToLong(p -> "Activo".equals(p.getEstado()) ? 1 : 0)
				.sum();

		Double totalInventoryValue = productoRepository.findByProveedorOrderByNombreAsc(proveedor.get()).stream()
				.filter(p -> "Activo".equals(p.getEstado()))
				.mapToDouble(p -> p.getValor() * p.getCantidad())
				.sum();

		return new Object[]{totalProductos, activeProductos, totalInventoryValue};
	}
}