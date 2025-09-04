package com.entrenamientospring.fullstackentrenamiento.services;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.FacturaService;
import com.entrenamientospring.fullstackentrenamiento.interfaces.ClienteInterface;
import com.entrenamientospring.fullstackentrenamiento.interfaces.FacturaHasProductoInterface;
import com.entrenamientospring.fullstackentrenamiento.interfaces.FacturaInterface;
import com.entrenamientospring.fullstackentrenamiento.interfaces.ProductoInterface;
import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
import com.entrenamientospring.fullstackentrenamiento.models.Factura;
import com.entrenamientospring.fullstackentrenamiento.models.FacturaHasProducto;
import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class FacturaServiceImpl implements FacturaService {

	@Autowired
	private FacturaInterface facturaRepository;

	@Autowired
	private FacturaHasProductoInterface facturaHasProductoRepository;

	@Autowired
	private ClienteInterface clienteRepository;

	@Autowired
	private ProductoInterface productoRepository;

	@Override
	@Transactional(readOnly = true)
	public List<Factura> listar() {
		return facturaRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Factura> listarId(Long id) {
		return facturaRepository.findById(id);
	}

	@Override
	@Transactional
	public Factura save(Factura factura) {
		if (!isValidFactura(factura)) {
			throw new IllegalArgumentException("Factura data is not valid");
		}

		// Set creation date for new facturas
		if (factura.getId() == null) {
			factura.setFecha(LocalDate.now());
			factura.setTotal(0.0);
		}

		return facturaRepository.save(factura);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		if (!existsById(id)) {
			throw new IllegalArgumentException("Factura no encontrada con ID: " + id);
		}

		if (!canDeleteFactura(id)) {
			throw new IllegalStateException("No se puede eliminar la factura");
		}

		// First, restore stock for all products in the factura
		Optional<Factura> optionalFactura = findByIdWithDetails(id);
		if (optionalFactura.isPresent()) {
			Factura factura = optionalFactura.get();
			if (factura.getFacturaHasProductos() != null) {
				for (FacturaHasProducto item : factura.getFacturaHasProductos()) {
					// Restore stock
					productoRepository.increaseStock(item.getProducto().getId(), item.getCantidad());
				}
			}
		}

		facturaRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsById(Long id) {
		return facturaRepository.existsById(id);
	}

	@Override
	@Transactional
	public Factura createFactura(Cliente cliente) {
		if (cliente == null) {
			throw new IllegalArgumentException("Cliente is required");
		}

		Factura factura = new Factura(cliente);
		return save(factura);
	}

	@Override
	@Transactional
	public Factura createFactura(Long clienteId) {
		if (clienteId == null) {
			throw new IllegalArgumentException("Cliente ID is required");
		}

		Optional<Cliente> cliente = clienteRepository.findById(clienteId);
		if (cliente.isEmpty()) {
			throw new IllegalArgumentException("Cliente no encontrado con ID: " + clienteId);
		}

		return createFactura(cliente.get());
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Factura> findByIdWithDetails(Long id) {
		return facturaRepository.findByIdWithDetails(id);
	}

	@Override
	@Transactional
	public boolean addProductToFactura(Long facturaId, Long productoId, Integer quantity) {
		if (!canAddProductToFactura(facturaId, productoId, quantity)) {
			return false;
		}

		Optional<Factura> optionalFactura = listarId(facturaId);
		Optional<Producto> optionalProducto = productoRepository.findById(productoId);

		if (optionalFactura.isEmpty() || optionalProducto.isEmpty()) {
			return false;
		}

		Factura factura = optionalFactura.get();
		Producto producto = optionalProducto.get();

		// Check if product already exists in factura
		Optional<FacturaHasProducto> existingItem =
				facturaHasProductoRepository.findByFacturaIdAndProductoId(facturaId, productoId);

		if (existingItem.isPresent()) {
			// Update quantity
			FacturaHasProducto item = existingItem.get();
			int newQuantity = item.getCantidad() + quantity;

			if (!producto.hasStock(newQuantity)) {
				return false;
			}

			// Update stock (decrease additional quantity)
			productoRepository.decreaseStock(productoId, quantity);

			// Update item
			item.setCantidad(newQuantity);
			item.calculateTotal();
			facturaHasProductoRepository.save(item);
		} else {
			// Create new item
			FacturaHasProducto newItem = new FacturaHasProducto(quantity, factura, producto);

			// Decrease stock
			productoRepository.decreaseStock(productoId, quantity);

			facturaHasProductoRepository.save(newItem);
		}

		// Recalculate factura total
		calculateFacturaTotal(facturaId);

		return true;
	}

	@Override
	@Transactional
	public boolean removeProductFromFactura(Long facturaId, Long productoId) {
		Optional<FacturaHasProducto> item =
				facturaHasProductoRepository.findByFacturaIdAndProductoId(facturaId, productoId);

		if (item.isEmpty()) {
			return false;
		}

		FacturaHasProducto facturaHasProducto = item.get();

		// Restore stock
		productoRepository.increaseStock(productoId, facturaHasProducto.getCantidad());

		// Remove item
		facturaHasProductoRepository.delete(facturaHasProducto);

		// Recalculate factura total
		calculateFacturaTotal(facturaId);

		return true;
	}

	@Override
	@Transactional
	public boolean updateProductQuantityInFactura(Long facturaId, Long productoId, Integer newQuantity) {
		if (newQuantity == null || newQuantity <= 0) {
			return removeProductFromFactura(facturaId, productoId);
		}

		Optional<FacturaHasProducto> optionalItem =
				facturaHasProductoRepository.findByFacturaIdAndProductoId(facturaId, productoId);
		Optional<Producto> optionalProducto = productoRepository.findById(productoId);

		if (optionalItem.isEmpty() || optionalProducto.isEmpty()) {
			return false;
		}

		FacturaHasProducto item = optionalItem.get();
		Producto producto = optionalProducto.get();

		int currentQuantity = item.getCantidad();
		int difference = newQuantity - currentQuantity;

		// Check stock availability if increasing quantity
		if (difference > 0) {
			if (!producto.hasStock(difference)) {
				return false;
			}
			productoRepository.decreaseStock(productoId, difference);
		} else if (difference < 0) {
			// Restore stock if decreasing quantity
			productoRepository.increaseStock(productoId, Math.abs(difference));
		}

		// Update item
		item.setCantidad(newQuantity);
		item.calculateTotal();
		facturaHasProductoRepository.save(item);

		// Recalculate factura total
		calculateFacturaTotal(facturaId);

		return true;
	}

	@Override
	@Transactional(readOnly = true)
	public List<FacturaHasProducto> getFacturaProducts(Long facturaId) {
		if (facturaId == null) {
			return new ArrayList<>();
		}
		return facturaHasProductoRepository.findByFacturaIdWithProducto(facturaId);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean validateStock(Long productoId, Integer quantity) {
		if (productoId == null || quantity == null || quantity <= 0) {
			return false;
		}

		Optional<Producto> producto = productoRepository.findById(productoId);
		return producto.isPresent() && producto.get().hasStock(quantity);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean validateFacturaStock(Factura factura) {
		if (factura == null || factura.getFacturaHasProductos() == null) {
			return true;
		}

		for (FacturaHasProducto item : factura.getFacturaHasProductos()) {
			if (!validateStock(item.getProducto().getId(), item.getCantidad())) {
				return false;
			}
		}

		return true;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Producto> getProductsWithInsufficientStock(Factura factura) {
		List<Producto> insufficientStock = new ArrayList<>();

		if (factura == null || factura.getFacturaHasProductos() == null) {
			return insufficientStock;
		}

		for (FacturaHasProducto item : factura.getFacturaHasProductos()) {
			if (!validateStock(item.getProducto().getId(), item.getCantidad())) {
				insufficientStock.add(item.getProducto());
			}
		}

		return insufficientStock;
	}

	@Override
	@Transactional
	public void calculateFacturaTotal(Long facturaId) {
		Optional<Factura> optionalFactura = listarId(facturaId);
		if (optionalFactura.isEmpty()) {
			return;
		}

		Factura factura = optionalFactura.get();
		List<FacturaHasProducto> items = getFacturaProducts(facturaId);

		Double total = items.stream()
				.mapToDouble(FacturaHasProducto::getTotal)
				.sum();

		factura.setTotal(total);
		facturaRepository.save(factura);
	}

	@Override
	@Transactional(readOnly = true)
	public Double calculateFacturaTotal(Factura factura) {
		if (factura == null || factura.getFacturaHasProductos() == null) {
			return 0.0;
		}

		return factura.getFacturaHasProductos().stream()
				.mapToDouble(FacturaHasProducto::getTotal)
				.sum();
	}

	@Override
	@Transactional(readOnly = true)
	public Double calculateLineTotal(Producto producto, Integer quantity) {
		if (producto == null || quantity == null || quantity <= 0) {
			return 0.0;
		}

		return producto.getValor() * quantity;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findByCliente(Cliente cliente) {
		if (cliente == null) {
			return new ArrayList<>();
		}
		return facturaRepository.findByClienteOrderByFechaDesc(cliente);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findByClienteId(Long clienteId) {
		if (clienteId == null) {
			return new ArrayList<>();
		}
		return facturaRepository.findByClienteIdOrderByFechaDesc(clienteId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findByFecha(LocalDate  fecha) {
		if (fecha == null) {
			return new ArrayList<>();
		}
		return facturaRepository.findByFechaOrderByIdDesc(fecha);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findByFechaRange(LocalDate  startDate, LocalDate  endDate) {
		if (startDate == null || endDate == null) {
			return new ArrayList<>();
		}
		return facturaRepository.findByFechaRange(startDate, endDate);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findByTotalRange(Double minTotal, Double maxTotal) {
		if (minTotal == null || maxTotal == null) {
			return new ArrayList<>();
		}
		return facturaRepository.findByTotalRange(minTotal, maxTotal);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findFacturasFromToday() {
		return facturaRepository.findFacturasFromToday();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findFacturasFromCurrentMonth() {
		return facturaRepository.findFacturasFromCurrentMonth();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findFacturasFromCurrentYear() {
		return facturaRepository.findFacturasFromCurrentYear();
	}

	@Override
	@Transactional(readOnly = true)
	public Double calculateTotalSales(LocalDate  startDate, LocalDate  endDate) {
		if (startDate == null || endDate == null) {
			return 0.0;
		}

		Double total = facturaRepository.calculateTotalSales(startDate, endDate);
		return total != null ? total : 0.0;
	}

	@Override
	@Transactional(readOnly = true)
	public Double calculateTotalSalesByCliente(Long clienteId) {
		if (clienteId == null) {
			return 0.0;
		}

		Double total = facturaRepository.calculateTotalSalesByCliente(clienteId);
		return total != null ? total : 0.0;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Object[]> getTopClientesBySales() {
		return facturaRepository.findTopClientesBySales();
	}

	@Override
	@Transactional(readOnly = true)
	public Long getFacturaCountByCliente(Long clienteId) {
		if (clienteId == null) {
			return 0L;
		}

		Long count = facturaRepository.countByClienteId(clienteId);
		return count != null ? count : 0L;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> getRecentFacturas(int limit) {
		if (limit <= 0) {
			limit = 10;
		}

		return facturaRepository.findTop10ByOrderByFechaDescIdDesc().stream()
				.limit(limit)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Factura> findByMultipleCriteria(Long clienteId, LocalDate  startDate, LocalDate  endDate, Double minTotal, Double maxTotal) {
		return facturaRepository.findByMultipleCriteria(clienteId, startDate, endDate, minTotal, maxTotal);
	}

	@Override
	public boolean isValidFactura(Factura factura) {
		if (factura == null) {
			return false;
		}

		// Validate required fields
		if (factura.getCliente() == null) {
			return false;
		}

		if (factura.getFecha() == null) {
			return false;
		}

		// Validate total
		if (factura.getTotal() == null || factura.getTotal() < 0) {
			return false;
		}

		return true;
	}

	@Override
	@Transactional(readOnly = true)
	public boolean canDeleteFactura(Long id) {
		return id != null && existsById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean canAddProductToFactura(Long facturaId, Long productoId, Integer quantity) {
		if (facturaId == null || productoId == null || quantity == null || quantity <= 0) {
			return false;
		}

		// Check if factura exists
		if (!existsById(facturaId)) {
			return false;
		}

		// Check if producto exists and has stock
		Optional<Producto> producto = productoRepository.findById(productoId);
		if (producto.isEmpty() || !producto.get().isActive()) {
			return false;
		}

		// Check current quantity in factura
		Optional<FacturaHasProducto> existingItem =
				facturaHasProductoRepository.findByFacturaIdAndProductoId(facturaId, productoId);

		int requiredStock = quantity;
		if (existingItem.isPresent()) {
			requiredStock += existingItem.get().getCantidad();
		}

		return producto.get().hasStock(requiredStock);
	}

	@Override
	@Transactional
	public void finalizeFactura(Long facturaId) {
		// This method could be used to mark a factura as finalized
		// For now, we just ensure the total is correctly calculated
		calculateFacturaTotal(facturaId);
	}

	@Override
	@Transactional
	public void cancelFactura(Long facturaId) {
		if (facturaId == null || !existsById(facturaId)) {
			return;
		}

		// Restore stock for all products and delete the factura
		Optional<Factura> factura = findByIdWithDetails(facturaId);
		if (factura.isPresent() && factura.get().getFacturaHasProductos() != null) {
			for (FacturaHasProducto item : factura.get().getFacturaHasProductos()) {
				productoRepository.increaseStock(item.getProducto().getId(), item.getCantidad());
			}
		}

		facturaRepository.deleteById(facturaId);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean isFacturaFinalized(Long facturaId) {
		// For this implementation, all facturas are considered finalized
		// This could be extended with a status field in the Factura entity
		return existsById(facturaId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Object[]> getMostSoldProductos() {
		return facturaHasProductoRepository.findMostSoldProductos();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Object[]> getBestSellingProductosByRevenue() {
		return facturaHasProductoRepository.findBestSellingProductosByRevenue();
	}

	@Override
	@Transactional(readOnly = true)
	public Double getTotalSalesForPeriod(LocalDate  startDate, LocalDate  endDate) {
		return calculateTotalSales(startDate, endDate);
	}
}