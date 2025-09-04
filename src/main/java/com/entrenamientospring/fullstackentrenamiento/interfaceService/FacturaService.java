package com.entrenamientospring.fullstackentrenamiento.interfaceService;

import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
import com.entrenamientospring.fullstackentrenamiento.models.Factura;
import com.entrenamientospring.fullstackentrenamiento.models.FacturaHasProducto;
import com.entrenamientospring.fullstackentrenamiento.models.Producto;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface FacturaService {

	// Basic CRUD operations
	List<Factura> listar();
	Optional<Factura> listarId(Long id);
	Factura save(Factura factura);
	void delete(Long id);
	boolean existsById(Long id);

	// Factura creation and management
	Factura createFactura(Cliente cliente);
	Factura createFactura(Long clienteId);
	Optional<Factura> findByIdWithDetails(Long id);

	// Product management in factura
	boolean addProductToFactura(Long facturaId, Long productoId, Integer quantity);
	boolean removeProductFromFactura(Long facturaId, Long productoId);
	boolean updateProductQuantityInFactura(Long facturaId, Long productoId, Integer newQuantity);
	List<FacturaHasProducto> getFacturaProducts(Long facturaId);

	// Stock validation
	boolean validateStock(Long productoId, Integer quantity);
	boolean validateFacturaStock(Factura factura);
	List<Producto> getProductsWithInsufficientStock(Factura factura);

	// Calculations
	void calculateFacturaTotal(Long facturaId);
	Double calculateFacturaTotal(Factura factura);
	Double calculateLineTotal(Producto producto, Integer quantity);

	// Search and filter operations
	List<Factura> findByCliente(Cliente cliente);
	List<Factura> findByClienteId(Long clienteId);
	List<Factura> findByFecha(LocalDate fecha);
	List<Factura> findByFechaRange(LocalDate  startDate, LocalDate  endDate);
	List<Factura> findByTotalRange(Double minTotal, Double maxTotal);

	// Time-based queries
	List<Factura> findFacturasFromToday();
	List<Factura> findFacturasFromCurrentMonth();
	List<Factura> findFacturasFromCurrentYear();

	// Statistics and reports
	Double calculateTotalSales(LocalDate  startDate, LocalDate  endDate);
	Double calculateTotalSalesByCliente(Long clienteId);
	List<Object[]> getTopClientesBySales();
	Long getFacturaCountByCliente(Long clienteId);
	List<Factura> getRecentFacturas(int limit);

	// Advanced search
	List<Factura> findByMultipleCriteria(Long clienteId, LocalDate  startDate, LocalDate  endDate, Double minTotal, Double maxTotal);

	// Validation methods
	boolean isValidFactura(Factura factura);
	boolean canDeleteFactura(Long id);
	boolean canAddProductToFactura(Long facturaId, Long productoId, Integer quantity);

	// Business rules
	void finalizeFactura(Long facturaId);
	void cancelFactura(Long facturaId);
	boolean isFacturaFinalized(Long facturaId);

	// Reporting
	List<Object[]> getMostSoldProductos();
	List<Object[]> getBestSellingProductosByRevenue();
	Double getTotalSalesForPeriod(LocalDate  startDate, LocalDate endDate);
}